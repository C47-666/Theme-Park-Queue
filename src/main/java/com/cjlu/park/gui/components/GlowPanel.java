package com.cjlu.park.gui.components;

import com.cjlu.park.gui.Theme;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.MultipleGradientPaint;
import java.awt.Point;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;

/** Pale blue sky with soft light blooms behind the frosted cards. */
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

        g2.setPaint(new java.awt.GradientPaint(0, 0, new Color(0xB6CCEA),
                w, h, new Color(0xE4EEFB)));
        g2.fillRect(0, 0, w, h);

        glow(g2, new Point((int) (w * 0.15), (int) (h * 0.08)), w * 0.62f,
                new Color(255, 255, 255, 120));
        glow(g2, new Point((int) (w * 0.92), (int) (h * 0.70)), h * 0.90f,
                new Color(0x7F, 0xAF, 0xE8, 70));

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
