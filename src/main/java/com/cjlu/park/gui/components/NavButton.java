package com.cjlu.park.gui.components;

import com.cjlu.park.gui.Theme;

import javax.swing.JButton;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.MultipleGradientPaint;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.LinearGradientPaint;

/**
 * Frosted navigation pill. The pointer fades in a white surface and the blue
 * selection bar grows in from the left rather than appearing all at once.
 */
public class NavButton extends JButton {

    private boolean selected;
    private final Transition hover = new Transition(this, value -> repaint());
    private final Transition indicator = new Transition(this, value -> repaint());

    public NavButton(String text) {
        super(text);
        setFont(Theme.regular(14));
        setForeground(Theme.MUTED);
        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setRolloverEnabled(true);
        setHorizontalAlignment(LEFT);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(new EmptyBorder(11, 22, 11, 18));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent event) {
                hover.to(1f);
            }

            @Override
            public void mouseExited(MouseEvent event) {
                hover.to(0f);
            }
        });
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
        setFont(selected ? Theme.bold(14) : Theme.regular(14));
        // The bar slides in when a screen is chosen, but clears at once when the
        // user leaves it: a fading bar on a different screen reads as a bug.
        if (selected) {
            indicator.to(1f);
        } else {
            indicator.set(0f);
        }
        repaint();
    }

    @Override
    public boolean isSelected() {
        return selected;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth() - 20;
        int h = getHeight() - 4;
        float fade = hover.value();
        float bar = indicator.value();

        if (bar > 0f) {
            g2.setPaint(new LinearGradientPaint(0, 0, getWidth(), getHeight(),
                    new float[]{0f, 1f},
                    new Color[]{new Color(255, 255, 255, (int) (238 * bar)),
                            new Color(0xD5, 0xE7, 0xFB, (int) (238 * bar))},
                    MultipleGradientPaint.CycleMethod.NO_CYCLE));
            g2.fillRoundRect(10, 2, w, h, 12, 12);
        }
        if (fade > 0f) {
            g2.setColor(new Color(255, 255, 255, (int) (165 * fade * (1f - bar))));
            g2.fillRoundRect(10, 2, w, h, 12, 12);
        }
        if (fade > 0f && bar < 0.2f) {
            g2.setColor(new Color(0x6E, 0xA8, 0xE8, (int) (120 * fade)));
            g2.fillRoundRect(10, 12, 2, getHeight() - 24, 2, 2);
        }
        if (bar > 0f) {
            g2.setPaint(new LinearGradientPaint(0, 0, 0, getHeight(),
                    new float[]{0f, 1f},
                    new Color[]{new Color(0x6E, 0xA8, 0xE8), Theme.PRIMARY},
                    MultipleGradientPaint.CycleMethod.NO_CYCLE));
            g2.fillRoundRect(10, 10, (int) (3 + 3 * bar), getHeight() - 20, 3, 3);
        }

        g2.setFont(getFont());
        Color base = selected ? Theme.PRIMARY : Theme.MUTED;
        g2.setColor(fade > 0f && !selected ? blend(Theme.MUTED, Theme.PRIMARY, fade * 0.55f)
                : base);
        FontMetrics metrics = g2.getFontMetrics();
        int y = (getHeight() + metrics.getAscent() - metrics.getDescent()) / 2;
        g2.drawString(getText(), getInsets().left + (int) (9 * fade), y);
        g2.dispose();
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics metrics = getFontMetrics(getFont());
        return new Dimension(Math.max(180, metrics.stringWidth(getText()) + 60),
                metrics.getHeight() + 22);
    }

    private static Color blend(Color from, Color to, float amount) {
        return new Color(
                Math.round(from.getRed() + (to.getRed() - from.getRed()) * amount),
                Math.round(from.getGreen() + (to.getGreen() - from.getGreen()) * amount),
                Math.round(from.getBlue() + (to.getBlue() - from.getBlue()) * amount));
    }
}
