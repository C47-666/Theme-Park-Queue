package com.cjlu.park.model;

import java.time.LocalDateTime;

/**
 * The summary row shown in the history table. It carries only the columns the
 * list needs, so opening the history screen does not have to load every per-ride
 * result of every run.
 */
public class RunSummary {

    private final String runId;
    private final String parkName;
    private final String policyName;
    private final String arrivalName;
    private final long seed;
    private final int openMinute;
    private final int closeMinute;
    private final int arrivalRate;
    private final LocalDateTime finishedAt;
    private final int arrivals;
    private final double averageWait;
    private final int maxWait;
    private final int ridesCompleted;
    private final int leftWithoutRiding;

    public RunSummary(String runId, String parkName, String policyName, String arrivalName,
                      long seed, int openMinute, int closeMinute, int arrivalRate,
                      LocalDateTime finishedAt, int arrivals, double averageWait, int maxWait,
                      int ridesCompleted, int leftWithoutRiding) {
        this.runId = runId;
        this.parkName = parkName;
        this.policyName = policyName;
        this.arrivalName = arrivalName;
        this.seed = seed;
        this.openMinute = openMinute;
        this.closeMinute = closeMinute;
        this.arrivalRate = arrivalRate;
        this.finishedAt = finishedAt;
        this.arrivals = arrivals;
        this.averageWait = averageWait;
        this.maxWait = maxWait;
        this.ridesCompleted = ridesCompleted;
        this.leftWithoutRiding = leftWithoutRiding;
    }

    public String getRunId() {
        return runId;
    }

    public String getParkName() {
        return parkName;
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

    public int getOpenMinute() {
        return openMinute;
    }

    public int getCloseMinute() {
        return closeMinute;
    }

    public int getArrivalRate() {
        return arrivalRate;
    }

    public LocalDateTime getFinishedAt() {
        return finishedAt;
    }

    public int getArrivals() {
        return arrivals;
    }

    public double getAverageWait() {
        return averageWait;
    }

    public int getMaxWait() {
        return maxWait;
    }

    public int getRidesCompleted() {
        return ridesCompleted;
    }

    public int getLeftWithoutRiding() {
        return leftWithoutRiding;
    }

    /** Average number of rides completed by each arriving guest. */
    public double getRidesPerVisitor() {
        return arrivals == 0 ? 0 : ridesCompleted / (double) arrivals;
    }

    @Override
    public String toString() {
        return runId + " (" + policyName + ")";
    }
}
