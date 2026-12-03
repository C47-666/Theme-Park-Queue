package com.cjlu.park.gui.components;

import com.cjlu.park.gui.Theme;

import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.MultipleGradientPaint;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.LinearGradientPaint;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Arrays;
import java.util.List;

/**
 * A three-step ribbon that explains the normal way through the console:
 * configure a day, watch it run, then read the results. The active step is
 * filled; clicking a step navigates to its screen.
 */
public class FlowStrip extends JComponent {

    public static class Step {
        final String number;
        final String label;
        final Runnable action;

        public Step(String number, String label, Runnable action) {
            this.number = number;
            this.label = label;
            this.action = action;
        }
    }

    private final List<Step> steps;
    private int activeIndex;
    private int hovered = -1;

    public FlowStrip(Step... source) {
        this.steps = Arrays.asList(source);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                int index = stepAt(event.getX());
                if (index >= 0) {
                    steps.get(index).action.run();
                }
            }

            @Override
            public void mouseMoved(MouseEvent event) {
                int index = stepAt(event.getX());
                if (index != hovered) {
                    hovered = index;
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent event) {
                hovered = -1;
                repaint();
            }
        });
        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent event) {
                int index = stepAt(event.getX());
                if (index != hovered) {
                    hovered = index;
                    repaint();
                }
            }
        });
    }

    @Override
    public java.awt.Dimension getPreferredSize() {
        return new java.awt.Dimension(720, 56);
    }

    /** Marks which step the planner is on. */
    public void setActiveIndex(int index) {
        this.activeIndex = index;
        repaint();
    }

    private int stepAt(int x) {
        int gap = 34;
        int width = (getWidth() - gap * (steps.size() - 1)) / steps.size();
        for (int i = 0; i < steps.size(); i++) {
            int left = i * (width + gap);
            if (x >= left && x <= left + width) {
                return i;
            }
        }
        return -1;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int height = getHeight();
        int count = steps.size();
        int gap = 34;
        int width = (getWidth() - gap * (count - 1)) / count;
        int boxHeight = Math.min(52, height - 6);
        int y = (height - boxHeight) / 2;

        for (int i = 0; i < count; i++) {
            Step step = steps.get(i);
            int x = i * (width + gap);
            boolean active = i == activeIndex;
            boolean warm = i == hovered;

            Shape box = new RoundRectangle2D.Float(x, y, width, boxHeight, 14, 14);
            if (active) {
                g2.setPaint(new LinearGradientPaint(x, y, x + width, y + boxHeight,
                        new float[]{0f, 1f},
                        new Color[]{new Color(0x2B, 0x6E, 0xBD), new Color(0x4A, 0x8F, 0xDA)},
                        MultipleGradientPaint.CycleMethod.NO_CYCLE));
                g2.fill(box);
                g2.setColor(Color.WHITE);
            } else {
                g2.setColor(new Color(255, 255, 255, warm ? 225 : 155));
                g2.fill(box);
                g2.setColor(new Color(0x6E, 0xA8, 0xE8, warm ? 220 : 140));
                g2.setStroke(new BasicStroke(warm ? 1.6f : 1f));
                g2.draw(box);
                g2.setColor(Theme.PRIMARY);
            }

            int badge = 22;
            int badgeX = x + 12;
            int badgeY = y + (boxHeight - badge) / 2;
            g2.setColor(active ? new Color(255, 255, 255, 60) : new Color(0xD9, 0xE8, 0xFA));
            g2.fill(new Ellipse2D.Float(badgeX, badgeY, badge, badge));
            g2.setColor(active ? Color.WHITE : Theme.PRIMARY);
            g2.setFont(Theme.bold(11));
            g2.drawString(step.number, badgeX + 7, badgeY + 15);

            g2.setFont(Theme.bold(12));
            g2.drawString(step.label, badgeX + badge + 10, y + boxHeight / 2 + 5);

            if (i < count - 1) {
                int ax = x + width + 6;
                int ay = y + boxHeight / 2;
                g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(new Color(0x2B, 0x6E, 0xBD, 120));
                g2.draw(new Line2D.Float(ax, ay, ax + gap - 12, ay));
                g2.draw(new Line2D.Float(ax + gap - 18, ay - 4, ax + gap - 12, ay));
                g2.draw(new Line2D.Float(ax + gap - 18, ay + 4, ax + gap - 12, ay));
            }
        }
        g2.dispose();
    }
}
