package com.cjlu.park.gui;

import com.cjlu.park.model.RunSummary;
import org.junit.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** The history filter is a plain object, so its matching rules can be tested. */
public class RunFilterTest {

    private RunSummary run(String id, String policy, String arrival) {
        return new RunSummary(id, "CJLU Theme Park", policy, arrival, 1L, 0, 600, 8,
                LocalDateTime.of(2026, 12, 1, 18, 0), 100, 9.0, 30, 250, 5);
    }

    private List<RunSummary> sample() {
        return List.of(
                run("R1201-100000-01", "First come, first served", "Uniform"),
                run("R1201-110000-02", "VIP first", "Poisson"),
                run("R1201-120000-03", "FastPass ratio (2:1)", "Uniform"));
    }

    @Test
    public void theDefaultFilterKeepsEveryRun() {
        List<RunSummary> kept = new RunFilter(RunFilter.ALL_POLICIES, "").apply(sample());
        assertEquals(3, kept.size());
    }

    @Test
    public void thePolicyFilterKeepsOnePolicy() {
        List<RunSummary> kept = new RunFilter("VIP first", "").apply(sample());
        assertEquals(1, kept.size());
        assertEquals("R1201-110000-02", kept.get(0).getRunId());
    }

    @Test
    public void theSearchMatchesTheRunIdIgnoringCase() {
        List<RunSummary> kept = new RunFilter(RunFilter.ALL_POLICIES, "r1201-1200")
                .apply(sample());
        assertEquals(1, kept.size());
    }

    @Test
    public void theSearchMatchesTheArrivalPattern() {
        List<RunSummary> kept = new RunFilter(RunFilter.ALL_POLICIES, "poisson").apply(sample());
        assertEquals(1, kept.size());
        assertEquals("VIP first", kept.get(0).getPolicyName());
    }

    @Test
    public void aSearchWithNoMatchReturnsNothing() {
        assertTrue(new RunFilter(RunFilter.ALL_POLICIES, "not-a-run").apply(sample()).isEmpty());
        assertFalse(new RunFilter("VIP first", "poisson").apply(sample()).isEmpty());
    }
}
