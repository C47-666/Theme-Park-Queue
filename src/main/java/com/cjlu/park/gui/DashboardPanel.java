package com.cjlu.park.gui;

import com.cjlu.park.engine.RunConfig;
import com.cjlu.park.gui.components.DonutGauge;
import com.cjlu.park.gui.components.MiniBars;
import com.cjlu.park.gui.components.NumberedCard;
import com.cjlu.park.gui.components.ParkMap;
import com.cjlu.park.gui.components.RouteIcon;
import com.cjlu.park.gui.components.RoundedPanel;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.GridLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

/**
 * Home screen laid out like an operations console: a live park map on the
 * left, numbered shortcuts on the right, a row of secondary destinations and
 * a strip of headline figures along the bottom.
 */
public class DashboardPanel extends JPanel implements Refreshable {

    private final MainFrame frame;
    private final ParkMap map = new ParkMap();
    private final DonutGauge gauge = new DonutGauge();
    private final KpiStrip kpis = new KpiStrip();

    public DashboardPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout(0, 12));
        setOpaque(false);
        setBorder(new EmptyBorder(22, 26, 18, 26));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildMain(), BorderLayout.CENTER);
        add(buildBottom(), BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new javax.swing.BoxLayout(header, javax.swing.BoxLayout.Y_AXIS));

        JLabel title = Theme.heading("Operations Hub");
        title.setAlignmentX(LEFT_ALIGNMENT);
        JLabel subtitle = Theme.muted("Theme Park Queue Decision Support System");
        subtitle.setAlignmentX(LEFT_ALIGNMENT);

        header.add(title);
        header.add(javax.swing.Box.createVerticalStrut(3));
        header.add(subtitle);
        return header;
    }

    private JPanel buildMain() {
        JPanel main = new JPanel(new BorderLayout(14, 0));
        main.setOpaque(false);

        RoundedPanel mapCard = new RoundedPanel(new BorderLayout(0, 8));
        mapCard.setBorder(new EmptyBorder(14, 16, 14, 16));
        JLabel caption = Theme.subheading("Park layout");
        caption.setBorder(new EmptyBorder(0, 2, 0, 0));
        mapCard.add(caption, BorderLayout.NORTH);
        mapCard.add(map, BorderLayout.CENTER);
        main.add(mapCard, BorderLayout.CENTER);

        JPanel side = new JPanel(new GridLayout(3, 1, 0, 12));
        side.setOpaque(false);
        side.setPreferredSize(new Dimension(300, 0));
        side.add(numbered("New Simulation", "Day length, arrivals, seed and queue policy.",
                "1", RouteIcon.Glyph.SIMULATION, MiniBars.Style.BARS, 3,
                () -> frame.show(MainFrame.SETUP)));
        side.add(numbered("Live Monitor", "Watch queues, waits and ride status per minute.",
                "2", RouteIcon.Glyph.LIVE, MiniBars.Style.BARS, 7,
                () -> frame.show(MainFrame.LIVE)));
        side.add(numbered("Results", "Per-ride figures, peak hour and CSV export.",
                "3", RouteIcon.Glyph.RESULTS, MiniBars.Style.BARS, 11,
                this::openLatestResults));
        main.add(side, BorderLayout.EAST);
        return main;
    }

    private JPanel buildBottom() {
        JPanel bottom = new JPanel(new BorderLayout(0, 12));
        bottom.setOpaque(false);

        JPanel row = new JPanel(new GridLayout(1, 4, 12, 0));
        row.setOpaque(false);
        row.setPreferredSize(new Dimension(0, 92));
        row.add(numbered("Manage Rides", "Capacity, hours and restrictions.",
                "1", RouteIcon.Glyph.RIDES, MiniBars.Style.BARS, 13,
                () -> frame.show(MainFrame.RIDES)));
        row.add(numbered("Live Metrics", "Hourly waiting time through the day.",
                "2", RouteIcon.Glyph.LIVE, MiniBars.Style.WAVE, 17,
                () -> frame.show(MainFrame.LIVE)));
        row.add(numbered("Run History", "Every saved day, newest first.",
                "5", RouteIcon.Glyph.HISTORY, MiniBars.Style.WAVE, 23,
                () -> frame.show(MainFrame.HISTORY)));
        row.add(numbered("Compare Runs", "FIFO, VIP and FastPass, side by side.",
                "6", RouteIcon.Glyph.COMPARE, MiniBars.Style.BARS, 29,
                () -> frame.show(MainFrame.COMPARE)));
        bottom.add(row, BorderLayout.CENTER);

        JPanel lower = new JPanel(new BorderLayout(12, 0));
        lower.setOpaque(false);
        RoundedPanel kpiCard = new RoundedPanel(new BorderLayout());
        kpiCard.setBorder(new EmptyBorder(12, 18, 12, 18));
        kpiCard.add(kpis, BorderLayout.CENTER);
        lower.add(kpiCard, BorderLayout.CENTER);

        RoundedPanel gaugeCard = new RoundedPanel(new BorderLayout());
        gaugeCard.setBorder(new EmptyBorder(8, 10, 6, 10));
        gaugeCard.setPreferredSize(new Dimension(230, 142));
        gaugeCard.add(gauge, BorderLayout.CENTER);
        lower.add(gaugeCard, BorderLayout.EAST);
        bottom.add(lower, BorderLayout.SOUTH);
        return bottom;
    }

    private NumberedCard numbered(String title, String description, String number,
                                  RouteIcon.Glyph glyph, MiniBars.Style style,
                                  int seed, Runnable action) {
        return new NumberedCard(title, description, number, glyph, style, seed, action);
    }

    private void openLatestResults() {
        List<com.cjlu.park.model.RunSummary> runs = frame.getService().history();
        if (runs.isEmpty()) {
            frame.show(MainFrame.RESULTS);
            return;
        }
        frame.getService().findRun(runs.get(0).getRunId())
                .ifPresent(record -> frame.showResults(record));
    }

    @Override
    public void onShow() {
        com.cjlu.park.service.SimulationService service = frame.getService();
        int rideCount = service.getParkService().rideCount();
        int runCount = service.runCount();
        List<com.cjlu.park.model.RideDefinition> definitions = service.getParkService().listRides();
        Color[] palette = {Theme.CYAN, Theme.VIOLET, Theme.PRIMARY, Theme.SUCCESS};
        java.util.List<ParkMap.Node> nodes = new java.util.ArrayList<>();
        float[][] spots = {{0.24f, 0.36f}, {0.70f, 0.30f}, {0.42f, 0.20f},
                {0.62f, 0.68f}, {0.18f, 0.62f}, {0.82f, 0.60f}};
        for (int i = 0; i < definitions.size() && i < spots.length; i++) {
            nodes.add(new ParkMap.Node(definitions.get(i).getName(),
                    spots[i][0], spots[i][1], palette[i % palette.length]));
        }
        map.setNodes(nodes);

        java.util.Map<String, Double> averages = service.averageWaitByPolicy();
        String bestPolicy = "-";
        double bestWait = 0;
        if (!averages.isEmpty()) {
            java.util.Map.Entry<String, Double> best = averages.entrySet().iterator().next();
            bestPolicy = best.getKey()
                    .replace("First come, first served", "FIFO")
                    .replace("FastPass ratio", "FastPass")
                    .replace("VIP first", "VIP first");
            bestWait = best.getValue();
        }

        double totalWait = 0;
        int abandoned = 0;
        int arrivals = 0;
        double utilisation = 0;
        int utilCount = 0;
        for (com.cjlu.park.model.RunSummary run : service.history()) {
            // Weight each run by its crowd, otherwise a ten-guest run counts as
            // much as a full day.
            totalWait += run.getAverageWait() * run.getArrivals();
            abandoned += run.getLeftWithoutRiding();
            arrivals += run.getArrivals();
        }
        for (com.cjlu.park.persist.RunRecord record : service.allRecords()) {
            for (com.cjlu.park.model.RideStats stats : record.getRideStats().values()) {
                utilisation += stats.getUtilisation();
                utilCount++;
            }
        }

        kpis.setValues(arrivals == 0 ? 0 : totalWait / arrivals, bestWait,
                utilCount == 0 ? 0 : utilisation / utilCount,
                arrivals == 0 ? 0 : abandoned * 100.0 / arrivals);
        gauge.setText("Lowest", "Average Wait", bestPolicy);
        gauge.setFraction(averages.isEmpty() ? 0.3 : Math.min(0.95, 0.45 + bestWait / 30.0));
        frame.refreshStatus();
    }

    /** Four headline figures in one row. */
    private static class KpiStrip extends JPanel {
        private final JLabel[] values = new JLabel[4];
        private final String[] captions = {"Avg Wait", "Best Avg", "Seat Utilization", "Abandon Rate"};
        private final String[] suffixes = {" min", " min", "%", "%"};

        KpiStrip() {
            setOpaque(false);
            setLayout(new GridLayout(1, 4, 8, 0));
            Color[] colors = {Theme.CYAN, Theme.VIOLET, Theme.PRIMARY, Theme.SUCCESS};
            for (int i = 0; i < 4; i++) {
                JPanel cell = new JPanel() {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(new Color(0x25, 0x33, 0x56, 120));
                        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1,
                                getHeight() - 1, 12, 12));
                        g2.dispose();
                    }
                };
                cell.setOpaque(false);
                cell.setLayout(new java.awt.GridBagLayout());
                cell.setBorder(new EmptyBorder(6, 14, 6, 14));

                JLabel caption = new JLabel(captions[i]);
                caption.setFont(Theme.regular(10));
                caption.setForeground(Theme.MUTED);
                caption.setAlignmentX(LEFT_ALIGNMENT);

                values[i] = new JLabel("-");
                values[i].setFont(Theme.bold(18));
                values[i].setForeground(colors[i]);
                values[i].setAlignmentX(LEFT_ALIGNMENT);

                java.awt.GridBagConstraints gc = new java.awt.GridBagConstraints();
                gc.gridx = 0;
                gc.gridy = 0;
                gc.anchor = java.awt.GridBagConstraints.WEST;
                cell.add(caption, gc);
                gc.gridy = 1;
                gc.insets = new java.awt.Insets(4, 0, 0, 0);
                cell.add(values[i], gc);
                add(cell);
            }
        }

        void setValues(double avg, double best, double utilisation, double abandon) {
            values[0].setText(String.format("%.1f%s", avg, suffixes[0]));
            values[1].setText(String.format("%.1f%s", best, suffixes[1]));
            values[2].setText(String.format("%.0f%s", utilisation * 100, suffixes[2]));
            values[3].setText(String.format("%.1f%s", abandon, suffixes[3]));
        }
    }
}
