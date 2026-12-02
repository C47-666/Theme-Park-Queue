package com.cjlu.park.persist;

import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/**
 * Renders saved runs side by side so that an operations planner can judge which
 * queue policy performs better (FR-19).
 */
public class RunComparator {

    private static final String RULE =
            "-------------------------------------------------------------------------------";

    /** @return a fixed-width table, one column per run and one row per metric. */
    public String compare(List<RunRecord> records) {
        if (records == null || records.isEmpty()) {
            return "No saved runs to compare. Run a simulation and save it first.";
        }

        StringBuilder text = new StringBuilder();
        text.append(RULE).append(System.lineSeparator());
        text.append(" Comparison of ").append(records.size()).append(" saved runs")
                .append(System.lineSeparator());
        text.append(RULE).append(System.lineSeparator());

        try {
            text.append(String.format("%-24s", "Metric"));
            for (RunRecord record : records) {
                text.append(String.format("| %-20s", record.getRunId()));
            }
            text.append(System.lineSeparator());

            text.append(String.format("%-24s", "Queue policy"));
            for (RunRecord record : records) {
                text.append(String.format("| %-20s", record.getPolicyName()));
            }
            text.append(System.lineSeparator());

            text.append(String.format("%-24s", "Arrival pattern"));
            for (RunRecord record : records) {
                text.append(String.format("| %-20s", record.getArrivalName()));
            }
            text.append(System.lineSeparator());

            text.append(String.format("%-24s", "Seed"));
            for (RunRecord record : records) {
                text.append(String.format("| %-20d", record.getSeed()));
            }
            text.append(System.lineSeparator());

            text.append(RULE).append(System.lineSeparator());

            for (String metric : allMetrics(records)) {
                text.append(String.format("%-24s", metric));
                for (RunRecord record : records) {
                    Double value = record.getStats().get(metric);
                    text.append(String.format("| %-20s",
                            value == null ? "-" : String.format("%.2f", value)));
                }
                text.append(System.lineSeparator());
            }
            text.append(RULE).append(System.lineSeparator());
        } catch (java.util.MissingFormatArgumentException e) {
            // Defensive: a malformed format string must never crash the console.
            return "Could not render the comparison table: " + e.getMessage();
        }
        return text.toString();
    }

    private TreeSet<String> allMetrics(List<RunRecord> records) {
        TreeSet<String> metrics = new TreeSet<>();
        for (RunRecord record : records) {
            metrics.addAll(record.getStats().keySet());
        }
        return metrics;
    }

    /** Convenience used by the console interface. */
    public String compareAll(RunRepository repository) {
        return compare(repository.findAll());
    }

    /** Convenience used by the console interface for a subset of ids. */
    public String compareIds(RunRepository repository, List<String> runIds) {
        List<RunRecord> selected = new java.util.ArrayList<>();
        for (String id : runIds) {
            RunRecord record = repository.findById(id);
            if (record != null) {
                selected.add(record);
            }
        }
        return compare(selected);
    }

    /** Exposed for tests. */
    public static String metricNames(List<RunRecord> records) {
        TreeSet<String> metrics = new TreeSet<>();
        for (RunRecord record : records) {
            for (Map.Entry<String, Double> entry : record.getStats().entrySet()) {
                metrics.add(entry.getKey());
            }
        }
        return String.join(",", metrics);
    }
}
