package com.cjlu.park.gui;

import com.cjlu.park.gui.components.FlatButton;
import com.cjlu.park.gui.components.RoundedPanel;
import com.cjlu.park.model.RideDefinition;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

/**
 * Maintains the rides stored in the database. Changes made here are what the
 * next simulation actually uses, which is why the database is part of the
 * system's behaviour rather than a side feature.
 */
public class RidesPanel extends JPanel implements Refreshable {

    private final MainFrame frame;

    private final RideTableModel model = new RideTableModel();
    private final JTable table = new JTable(model);
    private final JLabel hintLabel = Theme.muted(" ");

    public RidesPanel(MainFrame frame) {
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

        JLabel title = Theme.heading("Rides");
        title.setAlignmentX(LEFT_ALIGNMENT);
        JLabel subtitle = Theme.muted(
                "Capacity, ride duration and height limits are stored in Derby and used by the simulator.");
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
        header.add(Theme.subheading("Park rides"));
        hintLabel.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 10, 0, 0));
        header.add(hintLabel);

        Theme.styleTable(table);
        Theme.setColumnWidths(table, 180, 120, 100, 100, 110, 95, 130);
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent event) {
                if (event.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    editSelected();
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

        FlatButton add = new FlatButton("Add ride", FlatButton.Kind.PRIMARY);
        add.addActionListener(event -> openDialog(null));

        FlatButton edit = new FlatButton("Edit ride", FlatButton.Kind.SECONDARY);
        edit.addActionListener(event -> editSelected());

        FlatButton delete = new FlatButton("Delete ride", FlatButton.Kind.DANGER);
        delete.addActionListener(event -> deleteSelected());

        FlatButton refresh = new FlatButton("Refresh", FlatButton.Kind.SECONDARY);
        refresh.addActionListener(event -> onShow());

        controls.add(add);
        controls.add(edit);
        controls.add(delete);
        controls.add(refresh);
        return controls;
    }

    private void openDialog(RideDefinition existing) {
        RideDialog dialog = new RideDialog(javax.swing.SwingUtilities.getWindowAncestor(this),
                frame.getService().getParkService(), existing);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            onShow();
        }
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            Dialogs.info(this, "Edit ride", "Select a ride in the table first.");
            return;
        }
        openDialog(model.getRide(table.convertRowIndexToModel(row)));
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            Dialogs.info(this, "Delete ride", "Select a ride in the table first.");
            return;
        }
        RideDefinition ride = model.getRide(table.convertRowIndexToModel(row));
        if (!Dialogs.confirm(this, "Delete ride",
                "Delete \"" + ride.getName() + "\"? Runs that already used it keep their results.")) {
            return;
        }
        try {
            frame.getService().getParkService().deleteRide(ride.getRideId());
            onShow();
        } catch (RuntimeException e) {
            Dialogs.error(this, "Delete ride", e.getMessage());
        }
    }

    @Override
    public void onShow() {
        List<RideDefinition> rides = frame.getService().getParkService().listRides();
        model.setRides(rides);
        long closed = rides.stream().filter(ride -> !ride.isOpen()).count();
        long limited = rides.stream().filter(ride -> ride.isOpen() && !ride.isOpenAllDay()).count();
        hintLabel.setText(rides.size() + " rides"
                + (closed == 0 ? "" : ", " + closed + " closed today")
                + (limited == 0 ? "" : ", " + limited + " with limited hours"));
        frame.refreshStatus();
    }

    private static class RideTableModel extends AbstractTableModel {

        private static final String[] COLUMNS = {
                "Ride", "Type", "Capacity", "Duration", "Min height", "Fast lane", "Hours"};

        private final List<RideDefinition> rides = new ArrayList<>();

        void setRides(List<RideDefinition> rides) {
            this.rides.clear();
            this.rides.addAll(rides);
            fireTableDataChanged();
        }

        RideDefinition getRide(int row) {
            return rides.get(row);
        }

        @Override
        public int getRowCount() {
            return rides.size();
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
            return columnIndex == 2 ? Integer.class : String.class;
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            RideDefinition ride = rides.get(rowIndex);
            switch (columnIndex) {
                case 1:
                    return RideDefinition.THRILL.equals(ride.getType())
                            ? "Thrill ride" : "Family ride";
                case 2:
                    return ride.getCapacity();
                case 3:
                    return ride.getDwellMin() + " min";
                case 4:
                    return ride.getMinHeightCm() == 0
                            ? "none" : ride.getMinHeightCm() + " cm";
                case 5:
                    return ride.isPremium() ? "yes" : "no";
                case 6:
                    if (!ride.isOpen()) {
                        return "Closed today";
                    }
                    if (ride.isOpenAllDay()) {
                        return "All day";
                    }
                    return ride.getOpenMinute() + "-" + ride.getCloseMinute() + " min";
                default:
                    return ride.getName();
            }
        }
    }
}
