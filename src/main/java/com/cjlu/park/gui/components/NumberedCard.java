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
import java.awt.Point;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.LinearGradientPaint;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * A compact navigation card with a number badge and a small sparkline, like
 * the numbered tiles on the reference dashboard. The whole card is clickable.
 */
public class NumberedCard extends JComponent {

    private final String title;
    private final String description;
    private final String number;
    private final RouteIcon icon;
    private final MiniBars bars;
    private final Runnable action;
    private final Transition hover = new Transition(this, value -> repaint());
    private Point pointer;

    public NumberedCard(String title, String description, String number,
                        RouteIcon.Glyph glyph, MiniBars.Style style, int seed,
                        Runnable action) {
        this.title = title;
        this.description = description;
        this.number = number;
        this.icon = new RouteIcon(glyph);
        this.bars = new MiniBars(style, seed);
        this.action = action;
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent event) {
                pointer = event.getPoint();
                hover.to(1f);
            }

            @Override
            public void mouseExited(MouseEvent event) {
                pointer = null;
                hover.to(0f);
            }

            @Override
            public void mouseClicked(MouseEvent event) {
                action.run();
            }
        });
        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent event) {
                pointer = event.getPoint();
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        float h = hover.value();
        int w = getWidth();
        int ht = getHeight();

        g2.setColor(new Color(0x00, 0x00, 0x00, 30 + (int) (h * 30)));
        g2.fill(new RoundRectangle2D.Float(1, 3, w - 2, ht - 4, 14, 14));
        Shape card = new RoundRectangle2D.Float(0, 0, w - 1, ht - 3, 14, 14);
        g2.setPaint(new LinearGradientPaint(0, 0, w, ht,
                new float[]{0f, 1f},
                new Color[]{new Color(0x1B, 0x24, 0x42, 232),
                        new Color(0x14, 0x1C, 0x36, 232)}));
        g2.fill(card);

        if (pointer != null && h > 0f) {
            Shape clip = g2.getClip();
            g2.clip(card);
            g2.setPaint(new RadialGradientPaint(pointer, Math.max(100f, w * 0.5f),
                    new float[]{0f, 1f},
                    new Color[]{new Color(0x3D, 0xE0, 0xF0, (int) (42 * h)),
                            new Color(0x3D, 0xE0, 0xF0, 0)},
                    MultipleGradientPaint.CycleMethod.NO_CYCLE));
            g2.fill(card);
            g2.setClip(clip);
        }
        g2.setColor(new Color(0x3D, 0xE0, 0xF0, (int) (70 + 90 * h)));
        g2.setStroke(new BasicStroke(1f + h));
        g2.draw(card);

        // Icon tile.
        int tile = 26;
        g2.setPaint(new LinearGradientPaint(0, 0, tile, tile,
                new float[]{0f, 1f},
                new Color[]{new Color(0x23, 0x3C, 0x66), new Color(0x1A, 0x2C, 0x50)}));
        g2.fill(new RoundRectangle2D.Float(12, 11, tile, tile, 7, 7));
        icon.drawInto(g2, 17, 16, 16, Theme.CYAN);

        // Number badge in the top right.
        int badgeW = 24;
        g2.setColor(new Color(0x25, 0x35, 0x59));
        g2.fill(new RoundRectangle2D.Float(w - badgeW - 10, 11, badgeW, 18, 9, 9));
        g2.setFont(Theme.bold(10));
        FontMetrics bm = g2.getFontMetrics();
        g2.setColor(Theme.MUTED);
        g2.drawString(number, w - badgeW - 10 + (badgeW - bm.stringWidth(number)) / 2f, 24);

        // Title and description.
        int textX = 46;
        g2.setFont(Theme.bold(12));
        g2.setColor(Theme.TEXT);
        g2.drawString(title, textX, 23);

        g2.setFont(Theme.regular(10));
        g2.setColor(Theme.MUTED);
        wrap(g2, description, 12, 52, w - 108, 14, 3);

        // Sparkline on the right.
        int bw = Math.min(86, w / 3);
        bars.drawInto(g2, w - bw - 10, ht / 2 - 6, bw, 40);

        g2.dispose();
    }

    private static void wrap(Graphics2D g2, String text, int x, int y,
                             int maxWidth, int leading, int maxLines) {
        FontMetrics metrics = g2.getFontMetrics();
        StringBuilder line = new StringBuilder();
        int drawn = 0;
        for (String word : text.split(" ")) {
            String candidate = line.length() == 0 ? word : line + " " + word;
            if (metrics.stringWidth(candidate) > maxWidth && line.length() > 0) {
                g2.drawString(line.toString(), x, y + drawn * leading);
                drawn++;
                if (drawn >= maxLines) {
                    return;
                }
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(candidate);
            }
        }
        if (line.length() > 0 && drawn < maxLines) {
            g2.drawString(line.toString(), x, y + drawn * leading);
        }
    }
}
