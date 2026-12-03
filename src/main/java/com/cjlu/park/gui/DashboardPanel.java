package com.cjlu.park.gui;

import com.cjlu.park.engine.RunConfig;
import com.cjlu.park.gui.components.FlatButton;
import com.cjlu.park.gui.components.FlowStrip;
import com.cjlu.park.gui.components.RouteCard;
import com.cjlu.park.gui.components.RouteIcon;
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
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Home screen and navigation hub: where to go, what the park contains and how
 * the recorded days performed. Each destination is a card the planner can
 * click, so the home page is an actual router rather than a wall of buttons.
 */
public class DashboardPanel extends JPanel implements Refreshable {

    private final MainFrame frame;
    private final StatCard ridesCard = new StatCard("Rides in the park", "managed on the Rides screen");
    private final StatCard runsCard = new StatCard("Recorded runs", "kept in Apache Derby");
    private final StatCard policyCard = new StatCard("Lowest average wait", "across recorded runs");

    private final RunTableModel model = new RunTableModel(
            RunTableModel.Column.RUN_ID,
            RunTableModel.Column.FINISHED,
            RunTableModel.Column.POLICY,
            RunTableModel.Column.AVERAGE_WAIT,
            RunTableModel.Column.RIDES_PER_GUEST);
    private final JTable table = new JTable(model);
    private final JLabel recentHint = Theme.muted("");
    private final FlowStrip flow;

    public DashboardPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout(0, 14));
        setOpaque(false);
        setBorder(new EmptyBorder(24, 28, 20, 28));

        flow = new FlowStrip(
                new FlowStrip.Step("1", "Configure the day", () -> frame.show(MainFrame.SETUP)),
                new FlowStrip.Step("2", "Watch the queues", () -> frame.show(MainFrame.LIVE)),
                new FlowStrip.Step("3", "Read the results", () -> frame.show(MainFrame.RESULTS)));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildCentre(), BorderLayout.CENTER);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel title = Theme.heading("Operations hub");
        title.setAlignmentX(LEFT_ALIGNMENT);
        JLabel subtitle = Theme.muted("Plan a day at " + RunConfig.defaults().getParkName()
                + ", watch the queues and compare queue policies.");
        subtitle.setAlignmentX(LEFT_ALIGNMENT);

        JPanel stats = new JPanel(new GridLayout(1, 3, 14, 0));
        stats.setOpaque(false);
        stats.setAlignmentX(LEFT_ALIGNMENT);
        stats.add(ridesCard);
        stats.add(runsCard);
        stats.add(policyCard);
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 104));

        header.add(title);
        header.add(Box.createVerticalStrut(5));
        header.add(subtitle);
        header.add(Box.createVerticalStrut(16));
        header.add(stats);
        header.add(Box.createVerticalStrut(14));
        header.add(flow);
        flow.setAlignmentX(LEFT_ALIGNMENT);
        flow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        return header;
    }

    private JPanel buildCentre() {
        JPanel centre = new JPanel(new BorderLayout(0, 14));
        centre.setOpaque(false);

        JPanel routes = new JPanel(new GridLayout(2, 3, 14, 14));
        routes.setOpaque(false);
        routes.add(card("New simulation", "Set the crowd, seed and queue rule, then run a day.",
                RouteIcon.Glyph.SIMULATION, () -> frame.show(MainFrame.SETUP)));
        routes.add(card("Live monitor", "Follow queues and waiting time minute by minute.",
                RouteIcon.Glyph.LIVE, () -> frame.show(MainFrame.LIVE)));
        routes.add(card("Results", "Per-ride figures, peak hour and a CSV export.",
                RouteIcon.Glyph.RESULTS, this::openLatestResults));
        routes.add(card("Run history", "Reopen any saved day or remove old runs.",
                RouteIcon.Glyph.HISTORY, () -> frame.show(MainFrame.HISTORY)));
        routes.add(card("Compare runs", "Put queue policies side by side on one chart.",
                RouteIcon.Glyph.COMPARE, () -> frame.show(MainFrame.COMPARE)));
        routes.add(card("Manage rides", "Change capacity, restrictions and opening hours.",
                RouteIcon.Glyph.RIDES, () -> frame.show(MainFrame.RIDES)));

        centre.add(routes, BorderLayout.CENTER);
        centre.add(buildRecentCard(), BorderLayout.SOUTH);
        return centre;
    }

    private RouteCard card(String title, String description, RouteIcon.Glyph glyph, Runnable go) {
        return new RouteCard(title, description, glyph, go);
    }

    private JPanel buildRecentCard() {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(14, 18, 12, 18));
        card.setPreferredSize(new Dimension(0, 196));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel caption = Theme.subheading("Recent runs");
        recentHint.setBorder(BorderFactory.createEmptyBorder(2, 10, 0, 0));
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        left.setOpaque(false);
        left.add(caption);
        left.add(recentHint);
        header.add(left, BorderLayout.WEST);

        FlatButton viewAll = new FlatButton("View all runs", FlatButton.Kind.SECONDARY);
        viewAll.addActionListener(event -> frame.show(MainFrame.HISTORY));
        header.add(viewAll, BorderLayout.EAST);

        Theme.styleTable(table);
        Theme.setColumnWidths(table, 190, 150, 190, 100, 110);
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

    /** Opens the newest recorded day, or the empty results screen if there is none. */
    private void openLatestResults() {
        List<RunSummary> runs = frame.getService().history();
        if (runs.isEmpty()) {
            frame.show(MainFrame.RESULTS);
            return;
        }
        frame.getService().findRun(runs.get(0).getRunId())
                .ifPresent(record -> frame.showResults(record));
    }

    private void openSelectedRun() {
        RunSummary run = model.getRun(table.getSelectedRow());
        frame.getService().findRun(run.getRunId()).ifPresent(record -> frame.showResults(record));
    }

    @Override
    public void onShow() {
        SimulationService service = frame.getService();
        int rideCount = service.getParkService().rideCount();
        int runCount = service.runCount();
        ridesCard.setValue(String.valueOf(rideCount));
        runsCard.setValue(String.valueOf(runCount));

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
        List<RunSummary> recent = runs.size() > 5 ? runs.subList(0, 5) : runs;
        model.setRuns(recent.isEmpty() ? Collections.emptyList() : recent);

        // With runs recorded the natural next step is reading them; otherwise
        // the planner is still at the configuration step.
        flow.setActiveIndex(runCount == 0 ? 0 : 2);
    }

    private String shorten(String policy) {
        return policy.replace("First come, first served", "FIFO")
                .replace("FastPass ratio", "FastPass")
                .replace("VIP first", "VIP first");
    }
}
