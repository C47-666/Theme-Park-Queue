package com.cjlu.park.gui.components;

import com.cjlu.park.gui.Theme;

import javax.swing.JLabel;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** A heading whose text is painted with a vertical blue gradient. */
public class GradientLabel extends JLabel {

    private final Color from;
    private final Color to;

    public GradientLabel(String text, Color from, Color to) {
        super(text);
        this.from = from;
        this.to = to;
        setFont(Theme.bold(22));
        setForeground(from);
    }

    @Override
    protected void paintComponent(Graphics g) {
        String text = getText();
        if (text == null || text.isEmpty()) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        FontMetrics metrics = g2.getFontMetrics(getFont());
        int y = (getHeight() + metrics.getAscent() - metrics.getDescent()) / 2;
        int x;
        switch (getHorizontalAlignment()) {
            case CENTER:
                x = (getWidth() - metrics.stringWidth(text)) / 2;
                break;
            case RIGHT:
                x = getWidth() - metrics.stringWidth(text) - getInsets().right;
                break;
            default:
                x = getInsets().left;
                break;
        }
        g2.setPaint(new java.awt.GradientPaint(0, 0, from, 0, getHeight(), to));
        g2.drawString(text, x, y);
        g2.dispose();
    }
}
