package com.cjlu.park.gui.components;

import com.cjlu.park.gui.Theme;

import javax.swing.JButton;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;

/**
 * Flat, rounded button. The platform look and feel draws gradient buttons that
 * clash with the rest of the layout, so the two styles the application needs are
 * painted directly.
 */
public class FlatButton extends JButton {

    public enum Kind {
        PRIMARY, SECONDARY, DANGER
    }

    private final Kind kind;

    public FlatButton(String text, Kind kind) {
        super(text);
        this.kind = kind;
        setFont(Theme.bold(13));
        setForeground(kind == Kind.SECONDARY ? Theme.TEXT : Color.WHITE);
        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(new EmptyBorder(9, 18, 9, 18));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color fill = fill();
        if (getModel().isRollover()) {
            fill = fill.darker();
        }
        if (!isEnabled()) {
            fill = kind == Kind.SECONDARY ? new Color(0xF6F8F9) : blend(fill, Color.WHITE, 0.55);
        }
        g2.setColor(fill);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
        if (kind == Kind.SECONDARY) {
            g2.setColor(Theme.BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
        }

        g2.setFont(getFont());
        FontMetrics metrics = g2.getFontMetrics();
        String text = getText() == null ? "" : getText();
        int x = (getWidth() - metrics.stringWidth(text)) / 2;
        int y = (getHeight() + metrics.getAscent() - metrics.getDescent()) / 2;
        g2.setColor(isEnabled() ? getForeground() : Theme.MUTED);
        g2.drawString(text, x, y);
        g2.dispose();
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics metrics = getFontMetrics(getFont());
        Insets insets = getInsets();
        String text = getText() == null ? "" : getText();
        int width = metrics.stringWidth(text) + insets.left + insets.right;
        int height = metrics.getHeight() + insets.top + insets.bottom;
        return new Dimension(Math.max(width, 40), Math.max(height, 28));
    }

    private Color fill() {
        switch (kind) {
            case DANGER:
                return Theme.DANGER;
            case SECONDARY:
                return Color.WHITE;
            default:
                return Theme.PRIMARY;
        }
    }

    private static Color blend(Color from, Color to, double ratio) {
        int r = (int) Math.round(from.getRed() * (1 - ratio) + to.getRed() * ratio);
        int g = (int) Math.round(from.getGreen() * (1 - ratio) + to.getGreen() * ratio);
        int b = (int) Math.round(from.getBlue() * (1 - ratio) + to.getBlue() * ratio);
        return new Color(r, g, b);
    }
}
