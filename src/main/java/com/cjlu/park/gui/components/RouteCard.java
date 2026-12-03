package com.cjlu.park.gui.components;

import com.cjlu.park.gui.Theme;

import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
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
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;

/**
 * One destination on the home screen: a title, a one-line explanation and a
 * line icon. The whole card is the hit target and reacts to the pointer by
 * lifting, tinting its icon and drawing an arrow that slides into view.
 */
public class RouteCard extends JComponent {

    private final String title;
    private final String description;
    private final RouteIcon icon;
    private final Runnable action;
    private final Transition hover = new Transition(this, value -> repaint());
    private Point pointer;
    private boolean armed;

    public RouteCard(String title, String description, RouteIcon.Glyph glyph, Runnable action) {
        this.title = title;
        this.description = description;
        this.icon = new RouteIcon(glyph);
        this.action = action;
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setToolTipText(description);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent event) {
                pointer = event.getPoint();
                hover.to(1f);
            }

            @Override
            public void mouseExited(MouseEvent event) {
                pointer = null;
                armed = false;
                hover.to(0f);
            }

            @Override
            public void mousePressed(MouseEvent event) {
                armed = true;
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent event) {
                if (!armed) {
                    return;
                }
                armed = false;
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
    public Dimension getPreferredSize() {
        return new Dimension(260, 132);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        float h = hover.value();
        int w = getWidth();
        int ht = getHeight();

        // Shadow grows as the card lifts.
        for (int layer = 3; layer >= 1; layer--) {
            g2.setColor(new Color(0x1F, 0x52, 0x8F, 6 + layer * 4 + (int) (h * 10)));
            g2.fill(new RoundRectangle2D.Float(1, layer + h * 3f,
                    w - 2, ht - 3, 18, 18));
        }

        Shape card = new RoundRectangle2D.Float(0, h * 3f, w - 1, ht - 3 - h * 4f, 18, 18);
        g2.setPaint(new LinearGradientPaint(0, 0, 0, ht,
                new float[]{0f, 1f},
                new Color[]{new Color(255, 255, 255, (int) (196 + 30 * h)),
                        new Color(0xE7, 0xF1, 0xFE, (int) (168 + 30 * h))},
                MultipleGradientPaint.CycleMethod.NO_CYCLE));
        g2.fill(card);

        if (pointer != null && h > 0f) {
            Shape clip = g2.getClip();
            g2.clip(card);
            g2.setPaint(new RadialGradientPaint(pointer, Math.max(120f, w * 0.5f),
                    new float[]{0f, 1f},
                    new Color[]{new Color(255, 255, 255, (int) (110 * h)),
                            new Color(255, 255, 255, 0)},
                    MultipleGradientPaint.CycleMethod.NO_CYCLE));
            g2.fill(card);
            g2.setClip(clip);
        }

        g2.setPaint(new LinearGradientPaint(0, 0, w, ht,
                new float[]{0f, 1f},
                new Color[]{new Color(255, 255, 255, (int) (230 * (0.6 + 0.4 * h))),
                        new Color(0x6E, 0xA8, 0xE8, (int) (150 * (0.6 + 0.6 * h)))},
                MultipleGradientPaint.CycleMethod.NO_CYCLE));
        g2.setStroke(new BasicStroke(1.2f + h));
        g2.draw(card);

        // Icon tile in the top left.
        int tileX = 16;
        int tileY = 16 + (int) (h * 2);
        int tile = 40;
        g2.setPaint(new LinearGradientPaint(tileX, tileY, tileX + tile, tileY + tile,
                new float[]{0f, 1f},
                new Color[]{blend(Theme.ACCENT, Theme.PRIMARY, h), Theme.PRIMARY},
                MultipleGradientPaint.CycleMethod.NO_CYCLE));
        g2.fill(new RoundRectangle2D.Float(tileX, tileY, tile, tile, 12, 12));
        icon.drawInto(g2, tileX + 7, tileY + 7, 26, Color.WHITE);

        // Title and description.
        int textX = tileX + tile + 14;
        int titleY = tileY + 18;
        g2.setFont(Theme.bold(14));
        g2.setColor(Theme.TEXT);
        g2.drawString(title, textX, titleY);

        g2.setFont(Theme.regular(11));
        g2.setColor(Theme.MUTED);
        wrap(g2, description, textX, titleY + 18, w - textX - 18, 15, 2);

        // A chevron fades and slides in at the bottom right.
        int arrowX = w - 34 - (int) (6 * (1 - h));
        int arrowY = ht - 34;
        g2.setColor(new Color(0x2B, 0x6E, 0xBD, (int) (60 + 160 * h)));
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Line2D.Float(arrowX, arrowY, arrowX + 9, arrowY));
        g2.draw(new Line2D.Float(arrowX + 5, arrowY - 4, arrowX + 9, arrowY));
        g2.draw(new Line2D.Float(arrowX + 5, arrowY + 4, arrowX + 9, arrowY));

        g2.dispose();
    }

    private static Color blend(Color from, Color to, float amount) {
        return new Color(
                Math.round(from.getRed() + (to.getRed() - from.getRed()) * amount),
                Math.round(from.getGreen() + (to.getGreen() - from.getGreen()) * amount),
                Math.round(from.getBlue() + (to.getBlue() - from.getBlue()) * amount));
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
