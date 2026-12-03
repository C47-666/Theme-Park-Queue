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
            g2.setColor(new Color(0x3B, 0x6B, 0xB0, 8 + layer * 6));
            g2.fill(new RoundRectangle2D.Float(1, layer,
                    getWidth() - 2, getHeight() - 2, radius, radius));
        }

        RoundRectangle2D shape = new RoundRectangle2D.Float(0, 0,
                getWidth() - 2, getHeight() - 3, radius, radius);
        g2.setPaint(new java.awt.GradientPaint(0, 0, new Color(255, 255, 255, 210),
                0, getHeight(), new Color(0xE8, 0xF2, 0xFF, 180)));
        g2.fill(shape);

        g2.setPaint(new java.awt.GradientPaint(0, 0, new Color(255, 255, 255, 150),
                0, getHeight(), new Color(255, 255, 255, 15)));
        g2.fill(shape);

        g2.setPaint(new java.awt.GradientPaint(0, 0, new Color(255, 255, 255, 235),
                getWidth(), getHeight(), new Color(0x6F, 0xA8, 0xE8, 190)));
        g2.setStroke(new java.awt.BasicStroke(1.4f));
        g2.draw(shape);
        g2.dispose();
        super.paintComponent(g);
    }
}
