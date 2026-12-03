package com.cjlu.park.gui.components;

import com.cjlu.park.gui.Theme;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/** Translucent rounded card with a soft highlight on the top edge. */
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

        RoundRectangle2D shape = new RoundRectangle2D.Float(0, 0,
                getWidth() - 1, getHeight() - 1, radius, radius);
        g2.setColor(fill);
        g2.fill(shape);

        // A faint sheen, brightest at the top left, is what gives the glass look.
        java.awt.GradientPaint sheen = new java.awt.GradientPaint(
                0, 0, new Color(255, 255, 255, 16),
                getWidth(), getHeight(), new Color(255, 255, 255, 0));
        g2.setPaint(sheen);
        g2.fill(shape);

        g2.setColor(border);
        g2.draw(shape);
        g2.dispose();
        super.paintComponent(g);
    }
}
