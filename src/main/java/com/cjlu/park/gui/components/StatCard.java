package com.cjlu.park.gui.components;

import com.cjlu.park.gui.Theme;

import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/** One figure on the dashboard: a caption, a large value and a short hint. */
public class StatCard extends RoundedPanel {

    private final JLabel valueLabel = new GradientLabel("–", Theme.PRIMARY, Theme.ACCENT);
    private final JLabel hintLabel = Theme.muted(" ");

    public StatCard(String caption, String hint) {
        super(null);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(new EmptyBorder(16, 18, 16, 18));

        JLabel captionLabel = new JLabel(caption.toUpperCase());
        captionLabel.setFont(Theme.bold(11));
        captionLabel.setForeground(Theme.MUTED);

        valueLabel.setFont(Theme.bold(26));
        valueLabel.setForeground(Theme.TEXT);

        hintLabel.setText(hint);

        add(captionLabel);
        add(javax.swing.Box.createVerticalStrut(8));
        add(valueLabel);
        add(javax.swing.Box.createVerticalStrut(4));
        add(hintLabel);
    }

    public void setValue(String value) {
        valueLabel.setText(value);
    }

    public void setHint(String hint) {
        hintLabel.setText(hint);
    }

    public void setValueColor(java.awt.Color color) {
        valueLabel.setForeground(color);
    }
}
