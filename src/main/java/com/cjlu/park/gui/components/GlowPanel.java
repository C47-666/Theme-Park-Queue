package com.cjlu.park.gui.components;

import com.cjlu.park.gui.Theme;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.MultipleGradientPaint;
import java.awt.Point;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.CubicCurve2D;
import java.awt.LinearGradientPaint;

/**
 * The sky behind the cards: a three-stop diagonal blue gradient, two soft light
 * blooms and the sweeping white ribbons that appear in the reference image.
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

        g2.setPaint(new LinearGradientPaint(0, 0, w, h,
                new float[]{0f, 0.48f, 1f},
                new Color[]{new Color(0x7FAEE4), new Color(0xEAF4FF), new Color(0x9DBFE9)},
                MultipleGradientPaint.CycleMethod.NO_CYCLE));
        g2.fillRect(0, 0, w, h);

        glow(g2, new Point((int) (w * 0.12), (int) (h * 0.06)), w * 0.55f,
                new Color(255, 255, 255, 135));
        glow(g2, new Point((int) (w * 0.94), (int) (h * 0.72)), h * 0.85f,
                new Color(0x6F, 0xA8, 0xE8, 95));
        glow(g2, new Point((int) (w * 0.48), (int) (h * 0.52)), h * 0.60f,
                new Color(255, 255, 255, 70));

        // Three translucent ribbons sweeping up from the lower left.
        ribbon(g2, w, h, 1.22f, 70f, new Color(255, 255, 255, 95));
        ribbon(g2, w, h, 1.30f, 14f, new Color(255, 255, 255, 180));
        ribbon(g2, w, h, 1.40f, 36f, new Color(255, 255, 255, 110));

        g2.dispose();
    }

    private void ribbon(Graphics2D g2, int w, int h, double offset, float width, Color color) {
        CubicCurve2D curve = new CubicCurve2D.Float(
                -w * 0.08f, (float) (h * offset),
                w * 0.22f, (float) (h * (offset - 0.18)),
                w * 0.45f, (float) (h * (offset - 0.30)),
                w * 0.82f, (float) (h * (offset - 0.36)));
        g2.setStroke(new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(color);
        g2.draw(curve);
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
