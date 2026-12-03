package com.cjlu.park.observe;

import com.cjlu.park.domain.Ride;
import com.cjlu.park.domain.Visitor;
import com.cjlu.park.engine.Park;
import com.cjlu.park.engine.RunConfig;
import com.cjlu.park.model.RideStats;
import com.cjlu.park.model.TimeBucket;
import com.cjlu.park.persist.RunRecord;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Aggregates the metrics reported by the engine, both for the whole park and for
 * each ride. The per-ride figures are what the dashboard and the stored run
 * results are built from.
 */
public class StatsCollector implements SimulationObserver {

    private final Park park;
    private final RunConfig config;
    private final Map<String, List<Integer>> waitSamplesByRide = new LinkedHashMap<>();
    private final Map<String, Integer> throughput = new LinkedHashMap<>();
    private final Map<String, RideStats> perRide = new LinkedHashMap<>();
    private final List<Visitor> arrived = new ArrayList<>();
    private final Map<Integer, TimeBucket> buckets = new TreeMap<>();
    private int arrivals;
    private long totalWait;
    private int currentMinute;

    public StatsCollector(Park park, RunConfig config) {
        this.park = park;
        this.config = config;
        for (Ride ride : park.getRides()) {
            perRide.put(ride.getName(), new RideStats(ride.getName()));
        }
    }

    @Override
    public void onMinuteStarted(int minute) {
        this.currentMinute = minute;
    }

    @Override
    public void onVisitorArrived(Visitor visitor) {
        arrivals++;
        arrived.add(visitor);
        bucketFor(visitor.getArrivalMinute()).recordArrival();
    }

    @Override
    public void onBatchLoaded(Ride ride, List<Visitor> batch) {
        throughput.merge(ride.getName(), batch.size(), Integer::sum);
        RideStats stats = perRide.get(ride.getName());
        if (stats != null) {
            stats.recordBoarded(batch.size());
        }
        bucketFor(currentMinute).recordBoarded(batch.size());
        // Kept up to date while the day runs, so the live screen does not show
        // 0% until the closing minute.
        applyUtilisation();
    }

    @Override
    public void onVisitorLeftQueue(Visitor visitor, int waitedMin) {
        recordGlobalWait(waitedMin);
    }

    @Override
    public void onVisitorBoarded(Ride ride, Visitor visitor, int waitedMin) {
        recordGlobalWait(waitedMin);
        RideStats stats = perRide.get(ride.getName());
        if (stats != null) {
            stats.recordWait(waitedMin);
        }
        bucketFor(currentMinute).recordWait(waitedMin);
    }

    @Override
    public void onVisitorAbandoned(Ride ride, Visitor visitor, int waitedMin) {
        recordGlobalWait(waitedMin);
        RideStats stats = perRide.get(ride.getName());
        if (stats != null) {
            stats.recordAbandoned(waitedMin);
        }
        bucketFor(currentMinute).recordAbandoned(waitedMin);
    }

    /** Bucket for a minute of the day, created on first use. */
    private TimeBucket bucketFor(int minute) {
        int index = Math.max(0, (minute - config.getOpenMinute()) / TimeBucket.MINUTES);
        return buckets.computeIfAbsent(index, TimeBucket::new);
    }

    /** Slices recorded so far, in order; used by the live chart. */
    public java.util.List<TimeBucket> getBuckets() {
        return new ArrayList<>(buckets.values());
    }

    private void recordGlobalWait(int waitedMin) {
        waitSamplesByRide.computeIfAbsent("all", key -> new ArrayList<>()).add(waitedMin);
        totalWait += Math.max(0, waitedMin);
    }

    @Override
    public void onRunFinished(RunRecord record) {
        record.getStats().put("arrivals", (double) arrivals);
        record.getStats().put("averageWait", averageWait());
        record.getStats().put("maxWait", (double) maxWait());
        record.getStats().put("ridesCompleted", (double) totalRides());
        record.getStats().put("leftWithoutRiding", (double) countWithoutRide());
        for (Map.Entry<String, Integer> entry : throughput.entrySet()) {
            record.getStats().put("throughput." + entry.getKey(), (double) entry.getValue());
        }
        applyUtilisation();
        record.getRideStats().putAll(perRide);
        fillIntervals(record);
    }

    /**
     * Utilisation is the share of the seats a ride could have offered while it
     * was actually running that were used. A ride with a two-hour maintenance
     * window is judged on those two hours only, not on the whole day, otherwise
     * a scheduled closure would look like lost demand.
     */
    private void applyUtilisation() {
        for (Ride ride : park.getRides()) {
            RideStats stats = perRide.get(ride.getName());
            if (stats == null) {
                continue;
            }
            int openMinutes = openMinutesOf(ride);
            if (openMinutes <= 0) {
                stats.setUtilisation(0);
                continue;
            }
            int departures = Math.max(1, openMinutes / ride.getDwellMin());
            int seatsOffered = ride.getCapacity() * departures;
            // Both operands are integers, so the division has to be forced to
            // floating point; otherwise every ride shorter than a full house
            // reports a utilisation of zero.
            double used = seatsOffered == 0 ? 0 : stats.getBoarded() / (double) seatsOffered;
            stats.setUtilisation(Math.min(1.0, used));
        }
    }

    /**
     * Pads the recorded slices to the full length of the day, so a quiet hour
     * still appears on the chart instead of vanishing.
     */
    private void fillIntervals(RunRecord record) {
        int total = Math.max(1,
                (int) Math.ceil(config.getDayLength() / (double) TimeBucket.MINUTES));
        for (int i = 0; i < total; i++) {
            record.getIntervals().add(buckets.getOrDefault(i, new TimeBucket(i)));
        }
    }

    /** Minutes the ride is scheduled to run inside the simulated day. */
    private int openMinutesOf(Ride ride) {
        if (!ride.isAvailableToday()) {
            return 0;
        }
        int dayLength = config.getDayLength();
        int from = Math.max(0, Math.min(dayLength, ride.getOpenMinute()));
        int to = Math.max(0, Math.min(dayLength, ride.getCloseMinute()));
        return Math.max(0, to - from);
    }

    public int getArrivals() {
        return arrivals;
    }

    /** Guests that were in the park for the whole day but never rode anything. */
    public int countWithoutRide() {
        int count = 0;
        for (Visitor visitor : arrived) {
            if (visitor.getRidesTaken() == 0) {
                count++;
            }
        }
        return count;
    }

    /** Mean waiting time over every recorded sample, or 0 when there are none. */
    public double averageWait() {
        List<Integer> samples = waitSamplesByRide.get("all");
        if (samples == null || samples.isEmpty()) {
            return 0.0;
        }
        return totalWait / (double) samples.size();
    }

    /** Longest wait recorded during the run. */
    public int maxWait() {
        List<Integer> samples = waitSamplesByRide.get("all");
        if (samples == null || samples.isEmpty()) {
            return 0;
        }
        int max = 0;
        for (int value : samples) {
            max = Math.max(max, value);
        }
        return max;
    }

    /** Total number of guests that boarded, keyed by ride name. */
    public Map<String, Integer> getThroughput() {
        return throughput;
    }

    /** Live per-ride figures, used by the run screen while the day is simulated. */
    public Map<String, RideStats> getPerRide() {
        return Collections.unmodifiableMap(perRide);
    }

    private long totalRides() {
        long total = 0;
        for (int value : throughput.values()) {
            total += value;
        }
        return total;
    }

    public Map<String, Double> report() {
        Map<String, Double> out = new LinkedHashMap<>();
        out.put("arrivals", (double) arrivals);
        out.put("averageWait", averageWait());
        out.put("maxWait", (double) maxWait());
        out.put("ridesCompleted", (double) totalRides());
        return out;
    }
}
