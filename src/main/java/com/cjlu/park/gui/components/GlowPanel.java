package com.cjlu.park.gui.components;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.AWTEvent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.MultipleGradientPaint;
import java.awt.Point;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.AWTEventListener;
import java.awt.event.MouseEvent;
import java.awt.geom.CubicCurve2D;
import java.awt.LinearGradientPaint;

/**
 * The sky behind the cards. A bright bloom tracks the pointer across the whole
 * content area and the background gradient itself shifts with it.
 *
 * <p>A component-level mouse listener is not enough here: when the pointer sits
 * over a card or a table, that child consumes the motion event and the panel
 * underneath never sees it. A single AWT listener watches motion anywhere in
 * this window and translates the position into the panel's coordinates.</p>
 */
public class GlowPanel extends JPanel {

    private Point pointer;
    private final Transition presence = new Transition(this, value -> repaint());

    private final AWTEventListener mouseWatcher = event -> {
        if (!(event instanceof MouseEvent)) {
            return;
        }
        MouseEvent mouse = (MouseEvent) event;
        int id = mouse.getID();
        if (id != MouseEvent.MOUSE_MOVED && id != MouseEvent.MOUSE_DRAGGED
                && id != MouseEvent.MOUSE_ENTERED && id != MouseEvent.MOUSE_EXITED) {
            return;
        }
        try {
            Component source = (Component) mouse.getSource();
            Window window = SwingUtilities.windowForComponent(this);
            if (window == null || SwingUtilities.windowForComponent(source) != window) {
                return;
            }
            Point at = SwingUtilities.convertPoint(source, mouse.getPoint(), this);
            boolean inside = at.x >= 0 && at.y >= 0 && at.x < getWidth() && at.y < getHeight();
            if (inside && id != MouseEvent.MOUSE_EXITED) {
                pointer = at;
                presence.to(1f);
            } else if (!inside) {
                pointer = null;
                presence.to(0.55f);
            }
            repaint();
        } catch (RuntimeException ignored) {
            // A pointer event from a different hierarchy must never interrupt
            // AWT dispatch; the glow simply keeps its previous position.
        }
    };

    public GlowPanel(LayoutManager layout) {
        super(layout);
        setOpaque(false);
        presence.set(0.55f);
    }

    @Override
    public void removeNotify() {
        Toolkit.getDefaultToolkit().removeAWTEventListener(mouseWatcher);
        super.removeNotify();
    }

    @Override
    public void addNotify() {
        super.addNotify();
        Toolkit.getDefaultToolkit().addAWTEventListener(mouseWatcher,
                AWTEvent.MOUSE_MOTION_EVENT_MASK | AWTEvent.MOUSE_EVENT_MASK);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();

        Point at = pointer == null ? new Point((int) (w * 0.76), (int) (h * 0.28)) : pointer;
        float strength = presence.value();
        int dx = (int) ((at.x - w / 2f) * 0.10f);
        int dy = (int) ((at.y - h / 2f) * 0.10f);

        g2.setPaint(new LinearGradientPaint(dx, dy, w + dx, h + dy,
                new float[]{0f, 0.55f, 1f},
                new Color[]{new Color(0x0C, 0x11, 0x24), new Color(0x12, 0x1B, 0x38),
                        new Color(0x0A, 0x0E, 0x1C)},
                MultipleGradientPaint.CycleMethod.NO_CYCLE));
        g2.fillRect(0, 0, w, h);

        // A faint engineering grid gives the dark scene its depth.
        g2.setColor(new Color(0x3D, 0xE0, 0xF0, 12));
        for (int x = 0; x < w; x += 44) {
            g2.draw(new java.awt.geom.Line2D.Float(x, 0, x, h));
        }
        for (int y = 0; y < h; y += 44) {
            g2.draw(new java.awt.geom.Line2D.Float(0, y, w, y));
        }

        glow(g2, new Point((int) (w * 0.18), (int) (h * 0.08)), w * 0.60f,
                new Color(0x3D, 0xE0, 0xF0, 34));
        glow(g2, new Point((int) (w * 0.92), (int) (h * 0.70)), h * 0.85f,
                new Color(0xA7, 0x6B, 0xFF, 46));
        glow(g2, new Point((int) (w * 0.55), (int) (h * 0.45)), h * 0.55f,
                new Color(0x4A, 0x9E, 0xFF, 28));

        ribbon(g2, w, h, 1.22f, 54f, new Color(0x4A, 0x9E, 0xFF, 34));
        ribbon(g2, w, h, 1.30f, 10f, new Color(0x3D, 0xE0, 0xF0, 46));
        ribbon(g2, w, h, 1.40f, 30f, new Color(0xA7, 0x6B, 0xFF, 30));

        float reach = Math.max(240f, Math.min(w, h) * 0.58f);
        glow(g2, at, reach, new Color(0x4A, 0x9E, 0xFF, (int) (50 * strength)));
        glow(g2, at, reach * 0.62f, new Color(0x3D, 0xE0, 0xF0, (int) (38 * strength)));
        glow(g2, at, reach * 0.30f, new Color(0xA7, 0x6B, 0xFF, (int) (30 * strength)));

        g2.dispose();
    }

    private void ribbon(Graphics2D g2, int w, int h, double offset, float width, Color color) {
        CubicCurve2D curve = new CubicCurve2D.Float(
                -w * 0.08f, (float) (h * offset),
                w * 0.22f, (float) (h * (offset - 0.18)),
                w * 0.45f, (float) (h * (offset - 0.30)),
                w * 0.82f, (float) (h * (offset - 0.36)));
        g2.setStroke(new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(color);
        g2.draw(curve);
    }

    private void glow(Graphics2D g2, Point center, float radius, Color color) {
        if (radius <= 0 || color.getAlpha() == 0) {
            return;
        }
        RadialGradientPaint paint = new RadialGradientPaint(center, radius,
                new float[]{0f, 1f},
                new Color[]{color, new Color(color.getRed(), color.getGreen(),
                        color.getBlue(), 0)},
                MultipleGradientPaint.CycleMethod.NO_CYCLE);
        g2.setPaint(paint);
        g2.fillRect(0, 0, getWidth(), getHeight());
    }
}
