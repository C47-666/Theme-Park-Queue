package com.cjlu.park.gui.components;

import com.cjlu.park.gui.Theme;

import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.MultipleGradientPaint;
import java.awt.Point;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.awt.geom.Ellipse2D;
import java.awt.geom.GeneralPath;
import java.awt.geom.Line2D;
import java.awt.LinearGradientPaint;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * A stylised top-down view of the park: an island with ride pads connected by
 * glowing paths. It is decorative, but the pads and labels are taken from the
 * real ride list, so the picture reflects the park being simulated.
 */
public class ParkMap extends JComponent {

    /** One labelled node on the map. */
    public static class Node {
        final String name;
        final float x;
        final float y;
        final Color glow;

        public Node(String name, float x, float y, Color glow) {
            this.name = name;
            this.x = x;
            this.y = y;
            this.glow = glow;
        }
    }

    private final List<Node> nodes = new ArrayList<>();
    private final Transition pulse = new Transition(this, value -> repaint());
    private final List<Point> sparks = new ArrayList<>();
    private boolean running;

    public ParkMap() {
        setOpaque(false);
        Random random = new Random(21);
        for (int i = 0; i < 46; i++) {
            sparks.add(new Point(random.nextInt(1000), random.nextInt(1000)));
        }
        setNodes(List.of());
    }

    /** Rebuilds the map from the current ride names. */
    public void setNodes(List<Node> source) {
        nodes.clear();
        if (source != null && !source.isEmpty()) {
            nodes.addAll(source);
        } else {
            Color[] palette = {Theme.CYAN, Theme.VIOLET, Theme.PRIMARY, Theme.SUCCESS};
            String[] names = {"Ride A", "Ride B", "Ride C", "Ride D"};
            float[][] spots = {{0.22f, 0.34f}, {0.72f, 0.28f}, {0.46f, 0.20f}, {0.60f, 0.66f}};
            for (int i = 0; i < names.length; i++) {
                nodes.add(new Node(names[i], spots[i][0], spots[i][1], palette[i % palette.length]));
            }
        }
        repaint();
    }

    /** Marks whether a day is being simulated; adds travelling impulses. */
    public void setRunning(boolean running) {
        this.running = running;
        repaint();
    }

    @Override
    public java.awt.Dimension getPreferredSize() {
        return new java.awt.Dimension(420, 300);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        if (w < 40 || h < 40) {
            g2.dispose();
            return;
        }

        // Star field behind the island.
        for (Point spark : sparks) {
            float x = spark.x / 1000f * w;
            float y = spark.y / 1000f * h;
            int alpha = 30 + (spark.x + spark.y) % 60;
            g2.setColor(new Color(0x8F, 0xC8, 0xFF, alpha));
            g2.fill(new Ellipse2D.Float(x, y, 1.4f, 1.4f));
        }

        float cx = w * 0.5f;
        float cy = h * 0.52f;
        float rx = w * 0.43f;
        float ry = h * 0.38f;

        // Soft glow under the island.
        RadialGradientPaint under = new RadialGradientPaint(cx, cy, rx * 1.25f,
                new float[]{0f, 1f},
                new Color[]{new Color(0x3D, 0xE0, 0xF0, 34), new Color(0x3D, 0xE0, 0xF0, 0)},
                MultipleGradientPaint.CycleMethod.NO_CYCLE);
        g2.setPaint(under);
        g2.fillRect(0, 0, w, h);

        // Island silhouette: a lumpy closed path made of cosine modulation.
        Path2D island = new Path2D.Float();
        for (int i = 0; i <= 120; i++) {
            double t = i / 120.0 * Math.PI * 2;
            float wobble = 1f + 0.055f * (float) Math.sin(5 * t) + 0.035f * (float) Math.cos(9 * t);
            float px = cx + (float) (Math.cos(t) * rx * wobble);
            float py = cy + (float) (Math.sin(t) * ry * wobble);
            if (i == 0) {
                island.moveTo(px, py);
            } else {
                island.lineTo(px, py);
            }
        }
        island.closePath();
        g2.setPaint(new LinearGradientPaint(0, cy - ry, 0, cy + ry,
                new float[]{0f, 1f},
                new Color[]{new Color(0x1E, 0x2E, 0x52), new Color(0x10, 0x18, 0x32)}));
        g2.fill(island);
        g2.setColor(new Color(0x3D, 0xE0, 0xF0, 85));
        g2.setStroke(new BasicStroke(1.4f));
        g2.draw(island);

        // Small buildings and plots scattered inside the island.
        Random plotRandom = new Random(31);
        for (int i = 0; i < 46; i++) {
            double angle = plotRandom.nextDouble() * Math.PI * 2;
            double radius = Math.sqrt(plotRandom.nextDouble()) * 0.82;
            float px = cx + (float) (Math.cos(angle) * rx * radius);
            float py = cy + (float) (Math.sin(angle) * ry * radius);
            float bw = 7 + plotRandom.nextInt(15);
            float bh = 6 + plotRandom.nextInt(11);
            boolean lit = plotRandom.nextInt(4) == 0;
            g2.setColor(new Color(0x1A, 0x29, 0x4C, 220));
            g2.fillRoundRect((int) (px - bw / 2), (int) (py - bh / 2), (int) bw, (int) bh, 3, 3);
            g2.setColor(lit ? new Color(0x3D, 0xE0, 0xF0, 95) : new Color(0x4A, 0x9E, 0xFF, 42));
            g2.drawRoundRect((int) (px - bw / 2), (int) (py - bh / 2), (int) bw, (int) bh, 3, 3);
            if (lit) {
                g2.fill(new Ellipse2D.Float(px - 1.5f, py - 1.5f, 3, 3));
            }
        }

        // Inner contour hints at paths and plots.
        g2.setColor(new Color(0x4A, 0x9E, 0xFF, 28));
        g2.setStroke(new BasicStroke(1f));
        for (int k = 1; k <= 2; k++) {
            Path2D ring = new Path2D.Float();
            float scale = 1f - k * 0.24f;
            for (int i = 0; i <= 100; i++) {
                double t = i / 100.0 * Math.PI * 2;
                float px = cx + (float) (Math.cos(t) * rx * scale);
                float py = cy + (float) (Math.sin(t) * ry * scale);
                if (i == 0) {
                    ring.moveTo(px, py);
                } else {
                    ring.lineTo(px, py);
                }
            }
            ring.closePath();
            g2.draw(ring);
        }

        List<Point> points = new ArrayList<>();
        for (Node node : nodes) {
            points.add(new Point((int) (cx + (node.x - 0.5f) * rx * 1.6f),
                    (int) (cy + (node.y - 0.5f) * ry * 1.7f)));
        }

        // Glowing connections between consecutive rides and the centre.
        Stroke old = g2.getStroke();
        for (int i = 0; i < points.size(); i++) {
            Point a = points.get(i);
            Point b = points.get((i + 1) % points.size());
            g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(0x4A, 0x9E, 0xFF, 35));
            g2.draw(new Line2D.Float(a, b));
            g2.setStroke(new BasicStroke(1.4f));
            g2.setColor(new Color(0x3D, 0xE0, 0xF0, 150));
            g2.draw(new Line2D.Float(a, b));
            g2.setStroke(new BasicStroke(1f));
            g2.setColor(new Color(0xA7, 0x6B, 0xFF, 90));
            g2.draw(new Line2D.Float(a, new Point((int) cx, (int) cy)));
        }
        g2.setStroke(old);

        // Ride pads: halo, ring, core and a label.
        for (int i = 0; i < nodes.size(); i++) {
            Node node = nodes.get(i);
            Point at = points.get(i);
            g2.setPaint(new RadialGradientPaint(at, 34f,
                    new float[]{0f, 1f},
                    new Color[]{new Color(node.glow.getRed(), node.glow.getGreen(),
                            node.glow.getBlue(), 110), new Color(node.glow.getRed(),
                            node.glow.getGreen(), node.glow.getBlue(), 0)},
                    MultipleGradientPaint.CycleMethod.NO_CYCLE));
            g2.fill(new Ellipse2D.Float(at.x - 34, at.y - 34, 68, 68));

            g2.setColor(new Color(0x0D, 0x14, 0x2A));
            g2.fill(new Ellipse2D.Float(at.x - 13, at.y - 13, 26, 26));
            g2.setColor(node.glow);
            g2.setStroke(new BasicStroke(2f));
            g2.draw(new Ellipse2D.Float(at.x - 13, at.y - 13, 26, 26));
            g2.fill(new Ellipse2D.Float(at.x - 4, at.y - 4, 8, 8));

            FontMetrics metrics = g2.getFontMetrics(Theme.bold(11));
            String label = node.name;
            int tw = metrics.stringWidth(label) + 16;
            int lx = at.x - tw / 2;
            int ly = at.y - 40;
            g2.setColor(new Color(0x0B, 0x11, 0x24, 220));
            g2.fill(new RoundRectangle2D.Float(lx, ly, tw, 20, 10, 10));
            g2.setColor(new Color(0x3D, 0xE0, 0xF0, 100));
            g2.draw(new RoundRectangle2D.Float(lx, ly, tw, 20, 10, 10));
            g2.setFont(Theme.bold(11));
            g2.setColor(Theme.TEXT);
            g2.drawString(label, lx + 8, ly + 14);
        }

        // The hub in the middle, pulsing while a day runs.
        g2.setPaint(new RadialGradientPaint(cx, cy, 22f,
                new float[]{0f, 1f},
                new Color[]{new Color(0x3D, 0xE0, 0xF0, running ? 200 : 130),
                        new Color(0x3D, 0xE0, 0xF0, 0)},
                MultipleGradientPaint.CycleMethod.NO_CYCLE));
        g2.fill(new Ellipse2D.Float(cx - 22, cy - 22, 44, 44));
        g2.setColor(new Color(0x3D, 0xE0, 0xF0));
        g2.fill(new Ellipse2D.Float(cx - 4, cy - 4, 8, 8));

        g2.dispose();
    }
}
