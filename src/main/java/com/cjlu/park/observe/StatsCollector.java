package com.cjlu.park.observe;

import com.cjlu.park.domain.Ride;
import com.cjlu.park.domain.Visitor;
import com.cjlu.park.persist.RunRecord;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Aggregates the metrics reported by the engine. */
public class StatsCollector implements SimulationObserver {

    private final Map<String, List<Integer>> waitSamplesByRide = new LinkedHashMap<>();
    private final Map<String, Integer> throughput = new LinkedHashMap<>();
    private final List<Visitor> arrived = new ArrayList<>();
    private int arrivals;
    private long totalWait;

    @Override
    public void onVisitorArrived(Visitor visitor) {
        arrivals++;
        arrived.add(visitor);
    }

    @Override
    public void onBatchLoaded(Ride ride, List<Visitor> batch) {
        throughput.merge(ride.getName(), batch.size(), Integer::sum);
    }

    @Override
    public void onVisitorLeftQueue(Visitor visitor, int waitedMin) {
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
