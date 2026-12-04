package com.cjlu.park.gui;

import com.cjlu.park.gui.components.FlatButton;
import com.cjlu.park.gui.components.LineChart;
import com.cjlu.park.gui.components.MetricBars;
import com.cjlu.park.gui.components.PolicyCard;
import com.cjlu.park.gui.components.RoundedPanel;
import com.cjlu.park.model.RunSummary;
import com.cjlu.park.model.TimeBucket;
import com.cjlu.park.persist.RunRecord;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

/**
 * Side-by-side comparison of saved runs: one card per policy, an hourly line
 * chart, a metric bar chart, a figures table and a plain-language recommendation.
 */
public class ComparePanel extends JPanel implements Refreshable {

    private static final Color[] PALETTE = {
            Theme.CYAN, Theme.VIOLET, new Color(0x4A9EFF),
            Theme.SUCCESS, new Color(0xFF6B8A)};

    private final MainFrame frame;
    private final RunTableModel availableModel = new RunTableModel(
            RunTableModel.Column.RUN_ID,
            RunTableModel.Column.FINISHED,
            RunTableModel.Column.POLICY,
            RunTableModel.Column.ARRIVAL,
            RunTableModel.Column.AVERAGE_WAIT);
    private final JTable availableTable = new JTable(availableModel);

    private final RunTableModel detailModel = new RunTableModel(
            RunTableModel.Column.POLICY,
            RunTableModel.Column.RUN_ID,
            RunTableModel.Column.AVERAGE_WAIT,
            RunTableModel.Column.MAX_WAIT,
            RunTableModel.Column.ARRIVALS,
            RunTableModel.Column.LEFT_WITHOUT);
    private final JTable detailTable = new JTable(detailModel);

    private final JPanel policyRow = new JPanel(new java.awt.GridLayout(1, 3, 14, 0));
    private final LineChart lines = new LineChart();
    private final MetricBars metrics = new MetricBars();
    private final JLabel recommendation = new JLabel(" ");
    private final JLabel selectionHint = Theme.muted("Select at least two runs");

    public ComparePanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout(0, 12));
        setOpaque(false);
        setBorder(new EmptyBorder(20, 24, 16, 24));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel title = Theme.heading("Compare Runs");
        title.setAlignmentX(LEFT_ALIGNMENT);
        JLabel subtitle = Theme.muted(
                "Evaluate queue policies by average wait, abandonment, seat utilization and peak load.");
        subtitle.setAlignmentX(LEFT_ALIGNMENT);

        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitle);
        return header;
    }

    private JPanel buildBody() {
        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);

        policyRow.setOpaque(false);
        policyRow.setPreferredSize(new Dimension(0, 124));
        body.add(policyRow, BorderLayout.NORTH);

        JPanel charts = new JPanel(new BorderLayout(14, 0));
        charts.setOpaque(false);
        charts.setPreferredSize(new Dimension(0, 244));
        RoundedPanel lineCard = chartCard("Hourly average wait", lines);
        RoundedPanel metricCard = chartCard("Key metrics comparison", metrics);
        metricCard.setPreferredSize(new Dimension(320, 0));
        charts.add(lineCard, BorderLayout.CENTER);
        charts.add(metricCard, BorderLayout.EAST);
        body.add(charts, BorderLayout.CENTER);

        JPanel lower = new JPanel(new BorderLayout(14, 0));
        lower.setOpaque(false);
        lower.setPreferredSize(new Dimension(0, 214));
        lower.add(buildDetailCard(), BorderLayout.CENTER);

        RoundedPanel tip = new RoundedPanel(new BorderLayout(0, 10));
        tip.setBorder(new EmptyBorder(16, 18, 16, 18));
        tip.setPreferredSize(new Dimension(320, 0));
        tip.add(Theme.subheading("Recommendation"), BorderLayout.NORTH);
        recommendation.setFont(Theme.regular(12));
        recommendation.setForeground(Theme.TEXT);
        recommendation.setVerticalAlignment(JLabel.TOP);
        tip.add(recommendation, BorderLayout.CENTER);
        lower.add(tip, BorderLayout.EAST);
        body.add(lower, BorderLayout.SOUTH);
        return body;
    }

    private RoundedPanel chartCard(String title, java.awt.Component chart) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 8));
        card.setBorder(new EmptyBorder(12, 16, 12, 16));
        card.add(Theme.subheading(title), BorderLayout.NORTH);
        card.add(chart, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildDetailCard() {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 8));
        card.setBorder(new EmptyBorder(12, 16, 12, 16));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(Theme.subheading("Run comparison"), BorderLayout.WEST);
        selectionHint.setBorder(new EmptyBorder(2, 10, 0, 0));
        top.add(selectionHint, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        FlatButton clear = new FlatButton("Clear", FlatButton.Kind.SECONDARY);
        clear.addActionListener(event -> availableTable.clearSelection());
        FlatButton compare = new FlatButton("Compare selected", FlatButton.Kind.PRIMARY);
        compare.addActionListener(event -> compareSelected());
        buttons.add(clear);
        buttons.add(compare);
        top.add(buttons, BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);

        Theme.styleTable(availableTable);
        Theme.setColumnWidths(availableTable, 210, 150, 150, 110, 90);
        card.add(Theme.scroll(availableTable), BorderLayout.CENTER);

        // The detail table is populated after comparison; it sits below the
        // selector in a split pane so both tables stay reachable.
        JPanel holder = new JPanel(new BorderLayout(0, 8));
        holder.setOpaque(false);
        holder.add(card, BorderLayout.CENTER);
        Theme.styleTable(detailTable);
        Theme.setColumnWidths(detailTable, 150, 190, 100, 95, 105, 110);
        detailTable.setPreferredScrollableViewportSize(new Dimension(0, 96));
        holder.add(Theme.scroll(detailTable), BorderLayout.SOUTH);
        return holder;
    }

    private void compareSelected() {
        List<RunSummary> selected = new ArrayList<>();
        for (int row : availableTable.getSelectedRows()) {
            selected.add(availableModel.getRun(availableTable.convertRowIndexToModel(row)));
        }
        if (selected.size() < 2) {
            Dialogs.info(this, "Compare runs",
                    "Select at least two runs (hold Command or Shift to select several).");
            return;
        }
        render(selected);
    }

    /** Rebuilds every visual from the selected runs, one best run per policy. */
    private void render(List<RunSummary> chosen) {
        java.util.Map<String, RunSummary> byPolicy = new java.util.LinkedHashMap<>();
        for (RunSummary run : chosen) {
            RunSummary current = byPolicy.get(run.getPolicyName());
            if (current == null) {
                byPolicy.put(run.getPolicyName(), run);
                continue;
            }
            // Runs saved before hourly metrics existed have no curve. Prefer a
            // run that can actually be plotted, then the shorter average wait.
            boolean fresh = hasHourly(run.getRunId());
            boolean currentFresh = hasHourly(current.getRunId());
            if ((fresh && !currentFresh)
                    || (fresh == currentFresh && run.getAverageWait() < current.getAverageWait())) {
                byPolicy.put(run.getPolicyName(), run);
            }
        }
        List<RunSummary> selected = new ArrayList<>(byPolicy.values());
        RunSummary best = selected.get(0);
        RunSummary worst = selected.get(0);
        for (RunSummary run : selected) {
            if (run.getAverageWait() < best.getAverageWait()) {
                best = run;
            }
            if (run.getAverageWait() > worst.getAverageWait()) {
                worst = run;
            }
        }

        policyRow.removeAll();
        for (int i = 0; i < selected.size() && i < PALETTE.length; i++) {
            RunSummary run = selected.get(i);
            policyRow.add(new PolicyCard(shorten(run.getPolicyName()),
                    String.format("%.1f min", run.getAverageWait()),
                    String.format("%.1f%%", abandonRate(run)),
                    String.format("%.0f%%", seatUse(run)),
                    peakHour(run.getRunId()), PALETTE[i], run == best));
        }
        policyRow.revalidate();
        policyRow.repaint();

        List<LineChart.Series> series = new ArrayList<>();
        List<MetricBars.Item> bars = new ArrayList<>();
        for (int i = 0; i < selected.size() && i < PALETTE.length; i++) {
            RunSummary run = selected.get(i);
            series.add(new LineChart.Series(shorten(run.getPolicyName()), PALETTE[i],
                    hourly(run.getRunId())));
            bars.add(new MetricBars.Item(shorten(run.getPolicyName()), PALETTE[i],
                    run.getAverageWait(), abandonRate(run), seatUse(run)));
        }
        lines.setSeries(series);
        metrics.setItems(bars);

        detailModel.setRuns(selected);
        selectionHint.setText("   " + selected.size() + " runs compared");
        recommendation.setText(String.format(
                "<html><body style='color:#EAF0FF'>%s has the lowest average wait (%.1f min) "
                        + "and %.0f%% seat use, %.1f min better than %s. "
                        + "Choose it when guests care most about short queues.</body></html>",
                shorten(best.getPolicyName()), best.getAverageWait(), seatUse(best),
                worst.getAverageWait() - best.getAverageWait(),
                shorten(worst.getPolicyName())));
    }

    private boolean hasHourly(String runId) {
        RunRecord record = frame.getService().findRun(runId).orElse(null);
        return record != null && !record.getIntervals().isEmpty();
    }

    private List<Double> hourly(String runId) {
        List<Double> values = new ArrayList<>();
        RunRecord record = frame.getService().findRun(runId).orElse(null);
        if (record != null) {
            for (TimeBucket bucket : record.getIntervals()) {
                values.add(bucket.getAverageWait());
            }
        }
        return values;
    }

    private double abandonRate(RunSummary run) {
        if (run.getArrivals() == 0) {
            return 0;
        }
        return run.getLeftWithoutRiding() * 100.0 / run.getArrivals();
    }

    private double seatUse(RunSummary run) {
        RunRecord record = frame.getService().findRun(run.getRunId()).orElse(null);
        if (record == null || record.getRideStats().isEmpty()) {
            return 0;
        }
        double total = 0;
        for (com.cjlu.park.model.RideStats stats : record.getRideStats().values()) {
            total += stats.getUtilisation();
        }
        return total / record.getRideStats().size() * 100;
    }

    private String peakHour(String runId) {
        RunRecord record = frame.getService().findRun(runId).orElse(null);
        if (record == null) {
            return "-";
        }
        TimeBucket peak = null;
        for (TimeBucket bucket : record.getIntervals()) {
            if (bucket.getWaitSamples() > 0
                    && (peak == null || bucket.getAverageWait() > peak.getAverageWait())) {
                peak = bucket;
            }
        }
        return peak == null ? "-" : String.format("%02d:00-%02d:00",
                9 + peak.getIndex(), 10 + peak.getIndex());
    }

    private static String shorten(String policy) {
        return policy.replace("First come, first served", "FIFO")
                .replace("FastPass ratio", "Fast Pass")
                .replace("VIP first", "VIP first");
    }

    /** Selects the given runs and compares them; used when arriving from another screen. */
    public void preselect(List<String> runIds) {
        availableTable.clearSelection();
        List<RunSummary> chosen = new ArrayList<>();
        for (int row = 0; row < availableModel.getRowCount(); row++) {
            RunSummary run = availableModel.getRun(row);
            if (runIds.contains(run.getRunId())) {
                availableTable.addRowSelectionInterval(row, row);
                chosen.add(run);
            }
        }
        if (chosen.size() >= 2) {
            render(chosen);
        } else {
            selectionHint.setText("   Select one more run to compare");
        }
    }

    @Override
    public void onShow() {
        List<RunSummary> runs = frame.getService().history();
        availableModel.setRuns(runs);
        if (runs.size() < 2) {
            detailModel.setRuns(List.of());
            policyRow.removeAll();
            policyRow.revalidate();
            lines.setSeries(List.of());
            metrics.setItems(List.of());
            selectionHint.setText("Record at least two runs to compare policies");
            recommendation.setText("Start a simulation, or run all three policies at once, to see a comparison here.");
            return;
        }

        // Opening the screen should show a comparison straight away. Preselect
        // the newest runs so the charts are populated without an extra click;
        // the planner can still change the selection and press Compare selected.
        availableTable.clearSelection();
        List<RunSummary> initial = new ArrayList<>();
        for (int i = 0; i < runs.size() && initial.size() < 3; i++) {
            RunSummary run = runs.get(i);
            boolean already = initial.stream().anyMatch(
                    r -> r.getPolicyName().equals(run.getPolicyName()));
            if (!already) {
                initial.add(run);
                int row = i;
                availableTable.addRowSelectionInterval(row, row);
            }
        }
        if (initial.size() < 2) {
            initial = runs.subList(0, 2);
            availableTable.clearSelection();
            availableTable.addRowSelectionInterval(0, 0);
            availableTable.addRowSelectionInterval(1, 1);
        }
        render(initial);
    }
}
