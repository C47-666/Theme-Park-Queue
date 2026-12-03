package com.cjlu.park.gui.components;

import com.cjlu.park.gui.Theme;

import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.MultipleGradientPaint;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.LinearGradientPaint;

/**
 * A glowing ring with a short caption in the middle, used on the home screen
 * to name the policy with the lowest average wait.
 */
public class DonutGauge extends JComponent {

    private String top = "Lowest";
    private String middle = "Average Wait";
    private String value = "-";
    private double fraction = 0.72;

    public DonutGauge() {
        setOpaque(false);
    }

    public void setText(String top, String middle, String value) {
        this.top = top;
        this.middle = middle;
        this.value = value;
        repaint();
    }

    /** Fills the ring from 0 to 1. */
    public void setFraction(double fraction) {
        this.fraction = Math.max(0.05, Math.min(1.0, fraction));
        repaint();
    }

    @Override
    public java.awt.Dimension getPreferredSize() {
        return new java.awt.Dimension(190, 190);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        int diameter = Math.min(w, h) - 16;
        float x = (w - diameter) / 2f;
        float y = (h - diameter) / 2f;
        float cx = w / 2f;
        float cy = h / 2f;

        // Dotted radial background, like an instrument panel.
        g2.setColor(new Color(0x3D, 0xE0, 0xF0, 22));
        for (int i = 0; i < 36; i++) {
            double angle = i / 36.0 * Math.PI * 2;
            float inner = diameter * 0.56f;
            float outer = diameter * 0.60f;
            g2.draw(new Line2D.Float(cx + (float) Math.cos(angle) * inner,
                    cy + (float) Math.sin(angle) * inner,
                    cx + (float) Math.cos(angle) * outer,
                    cy + (float) Math.sin(angle) * outer));
        }

        float inset = 20f;
        float d = diameter - inset * 2;
        g2.setColor(new Color(0x24, 0x30, 0x50, 220));
        g2.setStroke(new BasicStroke(11f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Ellipse2D.Float(x + inset, y + inset, d, d));

        double sweep = 360.0 * fraction;
        Shape arc = new Arc2D.Float(x + inset, y + inset, d, d,
                -90, (float) sweep, Arc2D.OPEN);
        g2.setPaint(new LinearGradientPaint(x, y, x + diameter, y + diameter,
                new float[]{0f, 0.5f, 1f},
                new Color[]{Theme.CYAN, Theme.PRIMARY, Theme.VIOLET},
                MultipleGradientPaint.CycleMethod.NO_CYCLE));
        g2.setStroke(new BasicStroke(11f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(arc);

        // Centre text.
        g2.setFont(Theme.bold(10));
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(Theme.MUTED);
        g2.drawString(top, cx - fm.stringWidth(top) / 2f, cy - 18);
        g2.setFont(Theme.regular(10));
        fm = g2.getFontMetrics();
        g2.setColor(Theme.TEXT);
        g2.drawString(middle, cx - fm.stringWidth(middle) / 2f, cy - 3);

        g2.setFont(Theme.bold(11));
        fm = g2.getFontMetrics();
        g2.setColor(Theme.CYAN);
        g2.drawString(value, cx - fm.stringWidth(value) / 2f, cy + 16);

        g2.dispose();
    }
}
