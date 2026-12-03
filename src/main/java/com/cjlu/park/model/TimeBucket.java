package com.cjlu.park.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * One slice of the simulated day, normally one hour. The dashboard uses these
 * slices to show when the park was under pressure, which a single daily average
 * hides: a day with a quiet morning and a dreadful afternoon has the same
 * average as a day that was uniformly mediocre.
 */
public class TimeBucket {

    /** Length of one bucket in simulated minutes. */
    public static final int MINUTES = 60;

    private final int index;
    private int arrivals;
    private int boarded;
    private int abandoned;
    private int waitSamples;
    private long totalWait;

    public TimeBucket(int index) {
        this.index = index;
    }

    public TimeBucket(int index, int arrivals, int boarded, int abandoned,
                      int waitSamples, long totalWait) {
        this.index = index;
        this.arrivals = arrivals;
        this.boarded = boarded;
        this.abandoned = abandoned;
        this.waitSamples = waitSamples;
        this.totalWait = totalWait;
    }

    public void recordArrival() {
        arrivals++;
    }

    public void recordBoarded(int guests) {
        boarded += guests;
    }

    public void recordWait(int minutes) {
        waitSamples++;
        totalWait += Math.max(0, minutes);
    }

    public void recordAbandoned(int minutes) {
        recordWait(minutes);
        abandoned++;
    }

    public int getIndex() {
        return index;
    }

    public int getStartMinute() {
        return index * MINUTES;
    }

    public int getEndMinute() {
        return (index + 1) * MINUTES;
    }

    /** Short label for the axis, for example {@code 2h}. */
    public String getHourLabel() {
        return index + "h";
    }

    public int getArrivals() {
        return arrivals;
    }

    public int getBoarded() {
        return boarded;
    }

    public int getAbandoned() {
        return abandoned;
    }

    public int getWaitSamples() {
        return waitSamples;
    }

    public long getTotalWait() {
        return totalWait;
    }

    /** Mean waiting time inside this slice, or 0 when nobody queued. */
    public double getAverageWait() {
        if (waitSamples == 0) {
            return 0;
        }
        return totalWait / (double) waitSamples;
    }

    /**
     * Stretches a recorded series to the whole day, inserting empty slices for
     * hours that have not happened yet or produced no figures.
     */
    public static List<TimeBucket> padTo(List<TimeBucket> recorded, int total) {
        Map<Integer, TimeBucket> byIndex = new HashMap<>();
        for (TimeBucket bucket : recorded) {
            byIndex.put(bucket.getIndex(), bucket);
        }
        List<TimeBucket> series = new ArrayList<>();
        for (int i = 0; i < total; i++) {
            series.add(byIndex.getOrDefault(i, new TimeBucket(i)));
        }
        return series;
    }

    public boolean isEmpty() {
        return arrivals == 0 && boarded == 0 && waitSamples == 0;
    }

    @Override
    public String toString() {
        return getHourLabel() + " arrivals=" + arrivals + " boarded=" + boarded
                + " avgWait=" + String.format("%.1f", getAverageWait());
    }
}
