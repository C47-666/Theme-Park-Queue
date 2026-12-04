package com.cjlu.park.gui.components;

import com.cjlu.park.gui.Theme;

import javax.imageio.ImageIO;
import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * The park model on the home screen. The detailed 3D artwork is rendered once
 * into a PNG and simply drawn here; on top of it sit labelled hotspots for the
 * real rides in the database, so the picture stays in step with the park while
 * keeping the depth of the original artwork.
 */
public class ParkMap extends JComponent {

    /** A labelled hotspot placed over one of the glowing pads in the artwork. */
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

    private static final int ART_WIDTH = 1010;
    private static final int ART_HEIGHT = 574;

    // Positions measured on the artwork, expressed as fractions of its size.
    private static final float[][] PADS = {
            {275f / ART_WIDTH, 170f / ART_HEIGHT},
            {550f / ART_WIDTH, 120f / ART_HEIGHT},
            {784f / ART_WIDTH, 195f / ART_HEIGHT},
            {230f / ART_WIDTH, 300f / ART_HEIGHT},
            {356f / ART_WIDTH, 430f / ART_HEIGHT},
            {800f / ART_WIDTH, 365f / ART_HEIGHT}
    };

    // Label centres in the artwork; our labels cover the original captions.
    private static final float[][] LABELS = {
            {185f / ART_WIDTH, 150f / ART_HEIGHT},
            {550f / ART_WIDTH, 84f / ART_HEIGHT},
            {810f / ART_WIDTH, 150f / ART_HEIGHT},
            {128f / ART_WIDTH, 307f / ART_HEIGHT},
            {353f / ART_WIDTH, 456f / ART_HEIGHT},
            {853f / ART_WIDTH, 444f / ART_HEIGHT}
    };

    private final BufferedImage artwork;
    private final List<Node> nodes = new ArrayList<>();
    private int hovered = -1;

    public ParkMap() {
        setOpaque(false);
        artwork = loadArtwork();
        setNodes(List.of());

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent event) {
                hovered = -1;
                repaint();
            }
        });
        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent event) {
                int index = hitTest(event.getPoint());
                if (index != hovered) {
                    hovered = index;
                    setToolTipText(index >= 0 && index < nodes.size()
                            ? nodes.get(index).name : null);
                    repaint();
                }
            }
        });
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                int index = hitTest(event.getPoint());
                if (index >= 0 && index < nodes.size()) {
                    setToolTipText(nodes.get(index).name);
                }
            }
        });
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private static BufferedImage loadArtwork() {
        String path = "/com/cjlu/park/gui/park-map.png";
        try (InputStream in = ParkMap.class.getResourceAsStream(path)) {
            if (in != null) {
                return ImageIO.read(in);
            }
        } catch (IOException ignored) {
            // A missing image leaves a dark panel rather than breaking the app.
        }
        return null;
    }

    /** Rebuilds the hotspots from the current ride names. */
    public void setNodes(List<Node> source) {
        nodes.clear();
        if (source != null && !source.isEmpty()) {
            nodes.addAll(source);
        } else {
            Color[] palette = {Theme.CYAN, Theme.VIOLET, Theme.PRIMARY, Theme.SUCCESS};
            String[] names = {"Ride A", "Ride B", "Ride C", "Ride D"};
            for (int i = 0; i < names.length; i++) {
                nodes.add(new Node(names[i], PADS[i][0], PADS[i][1],
                        palette[i % palette.length]));
            }
        }
        repaint();
    }

    @Override
    public java.awt.Dimension getPreferredSize() {
        return new java.awt.Dimension(520, 300);
    }

    private java.awt.Rectangle artBounds() {
        int w = getWidth();
        int h = getHeight();
        if (artwork == null) {
            return new java.awt.Rectangle(0, 0, w, h);
        }
        double scale = Math.min(w / (double) artwork.getWidth(),
                h / (double) artwork.getHeight());
        int aw = (int) (artwork.getWidth() * scale);
        int ah = (int) (artwork.getHeight() * scale);
        return new java.awt.Rectangle((w - aw) / 2, (h - ah) / 2, aw, ah);
    }

    private int hitTest(Point point) {
        java.awt.Rectangle bounds = artBounds();
        for (int i = 0; i < nodes.size() && i < PADS.length; i++) {
            float x = bounds.x + PADS[i][0] * bounds.width;
            float y = bounds.y + PADS[i][1] * bounds.height;
            if (point.distance(x, y) < 26) {
                return i;
            }
        }
        return -1;
    }

    private static String shorten(String name) {
        return name.length() <= 18 ? name : name.substring(0, 17) + "\u2026";
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        java.awt.Rectangle bounds = artBounds();

        if (artwork != null) {
            g2.drawImage(artwork, bounds.x, bounds.y, bounds.width, bounds.height, this);
        } else {
            g2.setColor(new Color(0x10, 0x18, 0x32));
            g2.fillRect(0, 0, getWidth(), getHeight());
        }

        // Cover the original captions with our own labelled pills.
        String[] landmarks = {"Park gate", "Central hub"};
        for (int i = 0; i < LABELS.length; i++) {
            float lx = bounds.x + LABELS[i][0] * bounds.width;
            float ly = bounds.y + LABELS[i][1] * bounds.height;
            boolean isRide = i < nodes.size();
            String label = isRide ? shorten(nodes.get(i).name)
                    : landmarks[(i - nodes.size()) % landmarks.length];
            Color glow = isRide ? nodes.get(i).glow : Theme.CYAN;
            boolean active = i == hovered;

            g2.setFont(Theme.bold(11));
            FontMetrics metrics = g2.getFontMetrics();
            int tw = metrics.stringWidth(label) + 20;
            int th = 22;
            int x = (int) (lx - tw / 2f);
            int y = (int) (ly - th / 2f);

            g2.setColor(new Color(0x08, 0x0E, 0x20, active ? 245 : 232));
            g2.fill(new RoundRectangle2D.Float(x, y, tw, th, 11, 11));
            g2.setColor(active ? glow : new Color(0x6E, 0xA8, 0xE8, 150));
            g2.setStroke(new java.awt.BasicStroke(active ? 1.6f : 1f));
            g2.draw(new RoundRectangle2D.Float(x, y, tw, th, 11, 11));
            g2.setColor(active ? glow : Theme.TEXT);
            g2.drawString(label, x + 10, y + 15);
        }

        // A subtle ring marks the pad under the pointer.
        if (hovered >= 0 && hovered < PADS.length) {
            float x = bounds.x + PADS[hovered][0] * bounds.width;
            float y = bounds.y + PADS[hovered][1] * bounds.height;
            g2.setColor(new Color(0x3D, 0xE0, 0xF0, 160));
            g2.setStroke(new java.awt.BasicStroke(1.5f));
            g2.draw(new Ellipse2D.Float(x - 18, y - 18, 36, 36));
        }
        g2.dispose();
    }
}
