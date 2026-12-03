package com.cjlu.park.gui;

import com.cjlu.park.domain.Ride;
import com.cjlu.park.engine.Park;
import com.cjlu.park.engine.SimulationEngine;
import com.cjlu.park.gui.components.FlatButton;
import com.cjlu.park.gui.components.RoundedPanel;
import com.cjlu.park.gui.components.StatCard;
import com.cjlu.park.model.RideStats;
import com.cjlu.park.persist.RunRecord;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTable;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;

/**
 * Shows a day being simulated. The engine is advanced by a Swing timer on the
 * event thread, so the table, the clock and the counts can be read directly from
 * the engine without any synchronisation.
 */
public class LiveRunPanel extends JPanel implements Refreshable {

    private static final int TIMER_DELAY_MS = 40;

    private final MainFrame frame;

    private final JLabel clockLabel = new JLabel("-");
    private final JLabel policyLabel = Theme.muted(" ");
    private final JProgressBar progress = new JProgressBar();
    private final StatCard arrivedCard = new StatCard("Guests arrived", "entered the park");
    private final StatCard waitingCard = new StatCard("Waiting now", "in the queues");
    private final StatCard ridingCard = new StatCard("On board", "currently riding");
    private final StatCard unhappyCard = new StatCard("Never rode", "left without a ride");

    private final RideTableModel model = new RideTableModel();
    private final JTable table = new JTable(model);

    private final FlatButton pauseButton = new FlatButton("Pause", FlatButton.Kind.SECONDARY);
    private final FlatButton finishButton = new FlatButton("Finish now", FlatButton.Kind.SECONDARY);
    private final JComboBox<String> speedCombo =
            new JComboBox<>(new String[]{"Slow", "Normal", "Fast"});

    private SimulationEngine engine;
    private Timer timer;
    private RunRecord result;
    private boolean pausedByNavigation;

    public LiveRunPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.BACKGROUND);
        setBorder(new EmptyBorder(28, 30, 24, 30));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
        add(buildControls(), BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel title = Theme.heading("Simulating the day");
        title.setAlignmentX(LEFT_ALIGNMENT);
        policyLabel.setAlignmentX(LEFT_ALIGNMENT);

        clockLabel.setFont(Theme.bold(15));
        clockLabel.setForeground(Theme.PRIMARY);
        clockLabel.setAlignmentX(LEFT_ALIGNMENT);

        progress.setMaximum(600);
        progress.setValue(0);
        progress.setPreferredSize(new Dimension(10, 8));
        progress.setBorderPainted(false);
        progress.setBackground(Theme.TRACK);
        progress.setForeground(Theme.PRIMARY);

        header.add(title);
        header.add(Box.createVerticalStrut(6));
        header.add(policyLabel);
        header.add(Box.createVerticalStrut(14));
        header.add(clockLabel);
        header.add(Box.createVerticalStrut(6));
        header.add(progress);
        header.add(Box.createVerticalStrut(16));

        JPanel cards = new JPanel(new GridLayout(1, 4, 14, 0));
        cards.setOpaque(false);
        cards.setAlignmentX(LEFT_ALIGNMENT);
        cards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 104));
        cards.add(arrivedCard);
        cards.add(waitingCard);
        cards.add(ridingCard);
        cards.add(unhappyCard);
        header.add(cards);
        return header;
    }

    private JPanel buildBody() {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        JLabel title = Theme.subheading("Queues right now");
        card.add(title, BorderLayout.NORTH);

        Theme.styleTable(table);
        Theme.setColumnWidths(table, 180, 85, 75, 85, 85, 85, 85, 85, 95);
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        card.add(Theme.scroll(table), BorderLayout.CENTER);
        return card;
    }

    private JPanel buildControls() {
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        controls.setOpaque(false);

        pauseButton.addActionListener(event -> togglePause());
        finishButton.addActionListener(event -> finishRun());

        FlatButton cancel = new FlatButton("Cancel run", FlatButton.Kind.SECONDARY);
        cancel.addActionListener(event -> cancelRun());

        speedCombo.setSelectedIndex(1);
        speedCombo.setFont(Theme.regular(13));
        speedCombo.addActionListener(event -> applySpeed());

        controls.add(pauseButton);
        controls.add(finishButton);
        controls.add(cancel);
        controls.add(Box.createHorizontalStrut(12));
        controls.add(Theme.muted("Speed"));
        controls.add(speedCombo);
        return controls;
    }

    /** Starts a fresh day. Called by the main window when the setup screen submits. */
    public void start(SimulationEngine engine) {
        if (timer != null) {
            timer.stop();
        }
        this.engine = engine;
        this.result = null;
        this.pausedByNavigation = false;
        this.model.setEngine(engine);

        policyLabel.setText("Queue policy: " + engine.getPolicy().displayName()
                + "   -   arrivals: " + engine.getArrival().name()
                + "   -   seed " + engine.getConfig().getSeed());
        progress.setMaximum(engine.getConfig().getDayLength());
        progress.setValue(0);
        pauseButton.setText("Pause");
        pauseButton.setEnabled(true);
        finishButton.setEnabled(true);

        timer = new Timer(TIMER_DELAY_MS, event -> tick());
        applySpeed();
        timer.start();
        refreshCounts();
        model.fireTableDataChanged();
    }

    private void applySpeed() {
        if (timer == null) {
            return;
        }
        switch (speedCombo.getSelectedIndex()) {
            case 0:
                timer.setDelay(90);
                break;
            case 2:
                timer.setDelay(18);
                break;
            default:
                timer.setDelay(TIMER_DELAY_MS);
                break;
        }
    }

    private void tick() {
        if (engine == null) {
            return;
        }
        int minutesPerTick = speedCombo.getSelectedIndex() == 0 ? 1 : 4;
        engine.step(minutesPerTick);
        refreshCounts();
        model.fireTableDataChanged();
        if (engine.isDayFinished()) {
            finishRun();
        }
    }

    private void togglePause() {
        if (timer == null) {
            return;
        }
        if (timer.isRunning()) {
            timer.stop();
            pauseButton.setText("Resume");
        } else {
            timer.start();
            pauseButton.setText("Pause");
        }
    }

    private void finishRun() {
        if (engine == null || result != null) {
            return;
        }
        if (timer != null) {
            timer.stop();
        }
        result = engine.runDay();
        pauseButton.setEnabled(false);
        finishButton.setEnabled(false);
        refreshCounts();
        model.fireTableDataChanged();
        frame.refreshStatus();
        frame.showResults(result);
    }

    private void cancelRun() {
        if (!Dialogs.confirm(this, "Cancel run",
                "Stop this simulation? The day will not be saved.")) {
            return;
        }
        if (timer != null) {
            timer.stop();
        }
        engine = null;
        result = null;
        pausedByNavigation = false;
        frame.show(MainFrame.SETUP);
    }

    private void refreshCounts() {
        if (engine == null) {
            return;
        }
        int now = engine.getClock().now();
        clockLabel.setText("Minute " + now + " of " + engine.getConfig().getCloseMinute());
        progress.setValue(Math.min(progress.getMaximum(),
                now - engine.getConfig().getOpenMinute()));

        Park park = engine.getPark();
        int waiting = 0;
        int riding = 0;
        for (Ride ride : park.getRides()) {
            waiting += ride.getQueue().size();
            riding += ride.getOnBoard().size();
        }
        arrivedCard.setValue(String.valueOf(engine.getStats().getArrivals()));
        waitingCard.setValue(String.valueOf(waiting));
        ridingCard.setValue(String.valueOf(riding));
        unhappyCard.setValue(String.valueOf(engine.getStats().countWithoutRide()));
    }

    /** Stops the clock when the user opens another screen in the middle of a day. */
    public void pauseForNavigation() {
        if (result != null || timer == null || !timer.isRunning()) {
            return;
        }
        timer.stop();
        pausedByNavigation = true;
        pauseButton.setText("Resume");
    }

    /** Continues a day that was paused only because the user navigated away. */
    public void resumeAfterNavigation() {
        if (!pausedByNavigation || result != null || timer == null) {
            return;
        }
        pausedByNavigation = false;
        timer.start();
        pauseButton.setText("Pause");
    }

    @Override
    public void onShow() {
        if (engine == null) {
            clockLabel.setText("No run in progress - start one from New simulation.");
        }
    }

    /** Live rows: one per ride, read straight from the engine. */
    private static class RideTableModel extends AbstractTableModel {

        private static final String[] COLUMNS = {
                "Ride", "Status", "Queue", "Est. wait", "On board", "Boarded", "Avg wait",
                "Max wait", "Seats filled"};

        private SimulationEngine engine;

        void setEngine(SimulationEngine engine) {
            this.engine = engine;
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() {
            return engine == null ? 0 : engine.getPark().getRides().size();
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
                case 2:
                case 3:
                case 4:
                case 5:
                case 7:
                    return Integer.class;
                case 6:
                    return Double.class;
                default:
                    return String.class;
            }
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            Ride ride = engine.getPark().getRides().get(rowIndex);
            RideStats stats = engine.getStats().getPerRide().get(ride.getName());
            switch (columnIndex) {
                case 1:
                    return ride.isOpen() ? "Running" : "Closed";
                case 2:
                    return ride.getQueue().size();
                case 3:
                    return ride.estimatedWait();
                case 4:
                    return ride.getOnBoard().size();
                case 5:
                    return stats == null ? 0 : stats.getBoarded();
                case 6:
                    return stats == null ? 0.0 : stats.getAverageWait();
                case 7:
                    return stats == null ? 0 : stats.getMaxWait();
                case 8:
                    return stats == null ? "-" : String.format("%.0f%%",
                            stats.getUtilisation() * 100);
                default:
                    return ride.getName();
            }
        }
    }
}
