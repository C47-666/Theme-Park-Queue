package com.cjlu.park.persist;

import com.cjlu.park.engine.RunConfig;
import com.cjlu.park.model.RideStats;
import com.cjlu.park.model.TimeBucket;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The serialisable outcome of one run. */
public class RunRecord {

    private final String runId;
    private final String policyName;
    private final String arrivalName;
    private final long seed;
    private final RunConfig config;
    private final Map<String, Double> stats = new LinkedHashMap<>();
    private final Map<String, RideStats> rideStats = new LinkedHashMap<>();
    private final List<TimeBucket> intervals = new ArrayList<>();
    private LocalDateTime finishedAt = LocalDateTime.now();

    public RunRecord(String runId, String policyName, String arrivalName,
                     long seed, RunConfig config) {
        this.runId = runId;
        this.policyName = policyName;
        this.arrivalName = arrivalName;
        this.seed = seed;
        this.config = config;
    }

    public RunRecord(String runId, String policyName, String arrivalName, long seed,
                     RunConfig config, LocalDateTime finishedAt) {
        this(runId, policyName, arrivalName, seed, config);
        this.finishedAt = finishedAt;
    }

    public String getRunId() {
        return runId;
    }

    public String getPolicyName() {
        return policyName;
    }

    public String getArrivalName() {
        return arrivalName;
    }

    public long getSeed() {
        return seed;
    }

    public RunConfig getConfig() {
        return config;
    }

    public Map<String, Double> getStats() {
        return stats;
    }

    /** Per-ride figures of this run, keyed by ride name. */
    public Map<String, RideStats> getRideStats() {
        return rideStats;
    }

    /** One entry per hour of the simulated day, in order. */
    public List<TimeBucket> getIntervals() {
        return intervals;
    }

    public LocalDateTime getFinishedAt() {
        return finishedAt;
    }

    public void setFinishedAt(LocalDateTime finishedAt) {
        this.finishedAt = finishedAt;
    }

    /** Convenience for reports: one value from the statistics map. */
    public double stat(String key) {
        Double value = stats.get(key);
        return value == null ? 0 : value;
    }

    /** One CSV line, used when a run is exported for a spreadsheet. */
    public String toCsvLine() {
        StringBuilder line = new StringBuilder();
        line.append(runId).append(',').append(policyName).append(',')
            .append(arrivalName).append(',').append(seed);
        for (Map.Entry<String, Double> entry : stats.entrySet()) {
            line.append(',').append(entry.getKey()).append('=')
                .append(String.format("%.2f", entry.getValue()));
        }
        return line.toString();
    }

    @Override
    public String toString() {
        return runId + " policy=" + policyName + " arrival=" + arrivalName
                + " seed=" + seed + " " + stats;
    }
}
