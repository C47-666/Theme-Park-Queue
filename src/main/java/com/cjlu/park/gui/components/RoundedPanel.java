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

        RoundRectangle2D shadow = new RoundRectangle2D.Float(1, 3,
                getWidth() - 2, getHeight() - 2, radius, radius);
        g2.setColor(new Color(0x3B, 0x6B, 0xB0, 22));
        g2.fill(shadow);

        RoundRectangle2D shape = new RoundRectangle2D.Float(0, 0,
                getWidth() - 2, getHeight() - 3, radius, radius);
        g2.setColor(fill);
        g2.fill(shape);

        g2.setPaint(new java.awt.GradientPaint(0, 0, new Color(255, 255, 255, 125),
                0, getHeight(), new Color(255, 255, 255, 20)));
        g2.fill(shape);

        g2.setColor(border);
        g2.draw(shape);
        g2.dispose();
        super.paintComponent(g);
    }
}
