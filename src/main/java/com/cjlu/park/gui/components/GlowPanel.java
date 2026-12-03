package com.cjlu.park.gui.components;

import com.cjlu.park.gui.Theme;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.LayoutManager;
import java.awt.MultipleGradientPaint;
import java.awt.Point;
import java.awt.RenderingHints;

/**
 * Background of the content area: the dark base with two very soft coloured
 * glows, like the light bleeding through the glass in the reference design.
 */
public class GlowPanel extends JPanel {

    public GlowPanel(LayoutManager layout) {
        super(layout);
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        g2.setColor(Theme.BACKGROUND);
        g2.fillRect(0, 0, w, h);

        glow(g2, new Point((int) (w * 0.12), (int) (h * 0.08)), w * 0.65f,
                new Color(0x8E, 0x6C, 0x96, 62));
        glow(g2, new Point((int) (w * 0.98), (int) (h * 0.62)), h * 0.95f,
                new Color(0x6E, 0x6C, 0xA0, 50));

        g2.dispose();
    }

    private void glow(Graphics2D g2, Point center, float radius, Color color) {
        if (radius <= 0) {
            return;
        }
        RadialGradientPaint paint = new RadialGradientPaint(center, radius,
                new float[]{0f, 1f},
                new Color[]{color, new Color(color.getRed(), color.getGreen(),
                        color.getBlue(), 0)},
                MultipleGradientPaint.CycleMethod.NO_CYCLE);
        g2.setPaint(paint);
        g2.fillRect(0, 0, getWidth(), getHeight());
    }
}
