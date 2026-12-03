package com.cjlu.park.gui.components;

import com.cjlu.park.gui.Theme;

import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.MultipleGradientPaint;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.LinearGradientPaint;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Grouped bars that compare one of three headline metrics across runs. The
 * metric tabs are clickable, so the chart can be read from three angles
 * without leaving the comparison screen.
 */
public class MetricBars extends JComponent {

    /** One run's three comparison values. */
    public static class Item {
        final String name;
        final Color color;
        final double avgWait;
        final double abandonRate;
        final double seatUse;

        public Item(String name, Color color, double avgWait, double abandonRate, double seatUse) {
            this.name = name;
            this.color = color;
            this.avgWait = avgWait;
            this.abandonRate = abandonRate;
            this.seatUse = seatUse;
        }
    }

    private static final String[] METRICS = {"Avg wait", "Abandon rate", "Seat use"};

    private List<Item> items = List.of();
    private int metric = 0;
    private int hoveredTab = -1;

    public MetricBars() {
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                int index = tabAt(event.getX());
                if (index >= 0) {
                    metric = index;
                    repaint();
                }
            }

            @Override
            public void mouseMoved(MouseEvent event) {
                int index = tabAt(event.getX());
                if (index != hoveredTab) {
                    hoveredTab = index;
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent event) {
                hoveredTab = -1;
                repaint();
            }
        });
        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent event) {
                int index = tabAt(event.getX());
                if (index != hoveredTab) {
                    hoveredTab = index;
                    repaint();
                }
            }
        });
    }

    public void setItems(List<Item> data) {
        this.items = data == null ? List.of() : new ArrayList<>(data);
        repaint();
    }

    private int tabAt(int x) {
        int width = getWidth() - 12;
        int tabW = width / METRICS.length;
        if (x < 6) {
            return -1;
        }
        int index = (x - 6) / tabW;
        return index >= 0 && index < METRICS.length ? index : -1;
    }

    private double valueOf(Item item) {
        switch (metric) {
            case 1:
                return item.abandonRate;
            case 2:
                return item.seatUse;
            default:
                return item.avgWait;
        }
    }

    @Override
    public java.awt.Dimension getPreferredSize() {
        return new java.awt.Dimension(300, 240);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();

        // Metric tabs.
        int tabW = (w - 12) / METRICS.length;
        int tabY = 4;
        g2.setFont(Theme.regular(10));
        FontMetrics metrics = g2.getFontMetrics();
        for (int i = 0; i < METRICS.length; i++) {
            int x = 6 + i * tabW;
            boolean active = i == metric;
            g2.setColor(active ? new Color(0x24, 0x3B, 0x63)
                    : new Color(0x14, 0x1C, 0x36, hoveredTab == i ? 235 : 180));
            g2.fill(new RoundRectangle2D.Float(x, tabY, tabW - 4, 22, 11, 11));
            if (active) {
                g2.setColor(Theme.CYAN);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Float(x, tabY, tabW - 4, 22, 11, 11));
            }
            g2.setColor(active ? Theme.TEXT : Theme.MUTED);
            String label = METRICS[i];
            g2.drawString(label, x + (tabW - 4 - metrics.stringWidth(label)) / 2f, tabY + 15);
        }

        int top = 34;
        int bottom = h - 26;
        int chartH = bottom - top;
        double max = 1;
        for (Item item : items) {
            max = Math.max(max, valueOf(item));
        }
        max *= 1.18;

        g2.setColor(new Color(0x3D, 0xE0, 0xF0, 24));
        g2.draw(new java.awt.geom.Line2D.Float(6, bottom, w - 6, bottom));

        if (items.isEmpty()) {
            g2.setColor(Theme.MUTED);
            g2.drawString("No runs selected", 10, top + chartH / 2f);
            g2.dispose();
            return;
        }

        int slot = (w - 20) / items.size();
        int barW = Math.max(8, Math.min(30, slot - 12));
        for (int i = 0; i < items.size(); i++) {
            Item item = items.get(i);
            double v = valueOf(item);
            int bh = (int) (chartH * v / max);
            int x = 10 + i * slot + (slot - barW) / 2;
            int y = bottom - bh;

            g2.setPaint(new LinearGradientPaint(0, y, 0, bottom,
                    new float[]{0f, 1f},
                    new Color[]{item.color, new Color(item.color.getRed(),
                            item.color.getGreen(), item.color.getBlue(), 32)},
                    MultipleGradientPaint.CycleMethod.NO_CYCLE));
            g2.fill(new RoundRectangle2D.Float(x, y, barW, bh, 5, 5));

            g2.setFont(Theme.bold(10));
            FontMetrics fm = g2.getFontMetrics();
            String value = String.format("%.1f%s", v, metric == 0 ? "" : "%");
            g2.setColor(Theme.TEXT);
            g2.drawString(value, x + (barW - fm.stringWidth(value)) / 2f, y - 4);

            g2.setFont(Theme.regular(9));
            fm = g2.getFontMetrics();
            String name = item.name.length() > 9 ? item.name.substring(0, 9) : item.name;
            g2.setColor(Theme.MUTED);
            g2.drawString(name, x + (barW - fm.stringWidth(name)) / 2f, bottom + 14);
        }
        g2.dispose();
    }
}
