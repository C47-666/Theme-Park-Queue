package com.cjlu.park.gui;

import com.cjlu.park.engine.RunConfig;
import com.cjlu.park.gui.components.FlatButton;
import com.cjlu.park.gui.components.RoundedPanel;
import com.cjlu.park.gui.components.StatCard;
import com.cjlu.park.model.RunSummary;
import com.cjlu.park.service.SimulationService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/** Landing screen: what the park contains, how it has performed, where to go next. */
public class DashboardPanel extends JPanel implements Refreshable {

    private final MainFrame frame;
    private final StatCard ridesCard = new StatCard("Rides in the park", "managed on the Rides screen");
    private final StatCard runsCard = new StatCard("Recorded runs", "kept in Apache Derby");
    private final StatCard policyCard = new StatCard("Lowest average wait", "across recorded runs");

    private final RunTableModel model = new RunTableModel(
            RunTableModel.Column.RUN_ID,
            RunTableModel.Column.FINISHED,
            RunTableModel.Column.POLICY,
            RunTableModel.Column.ARRIVALS,
            RunTableModel.Column.AVERAGE_WAIT);
    private final JTable table = new JTable(model);
    private final JLabel recentHint = Theme.muted("");

    public DashboardPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout(0, 18));
        setBackground(Theme.BACKGROUND);
        setBorder(new EmptyBorder(28, 30, 24, 30));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildRecentCard(), BorderLayout.CENTER);
        add(buildActions(), BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel title = Theme.heading("Dashboard");
        title.setAlignmentX(LEFT_ALIGNMENT);
        JLabel subtitle = Theme.muted("Plan a day at " + RunConfig.defaults().getParkName()
                + ", watch the queues and compare queue policies.");
        subtitle.setAlignmentX(LEFT_ALIGNMENT);

        JPanel stats = new JPanel(new GridLayout(1, 3, 16, 0));
        stats.setOpaque(false);
        stats.setAlignmentX(LEFT_ALIGNMENT);
        stats.add(ridesCard);
        stats.add(runsCard);
        stats.add(policyCard);
        stats.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 112));

        header.add(title);
        header.add(Box.createVerticalStrut(6));
        header.add(subtitle);
        header.add(Box.createVerticalStrut(22));
        header.add(stats);
        return header;
    }

    private JPanel buildRecentCard() {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = Theme.subheading("Recent runs");
        recentHint.setBorder(BorderFactory.createEmptyBorder(2, 10, 0, 0));
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        left.setOpaque(false);
        left.add(title);
        left.add(recentHint);
        header.add(left, BorderLayout.WEST);

        FlatButton viewAll = new FlatButton("View all runs", FlatButton.Kind.SECONDARY);
        viewAll.addActionListener(event -> frame.show(MainFrame.HISTORY));
        header.add(viewAll, BorderLayout.EAST);

        Theme.styleTable(table);
        Theme.setColumnWidths(table, 180, 150, 180, 90, 100);
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent event) {
                if (event.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    openSelectedRun();
                }
            }
        });

        card.add(header, BorderLayout.NORTH);
        card.add(Theme.scroll(table), BorderLayout.CENTER);
        return card;
    }

    private JPanel buildActions() {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);

        FlatButton start = new FlatButton("Start a new simulation", FlatButton.Kind.PRIMARY);
        start.addActionListener(event -> frame.show(MainFrame.SETUP));

        FlatButton compare = new FlatButton("Compare runs", FlatButton.Kind.SECONDARY);
        compare.addActionListener(event -> frame.show(MainFrame.COMPARE));

        FlatButton rides = new FlatButton("Manage rides", FlatButton.Kind.SECONDARY);
        rides.addActionListener(event -> frame.show(MainFrame.RIDES));

        actions.add(start);
        actions.add(compare);
        actions.add(rides);
        return actions;
    }

    private void openSelectedRun() {
        RunSummary run = model.getRun(table.getSelectedRow());
        frame.getService().findRun(run.getRunId()).ifPresent(record -> frame.showResults(record));
    }

    @Override
    public void onShow() {
        SimulationService service = frame.getService();
        ridesCard.setValue(String.valueOf(service.getParkService().rideCount()));
        runsCard.setValue(String.valueOf(service.runCount()));

        Map<String, Double> averages = service.averageWaitByPolicy();
        if (averages.isEmpty()) {
            policyCard.setValue("-");
            policyCard.setHint("no runs recorded yet");
        } else {
            Map.Entry<String, Double> best = averages.entrySet().iterator().next();
            policyCard.setValue(shorten(best.getKey()));
            policyCard.setHint(String.format("%.1f minutes average wait", best.getValue()));
        }

        List<RunSummary> runs = service.history();
        recentHint.setText(runs.isEmpty() ? "  nothing recorded yet" : "");
        List<RunSummary> recent = runs.size() > 6 ? runs.subList(0, 6) : runs;
        model.setRuns(recent.isEmpty() ? Collections.emptyList() : recent);
    }

    private String shorten(String policy) {
        return policy.replace("First come, first served", "FIFO")
                .replace("FastPass ratio", "FastPass")
                .replace("VIP first", "VIP first");
    }
}
