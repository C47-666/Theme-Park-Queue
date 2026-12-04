package com.cjlu.park.gui;

import com.cjlu.park.engine.SimulationEngine;
import com.cjlu.park.gui.components.BrandMark;
import com.cjlu.park.gui.components.GlowPanel;
import com.cjlu.park.gui.components.NavButton;
import com.cjlu.park.model.RunSummary;
import com.cjlu.park.persist.RunRecord;
import com.cjlu.park.service.SimulationService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The application window: a fixed sidebar for navigation and a card layout for
 * the screens. It also coordinates the flow between screens - the setup screen
 * hands an engine to the run screen, and the run screen hands the finished run
 * to the result screen - so no screen needs to know about any other.
 */
public class MainFrame extends JFrame {

    public static final String DASHBOARD = "Dashboard";
    public static final String SETUP = "New simulation";
    public static final String LIVE = "Running";
    public static final String RESULTS = "Results";
    public static final String HISTORY = "Run history";
    public static final String COMPARE = "Compare runs";
    public static final String RIDES = "Rides";

    private final SimulationService service;
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new GlowPanel(cards);
    private final Map<String, JPanel> screens = new LinkedHashMap<>();
    private final Map<String, NavButton> navButtons = new LinkedHashMap<>();

    private final LiveRunPanel livePanel;
    private final ResultsPanel resultsPanel;
    private final ComparePanel comparePanel;

    private String currentScreen = DASHBOARD;

    private final JLabel databaseLabel = new JLabel();
    private final JLabel countsLabel = new JLabel();

    public MainFrame(SimulationService service) {
        super("Theme Park Queue - Operations Decision Support");
        this.service = service;

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                shutdown();
            }
        });

        livePanel = new LiveRunPanel(this);
        resultsPanel = new ResultsPanel(this);
        comparePanel = new ComparePanel(this);

        register(DASHBOARD, new DashboardPanel(this));
        register(SETUP, new SetupPanel(this));
        register(LIVE, livePanel);
        register(RESULTS, resultsPanel);
        register(HISTORY, new HistoryPanel(this));
        register(COMPARE, comparePanel);
        register(RIDES, new RidesPanel(this));

        setLayout(new BorderLayout());
        add(createSidebar(), BorderLayout.WEST);
        add(content, BorderLayout.CENTER);

        setSize(1200, 780);
        setMinimumSize(new Dimension(1040, 700));
        setLocationRelativeTo(null);
        show(DASHBOARD);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Theme.SIDEBAR);
        sidebar.setPreferredSize(new Dimension(228, 0));

        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setBorder(BorderFactory.createEmptyBorder(26, 22, 22, 22));

        BrandMark mark = new BrandMark();
        mark.setAlignmentX(LEFT_ALIGNMENT);
        brand.add(mark);
        brand.add(Box.createVerticalStrut(12));

        JLabel name = new JLabel("Theme Park Queue");
        name.setFont(Theme.bold(17));
        name.setForeground(Theme.TEXT);
        name.setAlignmentX(LEFT_ALIGNMENT);

        JLabel tagline = new JLabel("Operations console");
        tagline.setFont(Theme.regular(12));
        tagline.setForeground(Theme.PRIMARY);
        tagline.setAlignmentX(LEFT_ALIGNMENT);

        brand.add(name);
        brand.add(Box.createVerticalStrut(4));
        brand.add(tagline);
        brand.add(Box.createVerticalStrut(26));

        for (String key : List.of(DASHBOARD, SETUP, HISTORY, COMPARE, RIDES)) {
            NavButton button = new NavButton(key);
            button.setAlignmentX(LEFT_ALIGNMENT);
            button.addActionListener(event -> show(key));
            navButtons.put(key, button);
            brand.add(button);
            brand.add(Box.createVerticalStrut(2));
        }

        JPanel footer = new JPanel();
        footer.setOpaque(false);
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setBorder(BorderFactory.createEmptyBorder(18, 22, 22, 22));
        databaseLabel.setFont(Theme.regular(11));
        databaseLabel.setForeground(Theme.MUTED);
        countsLabel.setFont(Theme.regular(11));
        countsLabel.setForeground(Theme.MUTED);
        databaseLabel.setAlignmentX(LEFT_ALIGNMENT);
        countsLabel.setAlignmentX(LEFT_ALIGNMENT);
        footer.add(databaseLabel);
        footer.add(Box.createVerticalStrut(4));
        footer.add(countsLabel);

        sidebar.add(brand, BorderLayout.NORTH);
        sidebar.add(footer, BorderLayout.SOUTH);
        return sidebar;
    }

    private void register(String key, JPanel screen) {
        screens.put(key, screen);
        content.add(screen, key);
    }

    /** Shows a screen and lets it reload its data before the user sees it. */
    public void show(String key) {
        String previous = currentScreen;
        if (LIVE.equals(previous) && !LIVE.equals(key)) {
            // Leaving the run screen must not let the day continue unseen.
            livePanel.pauseForNavigation();
        }

        cards.show(content, key);
        currentScreen = key;
        for (Map.Entry<String, NavButton> entry : navButtons.entrySet()) {
            entry.getValue().setSelected(entry.getKey().equals(key));
        }

        JPanel screen = screens.get(key);
        if (screen instanceof Refreshable) {
            try {
                ((Refreshable) screen).onShow();
            } catch (RuntimeException e) {
                Dialogs.error(this, "Could not load this screen", e.getMessage());
            }
        }
        refreshStatus();

        if (LIVE.equals(key) && !LIVE.equals(previous)) {
            livePanel.resumeAfterNavigation();
        }
    }

    public void refreshStatus() {
        databaseLabel.setText("Derby " + service.getDatabase().describe());
        countsLabel.setText(service.getParkService().rideCount() + " rides  -  "
                + service.runCount() + " recorded runs");
    }

    public SimulationService getService() {
        return service;
    }

    /** Called by the setup screen when the user starts a day. */
    public void startSimulation(SimulationEngine engine) {
        show(LIVE);
        livePanel.start(engine);
    }

    /** Called by the run screen when the day is over. */
    public void showResults(RunRecord record) {
        resultsPanel.showRun(record);
        show(RESULTS);
    }

    /** Keeps the result screen from showing a run that was just deleted. */
    public void runDeleted(String runId) {
        resultsPanel.onRunDeleted(runId);
    }

    /**
     * Called by the history and result screens to jump into a comparison. A
     * single run coming from the result screen is paired with the newest other
     * run, so "compare this run" never ends on a dead-end screen.
     */
    public void showComparison(List<String> runIds) {
        List<String> ids = new ArrayList<>(runIds);
        if (ids.size() == 1) {
            for (RunSummary run : service.history()) {
                if (!run.getRunId().equals(ids.get(0))) {
                    ids.add(run.getRunId());
                    break;
                }
            }
        }
        show(COMPARE);
        comparePanel.preselect(ids);
    }

    public void shutdown() {
        livePanel.stopTimer();
        try {
            service.shutdown();
        } catch (RuntimeException ignored) {
            // Closing the window must never fail because the database was
            // already shut down.
        }
        dispose();
        System.exit(0);
    }
}
