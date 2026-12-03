package com.cjlu.park.gui.components;

import com.cjlu.park.gui.Theme;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.MultipleGradientPaint;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.LinearGradientPaint;
import java.awt.geom.RoundRectangle2D;

/**
 * Small mark at the top of the sidebar: three lanes of guests queuing under a
 * blue glass tile. It brightens under the pointer like the other controls.
 */
public class BrandMark extends JPanel {

    private final Transition hover = new Transition(this, value -> repaint());

    public BrandMark() {
        setOpaque(false);
        setPreferredSize(new Dimension(40, 40));
        setMaximumSize(new Dimension(40, 40));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent event) {
                hover.to(1f);
            }

            @Override
            public void mouseExited(MouseEvent event) {
                hover.to(0f);
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        float h = hover.value();

        for (int layer = 2; layer >= 1; layer--) {
            g2.setColor(new Color(0x1F, 0x52, 0x8F, 12 + layer * 6 + (int) (h * 12)));
            g2.fill(new RoundRectangle2D.Float(1, layer + h, 36, 36, 12, 12));
        }
        RoundRectangle2D tile = new RoundRectangle2D.Float(0, 0, 36, 36, 12, 12);
        g2.setPaint(new LinearGradientPaint(0, 0, 36, 36,
                new float[]{0f, 1f},
                new Color[]{brighten(Theme.ACCENT, h), brighten(Theme.PRIMARY, h)},
                MultipleGradientPaint.CycleMethod.NO_CYCLE));
        g2.fill(tile);
        g2.setColor(new Color(255, 255, 255, 170));
        g2.draw(tile);

        g2.setColor(new Color(255, 255, 255, (int) (205 + 50 * h)));
        g2.fillRoundRect(8, 10, 20, 4, 2, 2);
        g2.fillRoundRect(8, 17, 16, 4, 2, 2);
        g2.fillRoundRect(8, 24, 12, 4, 2, 2);
        g2.dispose();
    }

    private static Color brighten(Color color, float amount) {
        return new Color(Math.min(255, color.getRed() + (int) (32 * amount)),
                Math.min(255, color.getGreen() + (int) (32 * amount)),
                Math.min(255, color.getBlue() + (int) (32 * amount)));
    }
}
