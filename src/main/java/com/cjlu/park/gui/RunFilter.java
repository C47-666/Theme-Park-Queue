package com.cjlu.park.gui;

import com.cjlu.park.model.RunSummary;

import java.util.ArrayList;
import java.util.List;

/**
 * Filter for the history table. Kept as a small object rather than inline
 * conditions in the panel so the matching rule can be unit tested without a
 * display.
 */
public class RunFilter {

    public static final String ALL_POLICIES = "All policies";

    private final String policy;
    private final String text;

    public RunFilter(String policy, String text) {
        this.policy = policy == null ? ALL_POLICIES : policy;
        this.text = text == null ? "" : text.trim().toLowerCase();
    }

    public boolean matches(RunSummary run) {
        if (!ALL_POLICIES.equals(policy) && !policy.equalsIgnoreCase(run.getPolicyName())) {
            return false;
        }
        if (text.isEmpty()) {
            return true;
        }
        return run.getRunId().toLowerCase().contains(text)
                || run.getPolicyName().toLowerCase().contains(text)
                || run.getArrivalName().toLowerCase().contains(text);
    }

    public List<RunSummary> apply(List<RunSummary> runs) {
        List<RunSummary> kept = new ArrayList<>();
        for (RunSummary run : runs) {
            if (matches(run)) {
                kept.add(run);
            }
        }
        return kept;
    }
}
