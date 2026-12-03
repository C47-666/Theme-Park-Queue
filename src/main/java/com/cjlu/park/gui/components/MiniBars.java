package com.cjlu.park.gui.components;

import com.cjlu.park.gui.Theme;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.util.Random;

/**
 * A tiny bar sparkline used as decoration on navigation cards. Values are
 * generated from a fixed seed so a card looks the same on every repaint.
 */
public class MiniBars extends JComponent {

    public enum Style {
        BARS, WAVE
    }

    private final Style style;
    private final int[] values = new int[11];

    public MiniBars(Style style, int seed) {
        this.style = style;
        Random random = new Random(seed);
        for (int i = 0; i < values.length; i++) {
            values[i] = 20 + random.nextInt(78);
        }
        setOpaque(false);
    }

    @Override
    public java.awt.Dimension getPreferredSize() {
        return new java.awt.Dimension(90, 42);
    }

    @Override
    protected void paintComponent(Graphics g) {
        drawInto((Graphics2D) g, 0, 0, getWidth(), getHeight());
    }

    /** Draws the sparkline at an arbitrary position inside the graphics. */
    public void drawInto(Graphics g, int x0, int y0, int w, int h) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.translate(x0, y0);
        int count = values.length;
        float slot = w / (float) count;
        float barWidth = Math.max(2f, slot * 0.56f);

        for (int i = 0; i < count; i++) {
            float bh = h * values[i] / 100f;
            float x = i * slot + (slot - barWidth) / 2f;
            float y = h - bh;
            Color color = i == count - 1 ? Theme.CYAN
                    : new Color(0x4A, 0x9E, 0xFF, 90 + i * 8);
            g2.setPaint(new java.awt.LinearGradientPaint(0, y, 0, h,
                    new float[]{0f, 1f},
                    new Color[]{color, new Color(color.getRed(), color.getGreen(),
                            color.getBlue(), 20)}));
            if (style == Style.WAVE) {
                g2.fill(new RoundRectangle2D.Float(x, y, barWidth, bh, 1.5f, 1.5f));
            } else {
                g2.fill(new RoundRectangle2D.Float(x, y, barWidth, bh, 2f, 2f));
            }
        }
        g2.dispose();
    }
}
