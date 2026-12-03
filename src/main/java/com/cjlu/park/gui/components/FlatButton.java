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

/** Pill-shaped buttons in the three styles used by the application. */
public class FlatButton extends JButton {

    public enum Kind {
        PRIMARY, SECONDARY, DANGER
    }

    private final Kind kind;

    public FlatButton(String text, Kind kind) {
        super(text);
        this.kind = kind;
        setFont(Theme.bold(13));
        setForeground(kind == Kind.SECONDARY ? Theme.TEXT : Theme.PRIMARY_FOREGROUND);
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
            fill = kind == Kind.SECONDARY ? Theme.SIDEBAR_SELECTED : lighten(fill);
        }
        if (!isEnabled()) {
            fill = new Color(fill.getRed(), fill.getGreen(), fill.getBlue(), 110);
        }
        g2.setColor(fill);
        int h = getHeight() - 1;
        g2.fillRoundRect(0, 0, getWidth() - 1, h, h, h);
        if (kind == Kind.SECONDARY) {
            g2.setColor(Theme.BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, h, h, h);
        }

        g2.setFont(getFont());
        FontMetrics metrics = g2.getFontMetrics();
        String text = getText() == null ? "" : getText();
        int x = (getWidth() - metrics.stringWidth(text)) / 2;
        int y = (getHeight() + metrics.getAscent() - metrics.getDescent()) / 2;
        g2.setColor(isEnabled()
                ? (kind == Kind.SECONDARY ? Theme.TEXT : Theme.PRIMARY_FOREGROUND)
                : Theme.MUTED);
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
                return new Color(0x34, 0x37, 0x4D, 235);
            default:
                return Theme.PRIMARY;
        }
    }

    private static Color lighten(Color color) {
        return new Color(Math.min(255, color.getRed() + 18),
                Math.min(255, color.getGreen() + 18),
                Math.min(255, color.getBlue() + 18),
                color.getAlpha());
    }
}
