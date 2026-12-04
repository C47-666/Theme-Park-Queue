package com.cjlu.park.gui;

import com.cjlu.park.model.RunSummary;

import javax.swing.table.AbstractTableModel;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Table model for saved runs. The dashboard shows a few columns and the history
 * screen shows all of them, so the set of columns is passed in rather than fixed
 * in the model.
 */
public class RunTableModel extends AbstractTableModel {

    public enum Column {
        RUN_ID("Run"),
        FINISHED("Finished"),
        POLICY("Queue policy"),
        ARRIVAL("Arrival pattern"),
        ARRIVALS("Guests"),
        AVERAGE_WAIT("Avg wait"),
        MAX_WAIT("Max wait"),
        RIDES("Rides"),
        RIDES_PER_GUEST("Rides/guest"),
        LEFT_WITHOUT("Left without riding");

        private final String title;

        Column(String title) {
            this.title = title;
        }

        public String getTitle() {
            return title;
        }
    }

    private static final DateTimeFormatter FINISHED =
            DateTimeFormatter.ofPattern("dd MMM HH:mm", Locale.ENGLISH);

    private final Column[] columns;
    private List<RunSummary> runs = new ArrayList<>();

    public RunTableModel(Column... columns) {
        this.columns = columns;
    }

    public void setRuns(List<RunSummary> runs) {
        this.runs = new ArrayList<>(runs);
        fireTableDataChanged();
    }

    public RunSummary getRun(int rowIndex) {
        return runs.get(rowIndex);
    }

    public boolean isEmpty() {
        return runs.isEmpty();
    }

    @Override
    public int getRowCount() {
        return runs.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int column) {
        return columns[column].getTitle();
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        switch (columns[columnIndex]) {
            case ARRIVALS:
            case MAX_WAIT:
            case RIDES:
            case LEFT_WITHOUT:
                return Integer.class;
            case AVERAGE_WAIT:
            case RIDES_PER_GUEST:
                return Double.class;
            default:
                return String.class;
        }
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        RunSummary run = runs.get(rowIndex);
        switch (columns[columnIndex]) {
            case FINISHED:
                return run.getFinishedAt() == null ? "-" : FINISHED.format(run.getFinishedAt());
            case POLICY:
                return run.getPolicyName();
            case ARRIVAL:
                return run.getArrivalName();
            case ARRIVALS:
                return run.getArrivals();
            case AVERAGE_WAIT:
                return run.getAverageWait();
            case MAX_WAIT:
                return run.getMaxWait();
            case RIDES:
                return run.getRidesCompleted();
            case RIDES_PER_GUEST:
                return run.getRidesPerVisitor();
            case LEFT_WITHOUT:
                return run.getLeftWithoutRiding();
            default:
                return run.getRunId();
        }
    }
}
