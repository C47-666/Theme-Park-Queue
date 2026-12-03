package com.cjlu.park.model;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** The hourly series is what the dashboard draws, so its maths is tested. */
public class TimeBucketTest {

    @Test
    public void aBucketWithNoSamplesHasNoAverage() {
        assertEquals(0.0, new TimeBucket(3).getAverageWait(), 0.001);
    }

    @Test
    public void theAverageIsTheTotalDividedByTheSamples() {
        TimeBucket bucket = new TimeBucket(1);
        bucket.recordWait(4);
        bucket.recordWait(6);
        bucket.recordAbandoned(8);

        assertEquals(3, bucket.getWaitSamples());
        assertEquals(18, bucket.getTotalWait());
        assertEquals(6.0, bucket.getAverageWait(), 0.001);
        assertEquals(1, bucket.getAbandoned());
    }

    @Test
    public void labelsAndBoundsFollowTheBucketIndex() {
        TimeBucket bucket = new TimeBucket(2);
        assertEquals(120, bucket.getStartMinute());
        assertEquals(180, bucket.getEndMinute());
        assertEquals("2h", bucket.getHourLabel());
    }

    @Test
    public void paddingFillsTheGapsInOrder() {
        List<TimeBucket> recorded = List.of(new TimeBucket(2, 10, 9, 0, 9, 45));

        List<TimeBucket> series = TimeBucket.padTo(recorded, 4);

        assertEquals(4, series.size());
        assertEquals(0, series.get(0).getIndex());
        assertEquals(1, series.get(1).getIndex());
        assertEquals(10, series.get(2).getArrivals());
        assertEquals(3, series.get(3).getIndex());
        assertTrue(series.get(0).isEmpty());
    }
}
