package com.cjlu.park.gui.components;

import com.cjlu.park.gui.Theme;

import javax.imageio.ImageIO;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

/**
 * Small mark at the top of the sidebar: the park queue emblem cut from the
 * supplied artwork. It brightens under the pointer like the other controls.
 */
public class BrandMark extends JPanel {

    private static final BufferedImage LOGO = loadLogo();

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

    private static BufferedImage loadLogo() {
        try (InputStream in = BrandMark.class.getResourceAsStream(
                "/com/cjlu/park/gui/brand-mark.png")) {
            return in == null ? null : ImageIO.read(in);
        } catch (IOException e) {
            return null;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        float h = hover.value();

        RoundRectangle2D tile = new RoundRectangle2D.Float(0, 0, 40, 40, 12, 12);
        for (int layer = 2; layer >= 1; layer--) {
            g2.setColor(new Color(0x4A, 0x9E, 0xFF, 10 + layer * 8 + (int) (h * 18)));
            g2.fill(new RoundRectangle2D.Float(1, layer + h, 38, 38, 12, 12));
        }

        if (LOGO != null) {
            java.awt.Shape clip = g2.getClip();
            g2.clip(tile);
            g2.drawImage(LOGO, 0, 0, 40, 40, this);
            g2.setClip(clip);
            if (h > 0f) {
                g2.setColor(new Color(0x9C, 0xD7, 0xFF, (int) (34 * h)));
                g2.fill(tile);
            }
        } else {
            g2.setColor(Theme.BACKGROUND);
            g2.fill(tile);
            g2.setColor(Theme.TEXT);
            g2.drawString("Q", 15, 27);
        }

        g2.setColor(new Color(255, 255, 255, (int) (150 + 80 * h)));
        g2.setStroke(new java.awt.BasicStroke(1f));
        g2.draw(tile);
        g2.dispose();
    }
}
