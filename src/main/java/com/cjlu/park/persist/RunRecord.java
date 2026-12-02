package com.cjlu.park.persist;

import com.cjlu.park.engine.RunConfig;

import java.util.LinkedHashMap;
import java.util.Map;

/** The serialisable outcome of one run. */
public class RunRecord {

    private final String runId;
    private final String policyName;
    private final String arrivalName;
    private final long seed;
    private final RunConfig config;
    private final Map<String, Double> stats = new LinkedHashMap<>();

    public RunRecord(String runId, String policyName, String arrivalName,
                     long seed, RunConfig config) {
        this.runId = runId;
        this.policyName = policyName;
        this.arrivalName = arrivalName;
        this.seed = seed;
        this.config = config;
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

    /** One CSV line, used by the file repository. */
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
