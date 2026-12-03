package com.cjlu.park.engine;

import com.cjlu.park.domain.FamilyRide;
import com.cjlu.park.model.TimeBucket;
import com.cjlu.park.persist.RunRecord;
import com.cjlu.park.policy.FifoPolicy;
import com.cjlu.park.policy.MinHeightRule;
import com.cjlu.park.policy.RideOpenRule;
import com.cjlu.park.policy.TicketValidityRule;
import com.cjlu.park.policy.UniformArrival;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** The hourly series must add up to the daily figures it is derived from. */
public class HourlyMetricsTest {

    private Park park() {
        Park park = new Park("Test Park");
        park.addRide(new FamilyRide("Carousel", 20, 4, 0));
        park.addRule(new MinHeightRule());
        park.addRule(new RideOpenRule());
        park.addRule(new TicketValidityRule());
        return park;
    }

    @Test
    public void aThreeHourDayProducesThreeSlicesThatAddUp() {
        RunConfig config = new RunConfig("Test Park", 0, 180, 6, 31L);
        SimulationEngine engine = new SimulationEngine(park(), config,
                new UniformArrival(), new FifoPolicy());

        RunRecord record = engine.runDay();

        assertEquals(3, record.getIntervals().size());
        int arrivals = 0;
        int boarded = 0;
        long waitTotal = 0;
        int waitSamples = 0;
        for (TimeBucket bucket : record.getIntervals()) {
            arrivals += bucket.getArrivals();
            boarded += bucket.getBoarded();
            waitTotal += bucket.getTotalWait();
            waitSamples += bucket.getWaitSamples();
        }
        assertEquals((int) record.stat("arrivals"), arrivals);
        assertEquals((int) record.stat("ridesCompleted"), boarded);
        assertTrue("the slices should contain waiting samples", waitSamples > 0);
        assertEquals(record.stat("averageWait"), waitTotal / (double) waitSamples, 0.001);
    }

    @Test
    public void aShortDayStillProducesOneSlice() {
        RunConfig config = new RunConfig("Test Park", 0, 45, 3, 32L);
        RunRecord record = new SimulationEngine(park(), config,
                new UniformArrival(), new FifoPolicy()).runDay();

        assertEquals(1, record.getIntervals().size());
    }
}
