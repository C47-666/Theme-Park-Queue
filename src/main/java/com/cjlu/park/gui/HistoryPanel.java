package com.cjlu.park.gui;

import com.cjlu.park.gui.components.FlatButton;
import com.cjlu.park.gui.components.RoundedPanel;
import com.cjlu.park.model.RunSummary;
import com.cjlu.park.persist.RunRecord;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

/** The stored runs, newest first, with opening, comparing and deleting. */
public class HistoryPanel extends JPanel implements Refreshable {

    private final MainFrame frame;

    private final RunTableModel model = new RunTableModel(
            RunTableModel.Column.RUN_ID,
            RunTableModel.Column.FINISHED,
            RunTableModel.Column.POLICY,
            RunTableModel.Column.ARRIVAL,
            RunTableModel.Column.ARRIVALS,
            RunTableModel.Column.AVERAGE_WAIT,
            RunTableModel.Column.MAX_WAIT,
            RunTableModel.Column.RIDES,
            RunTableModel.Column.LEFT_WITHOUT);
    private final JTable table = new JTable(model);
    private final JLabel countLabel = Theme.muted(" ");

    public HistoryPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.BACKGROUND);
        setBorder(new EmptyBorder(28, 30, 24, 30));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildTableCard(), BorderLayout.CENTER);
        add(buildControls(), BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel title = Theme.heading("Run history");
        title.setAlignmentX(LEFT_ALIGNMENT);
        JLabel subtitle = Theme.muted(
                "Every simulated day is stored in the embedded database, so results survive a restart.");
        subtitle.setAlignmentX(LEFT_ALIGNMENT);

        header.add(title);
        header.add(Box.createVerticalStrut(6));
        header.add(subtitle);
        return header;
    }

    private JPanel buildTableCard() {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        header.setOpaque(false);
        header.add(Theme.subheading("Recorded runs"));
        countLabel.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 10, 0, 0));
        header.add(countLabel);

        Theme.styleTable(table);
        Theme.setColumnWidths(table, 180, 150, 190, 110, 80, 90, 90, 80, 150);
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent event) {
                if (event.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    openSelected();
                }
            }
        });

        card.add(header, BorderLayout.NORTH);
        card.add(Theme.scroll(table), BorderLayout.CENTER);
        return card;
    }

    private JPanel buildControls() {
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        controls.setOpaque(false);

        FlatButton open = new FlatButton("Open run", FlatButton.Kind.PRIMARY);
        open.addActionListener(event -> openSelected());

        FlatButton compare = new FlatButton("Compare selected", FlatButton.Kind.SECONDARY);
        compare.addActionListener(event -> compareSelected());

        FlatButton delete = new FlatButton("Delete selected", FlatButton.Kind.DANGER);
        delete.addActionListener(event -> deleteSelected());

        FlatButton refresh = new FlatButton("Refresh", FlatButton.Kind.SECONDARY);
        refresh.addActionListener(event -> onShow());

        controls.add(open);
        controls.add(compare);
        controls.add(delete);
        controls.add(refresh);
        return controls;
    }

    private List<RunSummary> selectedRuns() {
        List<RunSummary> selected = new ArrayList<>();
        for (int row : table.getSelectedRows()) {
            selected.add(model.getRun(table.convertRowIndexToModel(row)));
        }
        return selected;
    }

    private void openSelected() {
        List<RunSummary> selected = selectedRuns();
        if (selected.isEmpty()) {
            Dialogs.info(this, "Open run", "Select a run in the table first.");
            return;
        }
        frame.getService().findRun(selected.get(0).getRunId())
                .ifPresentOrElse(frame::showResults,
                        () -> Dialogs.error(this, "Open run", "That run is no longer stored."));
    }

    private void compareSelected() {
        List<RunSummary> selected = selectedRuns();
        if (selected.size() < 2) {
            Dialogs.info(this, "Compare runs",
                    "Select at least two runs (hold Command or Shift to select several).");
            return;
        }
        List<String> ids = new ArrayList<>();
        for (RunSummary run : selected) {
            ids.add(run.getRunId());
        }
        frame.showComparison(ids);
    }

    private void deleteSelected() {
        List<RunSummary> selected = selectedRuns();
        if (selected.isEmpty()) {
            Dialogs.info(this, "Delete runs", "Select the runs you want to delete.");
            return;
        }
        String message = selected.size() == 1
                ? "Delete run " + selected.get(0).getRunId() + "? This cannot be undone."
                : "Delete " + selected.size() + " runs? This cannot be undone.";
        if (!Dialogs.confirm(this, "Delete runs", message)) {
            return;
        }
        int deleted = 0;
        try {
            for (RunSummary run : selected) {
                if (frame.getService().deleteRun(run.getRunId())) {
                    deleted++;
                }
            }
        } catch (RuntimeException e) {
            Dialogs.error(this, "Delete failed", e.getMessage());
        }
        onShow();
        if (deleted > 0) {
            JOptionPane.showMessageDialog(this, deleted + " run(s) deleted.", "Delete runs",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    @Override
    public void onShow() {
        List<RunSummary> runs = frame.getService().history();
        model.setRuns(runs);
        countLabel.setText(runs.isEmpty() ? "nothing stored yet" : runs.size() + " runs");
        frame.refreshStatus();
    }
}
