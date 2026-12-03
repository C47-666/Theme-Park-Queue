package com.cjlu.park.gui.components;

import com.cjlu.park.gui.Theme;

import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.MultipleGradientPaint;
import java.awt.Point;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.LinearGradientPaint;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * One policy's headline figures. The winning card gets a bright border, like
 * the selected card in the reference design.
 */
public class PolicyCard extends JComponent {

    private final String policy;
    private final String avgWait;
    private final String abandonRate;
    private final String seatUse;
    private final String peakHour;
    private final Color accent;
    private final boolean best;
    private final Transition hover = new Transition(this, value -> repaint());
    private Point pointer;

    public PolicyCard(String policy, String avgWait, String abandonRate,
                      String seatUse, String peakHour, Color accent, boolean best) {
        this.policy = policy;
        this.avgWait = avgWait;
        this.abandonRate = abandonRate;
        this.seatUse = seatUse;
        this.peakHour = peakHour;
        this.accent = accent;
        this.best = best;
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent event) {
                pointer = event.getPoint();
                hover.to(1f);
            }

            @Override
            public void mouseExited(MouseEvent event) {
                pointer = null;
                hover.to(0f);
            }
        });
        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent event) {
                pointer = event.getPoint();
                repaint();
            }
        });
    }

    @Override
    public java.awt.Dimension getPreferredSize() {
        return new java.awt.Dimension(260, 132);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        float h = hover.value();
        int w = getWidth();
        int ht = getHeight();

        g2.setColor(new Color(0x00, 0x00, 0x00, 34 + (int) (h * 22)));
        g2.fill(new RoundRectangle2D.Float(1, 3, w - 2, ht - 4, 14, 14));
        Shape card = new RoundRectangle2D.Float(0, 0, w - 1, ht - 3, 14, 14);
        g2.setPaint(new LinearGradientPaint(0, 0, w, ht,
                new float[]{0f, 1f},
                new Color[]{new Color(0x1B, 0x24, 0x42, 236),
                        new Color(best ? 0x14 : 0x12, best ? 0x32 : 0x1C,
                                best ? 0x4E : 0x36, 236)}));
        g2.fill(card);

        if (pointer != null && h > 0f) {
            Shape clip = g2.getClip();
            g2.clip(card);
            g2.setPaint(new RadialGradientPaint(pointer, Math.max(120f, w * 0.5f),
                    new float[]{0f, 1f},
                    new Color[]{new Color(accent.getRed(), accent.getGreen(),
                            accent.getBlue(), (int) (46 * h)),
                            new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 0)},
                    MultipleGradientPaint.CycleMethod.NO_CYCLE));
            g2.fill(card);
            g2.setClip(clip);
        }

        g2.setColor(best ? new Color(0x3D, 0xE0, 0xF0, 235) : new Color(0x3D, 0xE0, 0xF0, 92));
        g2.setStroke(new BasicStroke(best ? 1.8f : 1f));
        g2.draw(card);

        // Header with a small chevron on the right.
        g2.setFont(Theme.bold(14));
        g2.setColor(Theme.TEXT);
        g2.drawString(policy, 16, 26);
        g2.setColor(Theme.MUTED);
        g2.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int cx = w - 22;
        g2.drawLine(cx - 5, 20, cx, 24);
        g2.drawLine(cx, 24, cx + 5, 20);

        String[] captions = {"Avg wait", "Abandon rate", "Seat utilization", "Peak hour"};
        String[] values = {avgWait, abandonRate, seatUse, peakHour};
        int cols = 4;
        int colW = (w - 24) / cols;
        for (int i = 0; i < cols; i++) {
            int x = 12 + i * colW;
            g2.setFont(Theme.regular(9));
            g2.setColor(Theme.MUTED);
            g2.drawString(captions[i], x, 52);
            g2.setFont(Theme.bold(12));
            g2.setColor(i == 0 ? accent : Theme.TEXT);
            g2.drawString(values[i], x, 74);
        }

        g2.dispose();
    }
}
