package com.cjlu.park.model;

/**
 * Aggregated figures for one ride within one run. Instances are filled by the
 * statistics collector while the day is simulated and then stored in the
 * {@code ride_results} table, so one object can be used for the live view, the
 * result screen and the database without conversion.
 */
public class RideStats {

    private final String rideName;
    private int boarded;
    private int abandoned;
    private int samples;
    private long totalWait;
    private int maxWait;
    private double utilisation;

    public RideStats(String rideName) {
        this.rideName = rideName;
    }

    public RideStats(String rideName, int boarded, int abandoned, int samples,
                     long totalWait, int maxWait, double utilisation) {
        this.rideName = rideName;
        this.boarded = boarded;
        this.abandoned = abandoned;
        this.samples = samples;
        this.totalWait = totalWait;
        this.maxWait = maxWait;
        this.utilisation = utilisation;
    }

    public void recordBoarded(int guests) {
        boarded += guests;
    }

    public void recordWait(int minutes) {
        samples++;
        totalWait += Math.max(0, minutes);
        maxWait = Math.max(maxWait, Math.max(0, minutes));
    }

    /** A guest that left the queue counts towards waiting time as well. */
    public void recordAbandoned(int minutes) {
        recordWait(minutes);
        abandoned++;
    }

    public void setUtilisation(double utilisation) {
        this.utilisation = utilisation;
    }

    public String getRideName() {
        return rideName;
    }

    public int getBoarded() {
        return boarded;
    }

    public int getAbandoned() {
        return abandoned;
    }

    public int getSamples() {
        return samples;
    }

    public long getTotalWait() {
        return totalWait;
    }

    public int getMaxWait() {
        return maxWait;
    }

    public double getUtilisation() {
        return utilisation;
    }

    /** Mean waiting time in minutes, or 0 when nobody queued. */
    public double getAverageWait() {
        if (samples == 0) {
            return 0;
        }
        return totalWait / (double) samples;
    }

    @Override
    public String toString() {
        return rideName + " boarded=" + boarded + " avgWait=" + getAverageWait();
    }
}
