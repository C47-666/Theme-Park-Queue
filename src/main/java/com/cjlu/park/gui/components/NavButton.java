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
import java.awt.RenderingHints;

/** Frosted navigation pill in the sidebar. */
public class NavButton extends JButton {

    private boolean selected;

    public NavButton(String text) {
        super(text);
        setFont(Theme.regular(14));
        setForeground(Theme.MUTED);
        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setRolloverEnabled(true);
        setHorizontalAlignment(LEFT);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(new EmptyBorder(11, 22, 11, 18));
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
        setForeground(selected ? Theme.PRIMARY : Theme.MUTED);
        setFont(selected ? Theme.bold(14) : Theme.regular(14));
        repaint();
    }

    @Override
    public boolean isSelected() {
        return selected;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (selected) {
            g2.setPaint(new java.awt.GradientPaint(0, 0, Color.WHITE,
                    getWidth(), getHeight(), new Color(0xD5E7FB)));
            g2.fillRoundRect(10, 2, getWidth() - 20, getHeight() - 4, 12, 12);
            g2.setPaint(new java.awt.GradientPaint(0, 0, new Color(0x6EA8E8),
                    0, getHeight(), Theme.PRIMARY));
            g2.fillRoundRect(10, 10, 3, getHeight() - 20, 3, 3);
        } else if (getModel().isRollover()) {
            g2.setColor(new Color(255, 255, 255, 110));
            g2.fillRoundRect(10, 2, getWidth() - 20, getHeight() - 4, 12, 12);
        }
        g2.setFont(getFont());
        g2.setColor(getForeground());
        FontMetrics metrics = g2.getFontMetrics();
        int y = (getHeight() + metrics.getAscent() - metrics.getDescent()) / 2;
        g2.drawString(getText(), getInsets().left, y);
        g2.dispose();
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics metrics = getFontMetrics(getFont());
        return new Dimension(Math.max(180, metrics.stringWidth(getText()) + 60),
                metrics.getHeight() + 22);
    }
}
