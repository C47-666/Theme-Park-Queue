package com.cjlu.park.gui.components;

import com.cjlu.park.gui.Theme;

import javax.swing.JButton;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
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
 * Pill buttons with a little life in them: the surface lifts and brightens
 * under the pointer, a band of light sweeps across, and a ripple starts where
 * the button was actually pressed. All of it runs on the event thread and
 * settles back to a completely static state.
 */
public class FlatButton extends JButton {

    public enum Kind {
        PRIMARY, SECONDARY, DANGER
    }

    private final Kind kind;
    private final Transition hover = new Transition(this, value -> repaint());
    private final Transition sweep = new Transition(this, value -> repaint());
    private Point pressedPoint;
    private Point pointer;
    private long pressedAt;
    private Timer ripple;

    public FlatButton(String text, Kind kind) {
        super(text);
        this.kind = kind;
        setFont(Theme.bold(13));
        setForeground(kind == Kind.SECONDARY ? Theme.CYAN : Color.WHITE);
        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(new EmptyBorder(9, 18, 9, 18));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent event) {
                pointer = event.getPoint();
                hover.to(1f);
                sweep.to(1f);
            }

            @Override
            public void mouseMoved(MouseEvent event) {
                pointer = event.getPoint();
                // The pointer highlight has to move even after hover settles.
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent event) {
                pointer = null;
                hover.to(0f);
                sweep.to(0f);
                pressedPoint = null;
            }

            @Override
            public void mousePressed(MouseEvent event) {
                pointer = event.getPoint();
                pressedPoint = event.getPoint();
                pressedAt = System.currentTimeMillis();
                if (ripple == null) {
                    ripple = new Timer(16, e -> repaint());
                    ripple.setRepeats(true);
                }
                ripple.restart();
            }

        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        float h = hover.value();
        // The whole pill grows slightly towards the pointer.
        if (h > 0f) {
            double scale = 1 + 0.055 * h;
            g2.translate(getWidth() / 2.0, getHeight() / 2.0);
            g2.scale(scale, scale);
            g2.translate(-getWidth() / 2.0, -getHeight() / 2.0);
        }
        int w = getWidth() - 1;
        int height = getHeight() - 1;
        int radius = height;

        // Layered low-alpha outlines read as a soft shadow that deepens on hover.
        for (int layer = 3; layer >= 1; layer--) {
            g2.setColor(new Color(0x1F, 0x52, 0x8F, 6 + layer * 4 + (int) (h * 9)));
            g2.fill(new RoundRectangle2D.Float(1, layer + h * 1.5f,
                    w - 1, height - 1, radius, radius));
        }

        Color base = isEnabled() ? fill() : new Color(0x2A, 0x35, 0x52, 150);
        Color fill = isEnabled() ? mix(base, lighter(base), h * 0.55f) : base;
        Shape shape = new RoundRectangle2D.Float(0, h, w, height - h * 2, radius, radius);

        g2.setPaint(new java.awt.GradientPaint(0, h, lighter(fill), 0, height, fill));
        g2.fill(shape);

        if (kind != Kind.SECONDARY && isEnabled()) {
            g2.setPaint(new java.awt.GradientPaint(0, 0, new Color(255, 255, 255, 70),
                    0, height / 2f, new Color(255, 255, 255, 0)));
            g2.fill(shape);
        }

        // A band of light travels with the pointer, brightest halfway through.
        float s = sweep.value();
        if (isEnabled() && s > 0.02f && s < 0.98f) {
            float strength = (float) Math.sin(Math.PI * s);
            int band = Math.max(36, w / 3);
            float x = -band + s * (w + band);
            g2.setPaint(new LinearGradientPaint(x, 0, x + band, height,
                    new float[]{0f, 0.5f, 1f},
                    new Color[]{new Color(255, 255, 255, 0),
                            new Color(255, 255, 255, (int) (180 * strength)),
                            new Color(255, 255, 255, 0)},
                    MultipleGradientPaint.CycleMethod.NO_CYCLE));
            g2.fill(shape);
        }

        // A small highlight sits under the pointer inside the button.
        if (isEnabled() && h > 0f && pointer != null) {
            Shape clip = g2.getClip();
            g2.clip(shape);
            float glowRadius = Math.max(70f, getWidth() * 0.42f);
            g2.setPaint(new RadialGradientPaint(pointer, glowRadius,
                    new float[]{0f, 1f},
                    new Color[]{new Color(255, 255, 255, (int) (95 * h)),
                            new Color(255, 255, 255, 0)},
                    MultipleGradientPaint.CycleMethod.NO_CYCLE));
            g2.fill(shape);
            g2.setClip(clip);
        }

        // Ripple from the exact point that was pressed.
        if (pressedPoint != null) {
            long elapsed = System.currentTimeMillis() - pressedAt;
            if (elapsed < 560) {
                float t = elapsed / 560f;
                float r = 8 + t * Math.max(getWidth(), getHeight()) * 0.8f;
                int alpha = (int) (155 * (1 - t));
                Shape clip = g2.getClip();
                g2.clip(shape);
                g2.setPaint(new RadialGradientPaint(pressedPoint, r,
                        new float[]{0f, 0.72f, 1f},
                        new Color[]{new Color(255, 255, 255, alpha),
                                new Color(255, 255, 255, alpha / 2),
                                new Color(255, 255, 255, 0)},
                        MultipleGradientPaint.CycleMethod.NO_CYCLE));
                g2.fill(shape);
                g2.setClip(clip);
            } else {
                pressedPoint = null;
                if (ripple != null) {
                    ripple.stop();
                }
            }
        }

        g2.setColor(kind == Kind.SECONDARY
                ? new Color(0x3D, 0xE0, 0xF0, 130) : new Color(0x3D, 0xE0, 0xF0, 170));
        g2.draw(shape);

        g2.setFont(getFont());
        FontMetrics metrics = g2.getFontMetrics();
        String text = getText() == null ? "" : getText();
        int x = (getWidth() - metrics.stringWidth(text)) / 2;
        int y = (getHeight() + metrics.getAscent() - metrics.getDescent()) / 2 - (int) h;
        g2.setColor(isEnabled()
                ? (kind == Kind.SECONDARY ? Theme.CYAN : Color.WHITE)
                : Theme.MUTED);
        g2.drawString(text, x, y);
        g2.dispose();
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics metrics = getFontMetrics(getFont());
        Insets insets = getInsets();
        String text = getText() == null ? "" : getText();
        int width = metrics.stringWidth(text) + insets.left + insets.right;
        int height = metrics.getHeight() + insets.top + insets.bottom;
        return new Dimension(Math.max(width, 40), Math.max(height, 28));
    }

    private static Color mix(Color a, Color b, float amount) {
        return new Color(
                Math.round(a.getRed() + (b.getRed() - a.getRed()) * amount),
                Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * amount),
                Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * amount),
                a.getAlpha());
    }

    private static Color lighter(Color color) {
        return new Color(Math.min(255, color.getRed() + 38),
                Math.min(255, color.getGreen() + 38),
                Math.min(255, color.getBlue() + 38), color.getAlpha());
    }

    private Color fill() {
        switch (kind) {
            case DANGER:
                return Theme.DANGER;
            case SECONDARY:
                return new Color(0x1D, 0x28, 0x48, 235);
            default:
                return Theme.PRIMARY;
        }
    }
}
