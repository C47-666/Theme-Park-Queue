package com.cjlu.park.gui;

import com.cjlu.park.gui.components.FlatButton;
import com.cjlu.park.gui.components.RoundedPanel;
import com.cjlu.park.model.RunSummary;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import java.awt.BasicStroke;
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
 * Puts several saved runs side by side. The bar chart answers "which policy
 * keeps guests waiting least" at a glance, and the table below gives the exact
 * figures the decision is based on.
 */
public class ComparePanel extends JPanel implements Refreshable {

    private final MainFrame frame;

    private final RunTableModel availableModel = new RunTableModel(
            RunTableModel.Column.RUN_ID,
            RunTableModel.Column.FINISHED,
            RunTableModel.Column.POLICY,
            RunTableModel.Column.ARRIVAL,
            RunTableModel.Column.ARRIVALS,
            RunTableModel.Column.AVERAGE_WAIT,
            RunTableModel.Column.MAX_WAIT);
    private final JTable availableTable = new JTable(availableModel);

    private final RunTableModel comparisonModel = new RunTableModel(
            RunTableModel.Column.RUN_ID,
            RunTableModel.Column.POLICY,
            RunTableModel.Column.ARRIVALS,
            RunTableModel.Column.AVERAGE_WAIT,
            RunTableModel.Column.MAX_WAIT,
            RunTableModel.Column.RIDES,
            RunTableModel.Column.RIDES_PER_GUEST,
            RunTableModel.Column.LEFT_WITHOUT);
    private final JTable comparisonTable = new JTable(comparisonModel);

    private final JLabel summaryLabel = new JLabel(" ");
    private final BarChart bars = new BarChart();
    private String bestRunId;

    public ComparePanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout(0, 16));
        setOpaque(false);
        setBorder(new EmptyBorder(28, 30, 24, 30));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildSelectionCard(), BorderLayout.CENTER);
        add(buildResultCard(), BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel title = Theme.heading("Compare runs");
        title.setAlignmentX(LEFT_ALIGNMENT);
        JLabel subtitle = Theme.muted(
                "Select two or more recorded runs to see which queue policy served guests best.");
        subtitle.setAlignmentX(LEFT_ALIGNMENT);

        header.add(title);
        header.add(Box.createVerticalStrut(6));
        header.add(subtitle);
        header.add(Box.createVerticalStrut(14));
        return header;
    }

    private JPanel buildSelectionCard() {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));
        card.setPreferredSize(new Dimension(10, 236));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(Theme.subheading("Recorded runs"), BorderLayout.WEST);

        FlatButton compare = new FlatButton("Compare selected", FlatButton.Kind.PRIMARY);
        compare.addActionListener(event -> compareSelected());
        FlatButton clear = new FlatButton("Clear", FlatButton.Kind.SECONDARY);
        clear.addActionListener(event -> availableTable.clearSelection());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(clear);
        buttons.add(compare);
        top.add(buttons, BorderLayout.EAST);

        Theme.styleTable(availableTable);
        Theme.setColumnWidths(availableTable, 180, 150, 180, 100, 80, 90, 90);
        card.add(top, BorderLayout.NORTH);
        card.add(Theme.scroll(availableTable), BorderLayout.CENTER);
        return card;
    }

    private JPanel buildResultCard() {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));
        card.setPreferredSize(new Dimension(10, 300));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(Theme.subheading("Average waiting time per run"), BorderLayout.WEST);
        summaryLabel.setFont(Theme.bold(12));
        summaryLabel.setForeground(Theme.PRIMARY);
        top.add(summaryLabel, BorderLayout.SOUTH);

        bars.setPreferredSize(new Dimension(10, 96));

        Theme.styleTable(comparisonTable);
        Theme.setColumnWidths(comparisonTable, 180, 180, 90, 90, 90, 80, 100, 140);
        comparisonTable.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        comparisonTable.setDefaultRenderer(Double.class, new BestValueRenderer());

        JPanel body = new JPanel(new BorderLayout(0, 10));
        body.setOpaque(false);
        body.add(bars, BorderLayout.NORTH);
        body.add(Theme.scroll(comparisonTable), BorderLayout.CENTER);

        card.add(top, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        return card;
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
        bestRunId = best.getRunId();
        comparisonModel.setRuns(selected);
        bars.setRuns(selected);

        double saved = worst.getAverageWait() - best.getAverageWait();
        summaryLabel.setText(String.format(
                "Lowest average wait: %s (%s) at %.1f min - %.1f min better than %s.",
                best.getRunId(), best.getPolicyName(), best.getAverageWait(), saved,
                worst.getRunId()));
    }

    /**
     * Draws the average waiting time of the winning run in green and bold, so the
     * decision the table supports is visible without reading every number.
     */
    private class BestValueRenderer extends javax.swing.table.DefaultTableCellRenderer {
        @Override
        public java.awt.Component getTableCellRendererComponent(JTable source, Object value,
                                                                boolean selected, boolean focused,
                                                                int row, int column) {
            Object shown = value instanceof Double ? String.format("%.1f", (Double) value) : value;
            super.getTableCellRendererComponent(source, shown, selected, focused, row, column);
            setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
            setBackground(Theme.rowBackground(source, row, selected));
            setBorder(new EmptyBorder(0, 10, 0, 14));

            int modelRow = source.convertRowIndexToModel(row);
            boolean isBest = modelRow >= 0 && modelRow < comparisonModel.getRowCount()
                    && comparisonModel.getRun(modelRow).getRunId().equals(bestRunId);
            setForeground(isBest ? Theme.SUCCESS : Theme.TEXT);
            setFont(isBest ? Theme.bold(13) : Theme.regular(13));
            return this;
        }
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
            compareSelected();
        } else if (chosen.size() == 1) {
            Dialogs.info(this, "Compare runs",
                    "Run " + chosen.get(0).getRunId()
                            + " is selected. Select one more run to compare it with.");
        }
    }

    @Override
    public void onShow() {
        availableModel.setRuns(frame.getService().history());
        comparisonModel.setRuns(List.of());
        bars.setRuns(List.of());
        summaryLabel.setText(" ");
    }

    /** Simple horizontal bars: one row per run, scaled to the longest wait. */
    private static class BarChart extends JPanel {

        private static final Color[] PALETTE = {
                Theme.PRIMARY, Theme.ACCENT, new Color(0x4A90D9),
                new Color(0x7FB3E8), new Color(0xB0CFF0)};

        private List<RunSummary> runs = List.of();

        BarChart() {
            setOpaque(false);
        }

        void setRuns(List<RunSummary> runs) {
            this.runs = new ArrayList<>(runs);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setFont(Theme.regular(12));

            if (runs.isEmpty()) {
                g2.setColor(Theme.MUTED);
                g2.drawString("Choose at least two runs to draw the comparison.", 2,
                        getHeight() / 2);
                g2.dispose();
                return;
            }

            int labelWidth = 150;
            int valueWidth = 60;
            int barSpace = Math.max(10, getWidth() - labelWidth - valueWidth - 8);
            int rowHeight = Math.max(16, Math.min(24, (getHeight() - 8) / runs.size()));
            double max = 1;
            for (RunSummary run : runs) {
                max = Math.max(max, run.getAverageWait());
            }

            FontMetrics metrics = g2.getFontMetrics();
            int index = 0;
            for (RunSummary run : runs) {
                int y = 4 + index * rowHeight;
                g2.setColor(Theme.MUTED);
                g2.drawString(run.getRunId(), 2, y + metrics.getAscent() - 2);

                int barWidth = (int) Math.round(barSpace * (run.getAverageWait() / max));
                Color color = PALETTE[index % PALETTE.length];
                g2.setPaint(new java.awt.GradientPaint(0, y,
                        new Color(Math.min(255, color.getRed() + 35),
                                Math.min(255, color.getGreen() + 35),
                                Math.min(255, color.getBlue() + 35)),
                        0, y + rowHeight - 8, color));
                g2.fillRoundRect(labelWidth, y + 2, Math.max(2, barWidth), rowHeight - 8, 6, 6);

                g2.setColor(Theme.TEXT);
                g2.setFont(Theme.bold(12));
                g2.drawString(String.format("%.1f", run.getAverageWait()),
                        labelWidth + barWidth + 6, y + metrics.getAscent() - 2);
                g2.setFont(Theme.regular(12));
                index++;
            }
            g2.setColor(Theme.GRID);
            g2.setStroke(new BasicStroke(1f));
            g2.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
            g2.dispose();
        }
    }
}
