package com.cjlu.park.gui.components;

import com.cjlu.park.gui.Theme;

import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.MultipleGradientPaint;
import java.awt.RenderingHints;
import java.awt.LinearGradientPaint;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.List;

/**
 * A multi-series line chart with soft area fills, used to compare the hourly
 * waiting time of several runs on the same axes.
 */
public class LineChart extends JComponent {

    /** One policy's series of hourly averages. */
    public static class Series {
        final String name;
        final Color color;
        final List<Double> values;

        public Series(String name, Color color, List<Double> values) {
            this.name = name;
            this.color = color;
            this.values = new ArrayList<>(values);
        }
    }

    private List<Series> series = List.of();
    private int hoveredIndex = -1;

    public LineChart() {
        setOpaque(false);
    }

    public void setSeries(List<Series> data) {
        this.series = data == null ? List.of() : data;
        repaint();
    }

    @Override
    public java.awt.Dimension getPreferredSize() {
        return new java.awt.Dimension(420, 240);
    }

    private java.awt.Rectangle plotArea() {
        int left = 46;
        int right = getWidth() - 14;
        int top = 26;
        int bottom = getHeight() - 30;
        return new java.awt.Rectangle(left, top, Math.max(10, right - left),
                Math.max(10, bottom - top));
    }

    private double maxValue() {
        double max = 1;
        for (Series line : series) {
            for (double value : line.values) {
                max = Math.max(max, value);
            }
        }
        return max * 1.12;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        java.awt.Rectangle area = plotArea();
        int w = getWidth();
        int h = getHeight();

        double max = maxValue();
        int steps = 4;
        g2.setFont(Theme.regular(10));
        FontMetrics metrics = g2.getFontMetrics();

        // Horizontal grid and y-axis labels.
        for (int i = 0; i <= steps; i++) {
            int y = area.y + area.height - (int) (area.height * i / (double) steps);
            g2.setColor(new Color(0x3D, 0xE0, 0xF0, 22));
            g2.setStroke(new java.awt.BasicStroke(1f));
            g2.draw(new java.awt.geom.Line2D.Float(area.x, y, area.x + area.width, y));
            g2.setColor(Theme.MUTED);
            String label = String.format("%.1f", max * i / steps);
            g2.drawString(label, area.x - metrics.stringWidth(label) - 8, y + 4);
        }

        // X labels use the same relative hour scale as the result screen, so
        // "3h" always means the fourth hour of the simulated day.
        int count = 1;
        for (Series line : series) {
            count = Math.max(count, line.values.size());
        }
        g2.setColor(Theme.MUTED);
        for (int i = 0; i < count; i += Math.max(1, count / 6)) {
            int x = area.x + (count == 1 ? 0 : (int) (area.width * i / (double) (count - 1)));
            String label = i + "h";
            g2.drawString(label, x - metrics.stringWidth(label) / 2f, area.y + area.height + 18);
        }

        int index = 0;
        for (Series line : series) {
            if (line.values.isEmpty()) {
                continue;
            }
            Path2D curve = smooth(line.values, area, max);
            Path2D fill = new Path2D.Float(curve);
            fill.lineTo(area.x + area.width, area.y + area.height);
            fill.lineTo(area.x, area.y + area.height);
            fill.closePath();

            g2.setPaint(new LinearGradientPaint(0, area.y, 0, area.y + area.height,
                    new float[]{0f, 1f},
                    new Color[]{new Color(line.color.getRed(), line.color.getGreen(),
                            line.color.getBlue(), 78),
                            new Color(line.color.getRed(), line.color.getGreen(),
                                    line.color.getBlue(), 4)},
                    MultipleGradientPaint.CycleMethod.NO_CYCLE));
            g2.fill(fill);

            g2.setColor(line.color);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(curve);

            // Legend chip under the title.
            int chipX = area.x + 8 + index * 104;
            g2.setColor(new Color(0x0E, 0x16, 0x2C, 210));
            g2.fillRoundRect(chipX, 4, 98, 18, 9, 9);
            g2.setColor(line.color);
            g2.fillOval(chipX + 8, 10, 6, 6);
            g2.setColor(Theme.TEXT);
            g2.setFont(Theme.regular(10));
            String name = line.name.length() > 11 ? line.name.substring(0, 11) : line.name;
            g2.drawString(name, chipX + 18, 17);
            index++;
        }

        g2.dispose();
    }

    /** Catmull-Rom style smoothing through the data points. */
    private Path2D smooth(List<Double> values, java.awt.Rectangle area, double max) {
        Path2D path = new Path2D.Float();
        int n = values.size();
        float[] xs = new float[n];
        float[] ys = new float[n];
        for (int i = 0; i < n; i++) {
            xs[i] = area.x + (n == 1 ? 0 : (float) (area.width * i / (double) (n - 1)));
            ys[i] = area.y + area.height - (float) (area.height * values.get(i) / max);
        }
        path.moveTo(xs[0], ys[0]);
        for (int i = 0; i < n - 1; i++) {
            float cx = (xs[i] + xs[i + 1]) / 2f;
            float cy = (ys[i] + ys[i + 1]) / 2f;
            path.quadTo(xs[i], ys[i], cx, cy);
        }
        path.lineTo(xs[n - 1], ys[n - 1]);
        return path;
    }
}
