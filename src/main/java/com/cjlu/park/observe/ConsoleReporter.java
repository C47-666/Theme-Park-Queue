package com.cjlu.park.observe;

import com.cjlu.park.domain.Ride;
import com.cjlu.park.domain.Visitor;
import com.cjlu.park.persist.RunRecord;

import java.util.List;
import java.util.Map;

/** Prints progress messages and the end-of-run report for a human reader. */
public class ConsoleReporter implements SimulationObserver {

    private static final String RULE = "---------------------------------------------------------";

    private final boolean verbose;

    public ConsoleReporter(boolean verbose) {
        this.verbose = verbose;
    }

    @Override
    public void onVisitorArrived(Visitor visitor) {
        if (verbose) {
            System.out.println("  + " + visitor + " arrived");
        }
    }

    @Override
    public void onBatchLoaded(Ride ride, List<Visitor> batch) {
        if (verbose) {
            System.out.println("  > " + ride.getName() + " dispatched " + batch.size() + " guests");
        }
    }

    @Override
    public void onVisitorLeftQueue(Visitor visitor, int waitedMin) {
        if (verbose) {
            System.out.println("  - " + visitor + " left a queue after " + waitedMin + " min");
        }
    }

    @Override
    public void onRunFinished(RunRecord record) {
        System.out.println();
        System.out.println("=========================================================");
        System.out.println(" RUN REPORT");
        System.out.println("=========================================================");
        System.out.printf(" %-20s: %s%n", "run id", record.getRunId());
        System.out.printf(" %-20s: %s%n", "queue policy", record.getPolicyName());
        System.out.printf(" %-20s: %s%n", "arrival pattern", record.getArrivalName());
        System.out.printf(" %-20s: %d%n", "random seed", record.getSeed());
        if (record.getConfig() != null) {
            System.out.printf(" %-20s: %d minutes%n", "park opening hours",
                    record.getConfig().getDayLength());
        }
        System.out.println(RULE);
        System.out.println(" Overall");
        for (Map.Entry<String, Double> entry : record.getStats().entrySet()) {
            if (!entry.getKey().startsWith("throughput.")) {
                System.out.printf("   %-18s: %10.2f%n", entry.getKey(), entry.getValue());
            }
        }
        System.out.println(RULE);
        System.out.println(" Guests carried, by ride");
        boolean anyRide = false;
        for (Map.Entry<String, Double> entry : record.getStats().entrySet()) {
            if (entry.getKey().startsWith("throughput.")) {
                anyRide = true;
                System.out.printf("   %-18s: %10.0f%n",
                        entry.getKey().substring("throughput.".length()), entry.getValue());
            }
        }
        if (!anyRide) {
            System.out.println("   (no ride carried any guest)");
        }
        System.out.println("=========================================================");
    }
}
