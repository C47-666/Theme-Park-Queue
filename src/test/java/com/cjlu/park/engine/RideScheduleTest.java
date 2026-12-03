package com.cjlu.park.engine;

import com.cjlu.park.domain.FamilyRide;
import com.cjlu.park.domain.Ride;
import com.cjlu.park.domain.Visitor;
import com.cjlu.park.model.RideStats;
import com.cjlu.park.observe.SimulationObserver;
import com.cjlu.park.persist.RunRecord;
import com.cjlu.park.policy.FifoPolicy;
import com.cjlu.park.policy.MinHeightRule;
import com.cjlu.park.policy.RideOpenRule;
import com.cjlu.park.policy.TicketValidityRule;
import com.cjlu.park.policy.UniformArrival;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Component 2.3.1: a ride with a maintenance window only carries guests while
 * that window is open, and its utilisation is judged on the open minutes.
 */
public class RideScheduleTest {

    private Park parkWith(Ride ride) {
        Park park = new Park("Test Park");
        park.addRide(ride);
        park.addRule(new MinHeightRule());
        park.addRule(new RideOpenRule());
        park.addRule(new TicketValidityRule());
        return park;
    }

    @Test
    public void aRideOnlyBoardsInsideItsOpeningWindow() {
        Ride ride = new FamilyRide("Maintenance Coaster", 10, 5, 0);
        ride.setSchedule(60, 120);
        Park park = parkWith(ride);
        SimulationEngine engine = new SimulationEngine(park,
                new RunConfig("Test Park", 0, 180, 5, 11L),
                new UniformArrival(), new FifoPolicy());

        List<Integer> boardingMinutes = new ArrayList<>();
        engine.addObserver(new SimulationObserver() {
            @Override
            public void onVisitorArrived(Visitor visitor) {
            }

            @Override
            public void onBatchLoaded(Ride boarded, List<Visitor> batch) {
                boardingMinutes.add(engine.getClock().now());
            }

            @Override
            public void onVisitorLeftQueue(Visitor visitor, int waitedMin) {
            }

            @Override
            public void onRunFinished(RunRecord record) {
            }
        });

        engine.runDay();

        assertTrue("the ride should have carried guests inside its window",
                !boardingMinutes.isEmpty());
        for (int minute : boardingMinutes) {
            assertTrue("boarding at minute " + minute + " is outside 60-120",
                    minute >= 60 && minute < 120);
        }
    }

    @Test
    public void aRideThatIsNotAvailableTodayCarriesNobody() {
        Ride ride = new FamilyRide("Closed Ride", 10, 5, 0);
        ride.setAvailableToday(false);
        Park park = parkWith(ride);
        SimulationEngine engine = new SimulationEngine(park,
                new RunConfig("Test Park", 0, 180, 5, 12L),
                new UniformArrival(), new FifoPolicy());

        RunRecord record = engine.runDay();

        assertEquals(0, record.getRideStats().get("Closed Ride").getBoarded());
        assertEquals(0.0, record.getRideStats().get("Closed Ride").getUtilisation(), 0.001);
    }

    /**
     * The same ride over the same window would report a low utilisation if the
     * denominator still counted the whole day, which is the mistake this test
     * guards against.
     */
    @Test
    public void utilisationUsesTheOpenMinutesOnly() {
        Ride ride = new FamilyRide("Short Day", 10, 5, 0);
        ride.setSchedule(0, 60);
        Park park = parkWith(ride);
        SimulationEngine engine = new SimulationEngine(park,
                new RunConfig("Test Park", 0, 300, 8, 13L),
                new UniformArrival(), new FifoPolicy());

        RunRecord record = engine.runDay();
        RideStats stats = record.getRideStats().get("Short Day");

        assertTrue("guests should have boarded", stats.getBoarded() > 0);
        assertTrue("utilisation must use the 60 open minutes, was " + stats.getUtilisation(),
                stats.getUtilisation() > 0.5);
        assertTrue(stats.getUtilisation() <= 1.0);
    }
}
