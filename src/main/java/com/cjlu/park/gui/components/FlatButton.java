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

/** Pill buttons: solid blue for the main action, frosted white for the rest. */
public class FlatButton extends JButton {

    public enum Kind {
        PRIMARY, SECONDARY, DANGER
    }

    private final Kind kind;

    public FlatButton(String text, Kind kind) {
        super(text);
        this.kind = kind;
        setFont(Theme.bold(13));
        setForeground(kind == Kind.SECONDARY ? Theme.PRIMARY : Color.WHITE);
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
            fill = new Color(Math.max(0, fill.getRed() - 12),
                    Math.max(0, fill.getGreen() - 12),
                    Math.max(0, fill.getBlue() - 12), fill.getAlpha());
        }
        if (!isEnabled()) {
            fill = new Color(fill.getRed(), fill.getGreen(), fill.getBlue(), 90);
        }
        int h = getHeight() - 1;
        g2.setPaint(new java.awt.GradientPaint(0, 0, lighter(fill), 0, h, fill));
        g2.fillRoundRect(0, 0, getWidth() - 1, h, h, h);
        if (kind != Kind.SECONDARY) {
            g2.setPaint(new java.awt.GradientPaint(0, 0, new Color(255, 255, 255, 85),
                    0, h / 2f, new Color(255, 255, 255, 0)));
            g2.fillRoundRect(0, 0, getWidth() - 1, h, h, h);
        }
        g2.setColor(kind == Kind.SECONDARY
                ? new Color(0x9C, 0xB4, 0xD6, 190) : new Color(0x1F, 0x5C, 0xA0, 140));
        g2.drawRoundRect(0, 0, getWidth() - 1, h, h, h);

        g2.setFont(getFont());
        FontMetrics metrics = g2.getFontMetrics();
        String text = getText() == null ? "" : getText();
        int x = (getWidth() - metrics.stringWidth(text)) / 2;
        int y = (getHeight() + metrics.getAscent() - metrics.getDescent()) / 2;
        g2.setColor(isEnabled()
                ? (kind == Kind.SECONDARY ? Theme.PRIMARY : Color.WHITE)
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

    private static Color lighter(Color color) {
        return new Color(Math.min(255, color.getRed() + 38),
                Math.min(255, color.getGreen() + 38),
                Math.min(255, color.getBlue() + 38), color.getAlpha());
    }

    private Color fill() {
        switch (kind) {
            case DANGER:
                return Theme.DANGER;
            case SECONDARY:
                return new Color(255, 255, 255, 205);
            default:
                return Theme.PRIMARY;
        }
    }
}
