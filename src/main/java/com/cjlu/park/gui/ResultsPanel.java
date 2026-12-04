package com.cjlu.park.gui;

import com.cjlu.park.gui.components.FlatButton;
import com.cjlu.park.gui.components.RoundedPanel;
import com.cjlu.park.gui.components.StatCard;
import com.cjlu.park.gui.components.IntervalChart;
import com.cjlu.park.model.RideStats;
import com.cjlu.park.model.TimeBucket;
import com.cjlu.park.persist.CsvExporter;
import com.cjlu.park.persist.RunRecord;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.AbstractTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.io.IOException;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Report of one finished run: headline figures and the per-ride breakdown. */
public class ResultsPanel extends JPanel implements Refreshable {

    private static final DateTimeFormatter STAMP =
            DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale.ENGLISH);

    private final MainFrame frame;

    private final JLabel runLabel = new JLabel("No run selected");
    private final JLabel metaLabel = Theme.muted(" ");
    private final JLabel verdictLabel = new JLabel(" ");
    private final StatCard guestsCard = new StatCard("Guests", "entered the park");
    private final StatCard averageCard = new StatCard("Average wait", "minutes per guest");
    private final StatCard maxCard = new StatCard("Longest wait", "minutes");
    private final StatCard ridesCard = new StatCard("Rides completed", "boardings");

    private final RideResultModel model = new RideResultModel();
    private final JTable table = new JTable(model);
    private final IntervalChart chart = new IntervalChart();
    private final JLabel chartCaption = Theme.muted(" ");

    private RunRecord record;

    public ResultsPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout(0, 16));
        setOpaque(false);
        setBorder(new EmptyBorder(28, 30, 24, 30));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
        add(buildControls(), BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel title = Theme.heading("Run results");
        title.setAlignmentX(LEFT_ALIGNMENT);
        runLabel.setFont(Theme.bold(14));
        runLabel.setForeground(Theme.PRIMARY);
        runLabel.setAlignmentX(LEFT_ALIGNMENT);
        metaLabel.setAlignmentX(LEFT_ALIGNMENT);
        verdictLabel.setFont(Theme.regular(13));
        verdictLabel.setForeground(Theme.TEXT);
        verdictLabel.setAlignmentX(LEFT_ALIGNMENT);

        JPanel cards = new JPanel(new java.awt.GridLayout(1, 4, 14, 0));
        cards.setOpaque(false);
        cards.setAlignmentX(LEFT_ALIGNMENT);
        cards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 104));
        cards.add(guestsCard);
        cards.add(averageCard);
        cards.add(maxCard);
        cards.add(ridesCard);

        header.add(title);
        header.add(Box.createVerticalStrut(6));
        header.add(runLabel);
        header.add(Box.createVerticalStrut(2));
        header.add(metaLabel);
        header.add(Box.createVerticalStrut(8));
        header.add(verdictLabel);
        header.add(Box.createVerticalStrut(16));
        header.add(cards);
        return header;
    }

    private JPanel buildBody() {
        JPanel body = new JPanel(new BorderLayout(14, 0));
        body.setOpaque(false);
        body.add(buildTableCard(), BorderLayout.CENTER);
        body.add(buildChartCard(), BorderLayout.EAST);
        return body;
    }

    private JPanel buildTableCard() {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        JLabel title = Theme.subheading("Where the time went");
        card.add(title, BorderLayout.NORTH);

        Theme.styleTable(table);
        Theme.setColumnWidths(table, 135, 60, 60, 60, 60, 55);
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        card.add(Theme.scroll(table), BorderLayout.CENTER);
        return card;
    }

    private JPanel buildChartCard() {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 8));
        card.setBorder(new EmptyBorder(16, 16, 10, 16));
        card.setPreferredSize(new Dimension(360, 10));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel title = Theme.subheading("Average wait per hour");
        title.setAlignmentX(LEFT_ALIGNMENT);
        chartCaption.setAlignmentX(LEFT_ALIGNMENT);
        header.add(title);
        header.add(Box.createVerticalStrut(2));
        header.add(chartCaption);

        card.add(header, BorderLayout.NORTH);
        card.add(chart, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildControls() {
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        controls.setOpaque(false);

        FlatButton again = new FlatButton("New simulation", FlatButton.Kind.PRIMARY);
        again.addActionListener(event -> frame.show(MainFrame.SETUP));

        FlatButton compare = new FlatButton("Compare this run", FlatButton.Kind.SECONDARY);
        compare.addActionListener(event -> {
            if (record != null) {
                frame.showComparison(List.of(record.getRunId()));
            }
        });

        FlatButton export = new FlatButton("Export CSV", FlatButton.Kind.SECONDARY);
        export.addActionListener(event -> export());

        FlatButton history = new FlatButton("Back to history", FlatButton.Kind.SECONDARY);
        history.addActionListener(event -> frame.show(MainFrame.HISTORY));

        controls.add(again);
        controls.add(compare);
        controls.add(export);
        controls.add(history);
        return controls;
    }

    /** Fills the screen with a run; called by the run screen and the history screen. */
    public void showRun(RunRecord record) {
        this.record = record;
        model.setRecord(record);
        if (record == null) {
            clearFields();
            return;
        }
        runLabel.setText("Run " + record.getRunId());
        metaLabel.setText(record.getPolicyName() + "  -  arrivals " + record.getArrivalName()
                + "  -  seed " + record.getSeed()
                + (record.getFinishedAt() == null ? "" : "  -  " + STAMP.format(record.getFinishedAt())));

        guestsCard.setValue(String.valueOf((int) record.stat("arrivals")));
        averageCard.setValue(String.format("%.1f", record.stat("averageWait")));
        maxCard.setValue(String.valueOf((int) record.stat("maxWait")));
        ridesCard.setValue(String.valueOf((int) record.stat("ridesCompleted")));
        ridesCard.setHint(String.format("%.1f per guest",
                record.stat("ridesCompleted") / Math.max(1, record.stat("arrivals"))));

        verdictLabel.setText(verdict(record));
        showIntervals(record);
    }

    private void showIntervals(RunRecord record) {
        if (record.getIntervals().isEmpty()) {
            chart.setEmptyMessage("This run was saved before hourly data was recorded.");
            chart.setBuckets(List.of());
            chartCaption.setText("no hourly data");
            return;
        }
        chart.setBuckets(record.getIntervals());
        TimeBucket peak = null;
        for (TimeBucket bucket : record.getIntervals()) {
            if (bucket.getWaitSamples() > 0
                    && (peak == null || bucket.getAverageWait() > peak.getAverageWait())) {
                peak = bucket;
            }
        }
        if (peak == null) {
            chartCaption.setText("no guests queued");
        } else {
            chartCaption.setText(String.format("peak %dh-%dh, %.1f min", peak.getIndex(),
                    peak.getIndex() + 1, peak.getAverageWait()));
        }
    }

    /**
     * One sentence the planner can act on: which ride is the bottleneck and how
     * many guests never got on anything.
     */
    private String verdict(RunRecord record) {
        RideStats worst = null;
        for (RideStats stats : record.getRideStats().values()) {
            if (worst == null || stats.getMaxWait() > worst.getMaxWait()) {
                worst = stats;
            }
        }
        int left = (int) record.stat("leftWithoutRiding");
        StringBuilder text = new StringBuilder();
        if (worst != null && worst.getMaxWait() > 0) {
            text.append("Longest queue: ").append(worst.getRideName())
                    .append(" (up to ").append(worst.getMaxWait()).append(" minutes). ");
        }
        text.append(left).append(left == 1 ? " guest" : " guests")
                .append(" left without riding anything.");
        return text.toString();
    }

    private void export() {
        if (record == null) {
            Dialogs.error(this, "Export", "There is no run to export.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export run as CSV");
        chooser.setSelectedFile(new java.io.File("run-" + record.getRunId() + ".csv"));
        chooser.setFileFilter(new FileNameExtensionFilter("CSV file", "csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path target = chooser.getSelectedFile().toPath();
        if (!target.getFileName().toString().toLowerCase().endsWith(".csv")) {
            target = target.resolveSibling(target.getFileName() + ".csv");
        }
        try {
            int rows = new CsvExporter(target).export(List.of(record));
            Dialogs.info(this, "Export complete",
                    rows + " rows written to " + target.getFileName() + ".");
        } catch (IOException e) {
            Dialogs.error(this, "Export failed", "The file could not be written: "
                    + e.getMessage());
        }
    }

    private void clearFields() {
        runLabel.setText("No run selected");
        metaLabel.setText("Start a simulation or open a run from the history.");
        verdictLabel.setText(" ");
        guestsCard.setValue("-");
        averageCard.setValue("-");
        maxCard.setValue("-");
        ridesCard.setValue("-");
        ridesCard.setHint("boardings");
        chart.setEmptyMessage("No hourly data yet.");
        chart.setBuckets(List.of());
        chartCaption.setText(" ");
    }

    @Override
    public void onShow() {
        if (record == null) {
            clearFields();
        }
    }

    /** Drops the displayed run when the history deletes it. */
    public void onRunDeleted(String runId) {
        if (record != null && record.getRunId().equals(runId)) {
            showRun(null);
        }
    }

    /** Per-ride rows of the displayed run. */
    private static class RideResultModel extends AbstractTableModel {

        private static final String[] COLUMNS = {
                "Ride", "Boarded", "Gave up", "Avg wait", "Max wait", "Fill"};

        private final List<RideStats> rows = new ArrayList<>();

        void setRecord(RunRecord record) {
            rows.clear();
            if (record != null) {
                rows.addAll(record.getRideStats().values());
            }
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() {
            return rows.size();
        }

        @Override
        public int getColumnCount() {
            return COLUMNS.length;
        }

        @Override
        public String getColumnName(int column) {
            return COLUMNS[column];
        }

        @Override
        public Class<?> getColumnClass(int columnIndex) {
            switch (columnIndex) {
                case 1:
                case 2:
                case 4:
                    return Integer.class;
                case 3:
                    return Double.class;
                default:
                    return String.class;
            }
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            RideStats stats = rows.get(rowIndex);
            switch (columnIndex) {
                case 1:
                    return stats.getBoarded();
                case 2:
                    return stats.getAbandoned();
                case 3:
                    return stats.getAverageWait();
                case 4:
                    return stats.getMaxWait();
                case 5:
                    return String.format("%.0f%%", stats.getUtilisation() * 100);
                default:
                    return stats.getRideName();
            }
        }
    }
}
