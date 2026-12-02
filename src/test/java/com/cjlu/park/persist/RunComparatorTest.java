package com.cjlu.park.persist;

import com.cjlu.park.engine.RunConfig;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.assertTrue;

/** FR-19: saved runs can be compared side by side. */
public class RunComparatorTest {

    private RunRecord record(String id, String policy, double averageWait) {
        RunRecord record = new RunRecord(id, policy, "Uniform", 42L, RunConfig.defaults());
        record.getStats().put("averageWait", averageWait);
        record.getStats().put("arrivals", 500.0);
        return record;
    }

    @Test
    public void eachRunGetsItsOwnColumn() {
        String table = new RunComparator().compare(Arrays.asList(
                record("run-A", "FIFO", 10.0),
                record("run-B", "VipFirst", 22.5)));

        assertTrue(table.contains("run-A"));
        assertTrue(table.contains("run-B"));
        assertTrue(table.contains("FIFO"));
        assertTrue(table.contains("VipFirst"));
        assertTrue(table.contains("10.00"));
        assertTrue(table.contains("22.50"));
    }

    @Test
    public void theMetricRowCoversEveryRecordedStatistic() {
        RunRecord a = record("run-A", "FIFO", 10.0);
        a.getStats().put("maxWait", 65.0);
        RunRecord b = record("run-B", "FIFO", 12.0);

        String table = new RunComparator().compare(Arrays.asList(a, b));

        assertTrue(table.contains("averageWait"));
        assertTrue(table.contains("maxWait"));
        assertTrue("a metric missing from one run must still show a placeholder",
                table.contains("-"));
    }

    @Test
    public void anEmptyHistoryIsExplainedInsteadOfCrashing() {
        String table = new RunComparator().compare(Collections.emptyList());

        assertTrue(table.toLowerCase().contains("no saved runs"));
    }
}
