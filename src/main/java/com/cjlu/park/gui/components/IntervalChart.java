package com.cjlu.park.gui.components;

import com.cjlu.park.gui.Theme;
import com.cjlu.park.model.TimeBucket;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

/**
 * Vertical bars of the average waiting time per hour of the simulated day. The
 * daily average alone hides the shape of the day; this chart is what shows that
 * the park fell apart between two and four o'clock.
 */
public class IntervalChart extends JPanel {

    private List<TimeBucket> buckets = new ArrayList<>();
    private String emptyMessage = "No hourly data yet.";

    public IntervalChart() {
        setOpaque(false);
        setPreferredSize(new Dimension(340, 180));
    }

    public void setBuckets(List<TimeBucket> buckets) {
        this.buckets = buckets == null ? new ArrayList<>() : new ArrayList<>(buckets);
        repaint();
    }

    public void setEmptyMessage(String message) {
        this.emptyMessage = message;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int left = 34;
        int right = 8;
        int top = 14;
        int bottom = 20;
        int plotWidth = Math.max(10, getWidth() - left - right);
        int plotHeight = Math.max(10, getHeight() - top - bottom);

        double peak = 0;
        for (TimeBucket bucket : buckets) {
            peak = Math.max(peak, bucket.getAverageWait());
        }

        if (buckets.isEmpty() || peak <= 0) {
            g2.setFont(Theme.regular(12));
            g2.setColor(Theme.MUTED);
            g2.drawString(emptyMessage, left, top + plotHeight / 2);
            g2.dispose();
            return;
        }

        double axisMax = niceMaximum(peak);
        g2.setFont(Theme.regular(10));
        FontMetrics metrics = g2.getFontMetrics();

        // Horizontal grid with value labels.
        for (int step = 0; step <= 2; step++) {
            int y = top + plotHeight - (plotHeight * step / 2);
            g2.setColor(Theme.GRID);
            g2.drawLine(left, y, left + plotWidth, y);
            g2.setColor(Theme.MUTED);
            String label = String.format("%.0f", axisMax * step / 2);
            g2.drawString(label, left - 6 - metrics.stringWidth(label), y + 3);
        }

        double slot = plotWidth / (double) buckets.size();
        int barWidth = (int) Math.max(4, Math.min(26, slot * 0.62));
        int peakIndex = -1;
        for (int i = 0; i < buckets.size(); i++) {
            if (buckets.get(i).getAverageWait() == peak) {
                peakIndex = i;
            }
        }

        for (int i = 0; i < buckets.size(); i++) {
            TimeBucket bucket = buckets.get(i);
            if (bucket.getWaitSamples() == 0) {
                continue;
            }
            int barHeight = (int) Math.round(
                    bucket.getAverageWait() / axisMax * plotHeight);
            int x = (int) Math.round(left + i * slot + (slot - barWidth) / 2);
            int y = top + plotHeight - barHeight;
            Color bar = i == peakIndex ? Theme.PRIMARY : Theme.ACCENT;
            g2.setPaint(new java.awt.GradientPaint(0, y,
                    new Color(Math.min(255, bar.getRed() + 45),
                            Math.min(255, bar.getGreen() + 45),
                            Math.min(255, bar.getBlue() + 45)),
                    0, y + Math.max(2, barHeight), bar));
            g2.fillRoundRect(x, y, barWidth, Math.max(2, barHeight), 5, 5);
        }

        // Hour labels under the bars.
        g2.setColor(Theme.MUTED);
        int labelEvery = buckets.size() > 12 ? 2 : 1;
        for (int i = 0; i < buckets.size(); i += labelEvery) {
            String label = buckets.get(i).getHourLabel();
            int x = (int) Math.round(left + i * slot + (slot - metrics.stringWidth(label)) / 2);
            g2.drawString(label, x, top + plotHeight + 14);
        }

        g2.setColor(Theme.BORDER);
        g2.drawLine(left, top + plotHeight, left + plotWidth, top + plotHeight);
        g2.dispose();
    }

    /** Rounds the axis up so the bars never touch the top edge. */
    private double niceMaximum(double value) {
        double step = value <= 10 ? 2 : value <= 30 ? 5 : 10;
        return Math.ceil(value / step) * step;
    }
}
