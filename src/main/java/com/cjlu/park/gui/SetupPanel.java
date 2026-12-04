package com.cjlu.park.gui;

import com.cjlu.park.engine.RunConfig;
import com.cjlu.park.engine.SimulationEngine;
import com.cjlu.park.gui.components.FlatButton;
import com.cjlu.park.gui.components.RoundedPanel;
import com.cjlu.park.service.PolicyFactory;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * Collects the settings of one simulated day. Everything is validated before an
 * engine is created, so the run screen never starts with values the engine would
 * reject.
 */
public class SetupPanel extends JPanel implements Refreshable {

    private static final int LABEL_COLUMN = 196;

    private final MainFrame frame;

    private final JTextField parkNameField = new JTextField();
    private final JSpinner dayLengthSpinner = new JSpinner(
            new SpinnerNumberModel(600, 120, 720, 30));
    private final JSpinner arrivalRateSpinner = new JSpinner(
            new SpinnerNumberModel(8, 1, 60, 1));
    private final JTextField seedField = new JTextField("20260924");
    private final JComboBox<String> arrivalCombo =
            new JComboBox<>(PolicyFactory.arrivalLabels().toArray(new String[0]));
    private final JComboBox<String> policyCombo =
            new JComboBox<>(PolicyFactory.queuePolicyLabels().toArray(new String[0]));
    private final JSpinner ratioSpinner = new JSpinner(new SpinnerNumberModel(2, 1, 10, 1));

    private final JLabel errorLabel = new JLabel(" ");
    private final JLabel ridesHint = Theme.muted("");

    public SetupPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout(0, 12));
        setOpaque(false);
        setBorder(new EmptyBorder(20, 26, 16, 26));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildForm(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);

        Theme.styleInput(parkNameField);
        Theme.styleInput(seedField);
        Theme.styleInput(dayLengthSpinner);
        Theme.styleInput(arrivalRateSpinner);
        Theme.styleInput(ratioSpinner);
        Theme.styleInput(arrivalCombo);
        Theme.styleInput(policyCombo);
        parkNameField.setText(RunConfig.defaults().getParkName());

        policyCombo.addActionListener(event -> updateRatioState());
        updateRatioState();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel title = Theme.heading("New simulation");
        title.setAlignmentX(LEFT_ALIGNMENT);
        JLabel subtitle = Theme.muted(
                "Set up the day, choose a queue policy, and start a replicable simulation.");
        subtitle.setAlignmentX(LEFT_ALIGNMENT);

        header.add(title);
        header.add(Box.createVerticalStrut(6));
        header.add(subtitle);
        return header;
    }

    private JPanel buildForm() {
        RoundedPanel card = new RoundedPanel(new BorderLayout(24, 0));
        card.setBorder(new EmptyBorder(14, 26, 12, 26));

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.anchor = GridBagConstraints.WEST;
        constraints.insets = new Insets(5, 0, 5, 0);

        int row = 0;
        row = addRow(fields, constraints, row, "Park name", parkNameField);
        row = addRow(fields, constraints, row, "Opening day length", dayLengthSpinner);
        row = addRow(fields, constraints, row, "Guests arriving per minute", arrivalRateSpinner);
        row = addRow(fields, constraints, row, "Random seed", seedField);
        row = addRow(fields, constraints, row, "Arrival pattern", arrivalCombo);
        row = addRow(fields, constraints, row, "Queue policy", policyCombo);
        row = addRow(fields, constraints, row, "FastPass ratio", ratioSpinner);

        constraints.gridx = 0;
        constraints.gridy = row;
        constraints.gridwidth = 2;
        constraints.insets = new Insets(14, 0, 0, 0);
        ridesHint.setText(" ");
        fields.add(ridesHint, constraints);
        JPanel inner = new JPanel(new BorderLayout(24, 0));
        inner.setOpaque(false);
        inner.add(fields, BorderLayout.CENTER);
        inner.add(buildNotes(), BorderLayout.EAST);
        card.add(inner, BorderLayout.NORTH);
        return card;
    }

    /** The short explainer card on the right of the form. */
    private JPanel buildNotes() {
        RoundedPanel notes = new RoundedPanel(new GridBagLayout());
        notes.setBorder(new EmptyBorder(16, 18, 16, 18));
        notes.setPreferredSize(new Dimension(300, 220));
        notes.setMaximumSize(new Dimension(300, 220));

        String[] lines = {
                "Simulation runs minute by minute",
                "Each guest follows an arrival time and a ride choice",
                "Queue rules affect wait time and abandonment"
        };
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.anchor = GridBagConstraints.NORTHWEST;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;
        gc.insets = new Insets(0, 0, 14, 0);
        for (int i = 0; i < lines.length; i++) {
            gc.gridy = i;
            notes.add(Theme.body("<html><body width=260>\u2022  " + lines[i] + "</body></html>"), gc);
        }
        gc.gridy = lines.length;
        gc.weighty = 1;
        gc.fill = GridBagConstraints.VERTICAL;
        JPanel filler = new JPanel();
        filler.setOpaque(false);
        notes.add(filler, gc);
        return notes;
    }

    private int addRow(JPanel form, GridBagConstraints constraints, int row,
                       String label, JComponent field) {
        constraints.gridy = row;
        constraints.gridx = 0;
        constraints.weightx = 0;
        constraints.gridwidth = 1;
        JLabel caption = Theme.body(label);
        caption.setPreferredSize(new Dimension(LABEL_COLUMN, 28));
        form.add(caption, constraints);

        constraints.gridx = 1;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        field.setMaximumSize(new Dimension(240, 32));
        form.add(field, constraints);
        constraints.fill = GridBagConstraints.NONE;
        return row + 1;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout(0, 12));
        footer.setOpaque(false);

        errorLabel.setFont(Theme.bold(12));
        errorLabel.setForeground(Theme.DANGER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttons.setOpaque(false);
        FlatButton start = new FlatButton("Start simulation", FlatButton.Kind.PRIMARY);
        start.addActionListener(event -> startRun());
        FlatButton allPolicies = new FlatButton("Run all three queue policies",
                FlatButton.Kind.SECONDARY);
        allPolicies.addActionListener(event -> runAllPolicies());
        FlatButton reset = new FlatButton("Reset to defaults", FlatButton.Kind.SECONDARY);
        reset.addActionListener(event -> resetDefaults());
        buttons.add(start);
        buttons.add(allPolicies);
        buttons.add(reset);

        footer.add(errorLabel, BorderLayout.NORTH);
        footer.add(buttons, BorderLayout.CENTER);
        return footer;
    }

    private void updateRatioState() {
        boolean fastPass = PolicyFactory.FAST_PASS.equals(policyCombo.getSelectedItem());
        ratioSpinner.setEnabled(fastPass);
    }

    private void resetDefaults() {
        RunConfig defaults = RunConfig.defaults();
        parkNameField.setText(defaults.getParkName());
        dayLengthSpinner.setValue(defaults.getCloseMinute() - defaults.getOpenMinute());
        arrivalRateSpinner.setValue(defaults.getArrivalRatePerMinute());
        seedField.setText(String.valueOf(defaults.getSeed()));
        arrivalCombo.setSelectedItem(PolicyFactory.UNIFORM);
        policyCombo.setSelectedItem(PolicyFactory.FIFO);
        ratioSpinner.setValue(2);
        errorLabel.setText(" ");
        updateRatioState();
    }

    /**
     * Validates the form once, then starts a single run with the chosen policy.
     */
    private void startRun() {
        RunConfig config = collectConfig();
        if (config == null) {
            return;
        }
        try {
            SimulationEngine engine = frame.getService().createEngine(config,
                    (String) policyCombo.getSelectedItem(),
                    (Integer) ratioSpinner.getValue(),
                    (String) arrivalCombo.getSelectedItem());
            frame.startSimulation(engine);
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (RuntimeException e) {
            showError("The simulation could not start: " + e.getMessage());
        }
    }

    /**
     * Runs the same day three times, once per queue policy, and opens the
     * comparison screen with the three stored results.
     */
    private void runAllPolicies() {
        RunConfig config = collectConfig();
        if (config == null) {
            return;
        }
        try {
            java.util.List<String> ids = frame.getService().runAllPolicies(config,
                    (String) arrivalCombo.getSelectedItem(),
                    (Integer) ratioSpinner.getValue());
            frame.showComparison(ids);
        } catch (RuntimeException e) {
            showError("The comparison could not be completed: " + e.getMessage());
        }
    }

    /** @return the validated configuration, or {@code null} with an error shown. */
    private RunConfig collectConfig() {
        errorLabel.setText(" ");
        if (frame.getService().getParkService().rideCount() == 0) {
            showError("The park has no rides. Add at least one on the Rides screen.");
            return null;
        }
        String parkName = parkNameField.getText().trim();
        if (parkName.isEmpty()) {
            showError("Enter a name for the park.");
            parkNameField.requestFocusInWindow();
            return null;
        }
        long seed;
        try {
            seed = Long.parseLong(seedField.getText().trim());
        } catch (NumberFormatException e) {
            showError("The random seed must be a whole number, for example 20260924.");
            seedField.requestFocusInWindow();
            return null;
        }
        try {
            return new RunConfig(parkName, 0, (Integer) dayLengthSpinner.getValue(),
                    (Integer) arrivalRateSpinner.getValue(), seed);
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
            return null;
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
    }

    @Override
    public void onShow() {
        errorLabel.setText(" ");
        int rides = frame.getService().getParkService().rideCount();
        ridesHint.setText(rides + " ride" + (rides == 1 ? "" : "s")
                + " will be simulated. Rides are edited on the Rides screen.");
        ridesHint.setForeground(rides == 0 ? Theme.DANGER : Theme.MUTED);
    }
}
