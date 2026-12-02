package com.cjlu.park.gui;

import com.cjlu.park.gui.components.FlatButton;
import com.cjlu.park.model.RideDefinition;
import com.cjlu.park.service.ParkService;

import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;

/**
 * Add or edit a ride. The dialog talks to the service itself so that a duplicate
 * name or an invalid capacity is reported next to the field, with the dialog
 * still open, instead of closing and losing what the user typed.
 */
public class RideDialog extends JDialog {

    private final ParkService service;
    private final RideDefinition existing;

    private final JTextField nameField = new JTextField();
    private final JComboBox<String> typeCombo =
            new JComboBox<>(new String[]{"Thrill ride", "Family ride"});
    private final JSpinner capacitySpinner = new JSpinner(new SpinnerNumberModel(20, 1, 200, 1));
    private final JSpinner dwellSpinner = new JSpinner(new SpinnerNumberModel(3, 1, 30, 1));
    private final JSpinner heightSpinner = new JSpinner(new SpinnerNumberModel(120, 0, 200, 5));
    private final JCheckBox premiumBox = new JCheckBox("Reserve fast-lane seats");
    private final JCheckBox openBox = new JCheckBox("Open today", true);
    private final JLabel errorLabel = new JLabel(" ");

    private boolean saved;

    public RideDialog(Window owner, ParkService service, RideDefinition existing) {
        super(owner, existing == null ? "Add ride" : "Edit ride",
                ModalityType.APPLICATION_MODAL);
        this.service = service;
        this.existing = existing;

        setLayout(new BorderLayout(0, 14));
        getRootPane().setBorder(new EmptyBorder(20, 22, 18, 22));

        add(buildForm(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);

        Theme.styleInput(nameField);
        Theme.styleInput(typeCombo);
        Theme.styleInput(capacitySpinner);
        Theme.styleInput(dwellSpinner);
        Theme.styleInput(heightSpinner);
        premiumBox.setOpaque(false);
        premiumBox.setFont(Theme.regular(13));
        openBox.setOpaque(false);
        openBox.setFont(Theme.regular(13));

        typeCombo.addActionListener(event -> premiumBox.setEnabled(isThrill()));

        if (existing != null) {
            nameField.setText(existing.getName());
            typeCombo.setSelectedIndex(RideDefinition.THRILL.equals(existing.getType()) ? 0 : 1);
            capacitySpinner.setValue(existing.getCapacity());
            dwellSpinner.setValue(existing.getDwellMin());
            heightSpinner.setValue(existing.getMinHeightCm());
            premiumBox.setSelected(existing.isPremium());
            openBox.setSelected(existing.isOpen());
        }
        premiumBox.setEnabled(isThrill());

        setSize(520, 380);
        setLocationRelativeTo(owner);
        setResizable(false);
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.anchor = GridBagConstraints.WEST;
        constraints.insets = new Insets(7, 0, 7, 12);

        int row = 0;
        row = addRow(form, constraints, row, "Name", nameField);
        row = addRow(form, constraints, row, "Type", typeCombo);
        row = addRow(form, constraints, row, "Seats per departure", capacitySpinner);
        row = addRow(form, constraints, row, "Ride duration (min)", dwellSpinner);
        row = addRow(form, constraints, row, "Minimum height (cm)", heightSpinner);
        row = addRow(form, constraints, row, "Fast lane", premiumBox);
        addRow(form, constraints, row, "Status", openBox);

        return form;
    }

    private int addRow(JPanel form, GridBagConstraints constraints, int row, String label,
                       JComponent field) {
        constraints.gridy = row;
        constraints.gridx = 0;
        JLabel caption = Theme.body(label);
        caption.setPreferredSize(new java.awt.Dimension(170, 28));
        form.add(caption, constraints);

        constraints.gridx = 1;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        form.add(field, constraints);
        return row + 1;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout(0, 10));
        footer.setOpaque(false);

        errorLabel.setFont(Theme.bold(12));
        errorLabel.setForeground(Theme.DANGER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        FlatButton cancel = new FlatButton("Cancel", FlatButton.Kind.SECONDARY);
        cancel.addActionListener(event -> dispose());
        FlatButton save = new FlatButton("Save", FlatButton.Kind.PRIMARY);
        save.addActionListener(event -> save());
        buttons.add(cancel);
        buttons.add(save);

        footer.add(errorLabel, BorderLayout.NORTH);
        footer.add(buttons, BorderLayout.SOUTH);
        return footer;
    }

    private boolean isThrill() {
        return typeCombo.getSelectedIndex() == 0;
    }

    private void save() {
        errorLabel.setText(" ");
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            showError("Enter a name for the ride.");
            nameField.requestFocusInWindow();
            return;
        }
        String type = isThrill() ? RideDefinition.THRILL : RideDefinition.FAMILY;
        int id = existing == null ? 0 : existing.getRideId();
        try {
            RideDefinition definition = new RideDefinition(id, name, type,
                    (Integer) capacitySpinner.getValue(),
                    (Integer) dwellSpinner.getValue(),
                    (Integer) heightSpinner.getValue(),
                    premiumBox.isSelected() && isThrill(),
                    openBox.isSelected());
            if (existing == null) {
                service.addRide(definition);
            } else {
                service.updateRide(definition);
            }
            saved = true;
            dispose();
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (RuntimeException e) {
            showError("Could not save the ride: " + e.getMessage());
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
    }

    public boolean isSaved() {
        return saved;
    }
}
