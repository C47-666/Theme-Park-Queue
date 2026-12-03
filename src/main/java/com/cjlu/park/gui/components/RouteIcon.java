package com.cjlu.park.gui.components;

import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/**
 * A line icon drawn with Java2D so the navigation cards do not depend on an
 * icon font. Every glyph uses a 24x24 grid and a 1.8px stroke. The drawing
 * method is public so a card can paint the icon at any position directly,
 * without relying on Swing's component coordinate system.
 */
public class RouteIcon extends JComponent {

    public enum Glyph {
        DASHBOARD, SIMULATION, LIVE, RESULTS, HISTORY, COMPARE, RIDES, ARROW
    }

    private final Glyph glyph;
    private Color color = new Color(0x2B6EBD);

    public RouteIcon(Glyph glyph) {
        this.glyph = glyph;
        setOpaque(false);
        setSize(26, 26);
    }

    public void setGlyphColor(Color color) {
        this.color = color;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        drawInto((Graphics2D) g, 0, 0, Math.min(getWidth(), getHeight()), color);
    }

    /** Paints the glyph at an arbitrary position inside the given graphics. */
    public void drawInto(Graphics2D g, int x, int y, int size, Color tint) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.translate(x, y);
        g2.scale(size / 24f, size / 24f);
        g2.setColor(tint == null ? color : tint);
        Stroke old = g2.getStroke();
        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        switch (glyph) {
            case DASHBOARD:
                g2.draw(new RoundRectangle2D.Float(3, 3, 7, 7, 2, 2));
                g2.draw(new RoundRectangle2D.Float(14, 3, 7, 7, 2, 2));
                g2.draw(new RoundRectangle2D.Float(3, 14, 7, 7, 2, 2));
                g2.draw(new RoundRectangle2D.Float(14, 14, 7, 7, 2, 2));
                break;
            case SIMULATION:
                g2.draw(new Line2D.Float(3, 7, 21, 7));
                g2.draw(new Line2D.Float(3, 17, 21, 17));
                g2.fill(new Ellipse2D.Float(8, 4, 6, 6));
                g2.fill(new Ellipse2D.Float(15, 14, 6, 6));
                break;
            case LIVE:
                Path2D trace = new Path2D.Float();
                trace.moveTo(2, 13);
                trace.lineTo(6, 13);
                trace.lineTo(9, 6);
                trace.lineTo(13, 19);
                trace.lineTo(16, 11);
                trace.lineTo(19, 13);
                trace.lineTo(22, 13);
                g2.draw(trace);
                break;
            case RESULTS:
                g2.draw(new Line2D.Float(3, 21, 21, 21));
                g2.fill(new RoundRectangle2D.Float(5, 13, 3.6f, 8, 1.5f, 1.5f));
                g2.fill(new RoundRectangle2D.Float(10.2f, 8, 3.6f, 13, 1.5f, 1.5f));
                g2.fill(new RoundRectangle2D.Float(15.4f, 4, 3.6f, 17, 1.5f, 1.5f));
                break;
            case HISTORY:
                g2.draw(new Ellipse2D.Float(3, 3, 18, 18));
                g2.draw(new Line2D.Float(12, 7, 12, 12));
                g2.draw(new Line2D.Float(12, 12, 16, 15));
                break;
            case COMPARE:
                g2.draw(new Line2D.Float(3, 20, 21, 20));
                g2.fill(new RoundRectangle2D.Float(5, 11, 4, 9, 1.5f, 1.5f));
                g2.fill(new RoundRectangle2D.Float(15, 5, 4, 15, 1.5f, 1.5f));
                g2.draw(new Line2D.Float(9, 8, 15, 8));
                g2.draw(new Line2D.Float(13, 5, 16, 8));
                g2.draw(new Line2D.Float(13, 11, 16, 8));
                break;
            case RIDES:
                g2.draw(new Ellipse2D.Float(3.5f, 3.5f, 17, 17));
                g2.draw(new Line2D.Float(12, 3.5f, 12, 20.5f));
                g2.draw(new Line2D.Float(3.5f, 12, 20.5f, 12));
                g2.fill(new RoundRectangle2D.Float(10, 20, 4, 3, 1, 1));
                break;
            case ARROW:
                g2.draw(new Line2D.Float(3, 12, 20, 12));
                g2.draw(new Line2D.Float(15, 7, 20, 12));
                g2.draw(new Line2D.Float(15, 17, 20, 12));
                break;
            default:
                break;
        }
        g2.setStroke(old);
        g2.dispose();
    }
}
