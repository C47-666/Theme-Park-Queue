package com.cjlu.park.gui.components;

import com.cjlu.park.gui.Theme;

import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.MultipleGradientPaint;
import java.awt.Point;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.LinearGradientPaint;
import java.awt.geom.RoundRectangle2D;

/**
 * One figure on the dashboard. Under the pointer the whole card - text and all
 * - lifts towards the user, gains a deeper shadow and catches a small highlight
 * exactly where the mouse is inside it.
 */
public class StatCard extends RoundedPanel {

    private final JLabel valueLabel = new GradientLabel("–", Theme.PRIMARY, Theme.ACCENT);
    private final JLabel hintLabel = Theme.muted(" ");
    private final Transition hover = new Transition(this, value -> repaint());
    private Point pointer;

    public StatCard(String caption, String hint) {
        super(null);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(new EmptyBorder(16, 18, 16, 18));

        JLabel captionLabel = new JLabel(caption.toUpperCase());
        captionLabel.setFont(Theme.bold(11));
        captionLabel.setForeground(Theme.MUTED);

        valueLabel.setFont(Theme.bold(26));
        valueLabel.setForeground(Theme.TEXT);

        hintLabel.setText(hint);

        add(captionLabel);
        add(javax.swing.Box.createVerticalStrut(8));
        add(valueLabel);
        add(javax.swing.Box.createVerticalStrut(4));
        add(hintLabel);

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
            public void mouseMoved(MouseEvent event) {
                pointer = event.getPoint();
                // The transition may have settled already; the highlight still
                // has to follow the pointer inside the card.
                repaint();
            }
        });
    }

    /** Translate the entire card, including its labels, so it really lifts. */
    @Override
    public void paint(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        float h = hover.value();
        if (h > 0f) {
            g2.translate(0, -5f * h);
        }
        super.paint(g2);
        g2.dispose();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        float h = hover.value();
        if (h <= 0f) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        RoundRectangle2D shape = new RoundRectangle2D.Float(0, 0,
                getWidth() - 2, getHeight() - 3, 18, 18);

        g2.setPaint(new LinearGradientPaint(0, 0, 0, getHeight(),
                new float[]{0f, 1f},
                new Color[]{new Color(255, 255, 255, (int) (150 * h)),
                        new Color(0xCF, 0xE3, 0xFF, (int) (85 * h))},
                MultipleGradientPaint.CycleMethod.NO_CYCLE));
        g2.fill(shape);

        if (pointer != null) {
            Shape clip = g2.getClip();
            g2.clip(shape);
            float radius = Math.max(80f, getWidth() * 0.45f);
            g2.setPaint(new RadialGradientPaint(pointer, radius,
                    new float[]{0f, 1f},
                    new Color[]{new Color(255, 255, 255, (int) (105 * h)),
                            new Color(255, 255, 255, 0)},
                    MultipleGradientPaint.CycleMethod.NO_CYCLE));
            g2.fill(shape);
            g2.setClip(clip);
        }

        g2.setColor(new Color(0x2B, 0x6E, 0xBD, (int) (190 * h)));
        g2.fillRoundRect(0, 18, (int) (4 * h), getHeight() - 36, 4, 4);

        g2.setPaint(new LinearGradientPaint(0, 0, getWidth(), getHeight(),
                new float[]{0f, 1f},
                new Color[]{new Color(255, 255, 255, (int) (245 * h)),
                        new Color(0x6E, 0xA8, 0xE8, (int) (225 * h))},
                MultipleGradientPaint.CycleMethod.NO_CYCLE));
        g2.setStroke(new java.awt.BasicStroke(1.8f));
        g2.draw(shape);
        g2.dispose();
    }

    public void setValue(String value) {
        valueLabel.setText(value);
    }

    public void setHint(String hint) {
        hintLabel.setText(hint);
    }

    public void setValueColor(java.awt.Color color) {
        valueLabel.setForeground(color);
    }
}
