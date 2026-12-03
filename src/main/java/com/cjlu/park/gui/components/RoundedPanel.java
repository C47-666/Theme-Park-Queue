package com.cjlu.park.gui.components;

import com.cjlu.park.gui.Theme;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/** Frosted white card with a soft drop shadow and a bright top edge. */
public class RoundedPanel extends JPanel {

    private final int radius;
    private Color fill;
    private Color border;

    public RoundedPanel(LayoutManager layout) {
        super(layout);
        this.radius = 18;
        this.fill = Theme.SURFACE;
        this.border = Theme.BORDER;
        setOpaque(false);
    }

    public void setFill(Color fill) {
        this.fill = fill;
        repaint();
    }

    public void setBorderColor(Color border) {
        this.border = border;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        for (int layer = 3; layer >= 1; layer--) {
            g2.setColor(new Color(0x00, 0x00, 0x00, 22 + layer * 12));
            g2.fill(new RoundRectangle2D.Float(1, layer,
                    getWidth() - 2, getHeight() - 2, radius, radius));
        }

        RoundRectangle2D shape = new RoundRectangle2D.Float(0, 0,
                getWidth() - 2, getHeight() - 3, radius, radius);
        g2.setPaint(new java.awt.GradientPaint(0, 0, new Color(0x1C, 0x27, 0x46, 226),
                0, getHeight(), new Color(0x13, 0x1B, 0x34, 226)));
        g2.fill(shape);

        g2.setPaint(new java.awt.GradientPaint(0, 0, new Color(255, 255, 255, 26),
                0, getHeight() * 0.45f, new Color(255, 255, 255, 0)));
        g2.fill(shape);

        g2.setPaint(new java.awt.GradientPaint(0, 0, new Color(0x3D, 0xE0, 0xF0, 105),
                getWidth(), getHeight(), new Color(0xA7, 0x6B, 0xFF, 95)));
        g2.setStroke(new java.awt.BasicStroke(1.4f));
        g2.draw(shape);
        g2.dispose();
        super.paintComponent(g);
    }
}
