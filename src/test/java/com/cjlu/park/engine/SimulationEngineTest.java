package com.cjlu.park.engine;

import com.cjlu.park.domain.DoneState;
import com.cjlu.park.domain.FamilyRide;
import com.cjlu.park.domain.Ride;
import com.cjlu.park.domain.ThrillRide;
import com.cjlu.park.domain.Visitor;
import com.cjlu.park.persist.RunRecord;
import com.cjlu.park.policy.FifoPolicy;
import com.cjlu.park.policy.MinHeightRule;
import com.cjlu.park.policy.RideOpenRule;
import com.cjlu.park.policy.TicketValidityRule;
import com.cjlu.park.policy.UniformArrival;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** FR-5 / FR-6: the engine drives a deterministic, complete park day. */
public class SimulationEngineTest {

    private Park park() {
        Park park = new Park("Test Park");
        park.addRide(new ThrillRide("Coaster", 20, 3, 140, false));
        park.addRide(new FamilyRide("Carousel", 10, 4, 0));
        park.addRule(new MinHeightRule());
        park.addRule(new RideOpenRule());
        park.addRule(new TicketValidityRule());
        return park;
    }

    private SimulationEngine engine(int closeMinute, int rate, long seed) {
        RunConfig config = new RunConfig("Test Park", 0, closeMinute, rate, seed);
        return new SimulationEngine(park(), config, new UniformArrival(), new FifoPolicy());
    }

    /**
     * The GUI keeps one policy object per configured run; the engine must clear
     * its counters so a second day with the same object starts fresh.
     */
    @Test
    public void theSamePolicyObjectCanBeReusedForASecondRun() {
        RunConfig config = new RunConfig("Test Park", 0, 120, 10, 99L);
        com.cjlu.park.policy.FastPassRatioPolicy policy =
                new com.cjlu.park.policy.FastPassRatioPolicy(1);

        RunRecord first = new SimulationEngine(park(), config, new UniformArrival(), policy).runDay();
        RunRecord second = new SimulationEngine(park(), config, new UniformArrival(), policy).runDay();

        assertEquals(first.getStats().get("arrivals"), second.getStats().get("arrivals"), 0.001);
        assertEquals(first.getStats().get("averageWait"), second.getStats().get("averageWait"), 0.001);
        assertEquals(first.getStats().get("ridesCompleted"),
                second.getStats().get("ridesCompleted"), 0.001);
    }

    @Test
    public void theSameSeedReproducesTheSameRun() {
        RunConfig config = new RunConfig("Test Park", 0, 120, 10, 99L);

        RunRecord first = new SimulationEngine(park(), config, new UniformArrival(),
                new FifoPolicy()).runDay();
        RunRecord second = new SimulationEngine(park(), config, new UniformArrival(),
                new FifoPolicy()).runDay();

        assertEquals(first.getStats().get("arrivals"),
                second.getStats().get("arrivals"), 0.001);
        assertEquals(first.getStats().get("averageWait"),
                second.getStats().get("averageWait"), 0.001);
        assertEquals(first.getStats().get("ridesCompleted"),
                second.getStats().get("ridesCompleted"), 0.001);
    }

    @Test
    public void guestsArriveAndAreCarried() {
        RunRecord record = engine(180, 12, 7L).runDay();

        assertTrue("nobody arrived", record.getStats().get("arrivals") > 0);
        assertTrue("nobody rode anything", record.getStats().get("ridesCompleted") > 0);
        assertTrue("waiting time cannot be negative", record.getStats().get("averageWait") >= 0);
    }

    @Test
    public void theRunStopsAtTheClosingMinute() {
        SimulationEngine engine = engine(60, 5, 3L);
        engine.runDay();

        assertEquals(60, engine.getClock().now());
        assertTrue(engine.isDayFinished());
    }

    @Test
    public void everyGuestHasLeftTheParkWhenTheDayEnds() {
        SimulationEngine engine = engine(120, 15, 21L);
        engine.runDay();

        assertTrue("no guests were generated at all", !engine.getVisitors().isEmpty());
        for (Visitor visitor : engine.getVisitors()) {
            assertTrue("guest " + visitor.getId() + " is still in the park",
                    visitor.getState() instanceof DoneState);
        }
    }

    @Test
    public void aClosedRideCarriesNobody() {
        Park park = park();
        for (Ride ride : park.getRides()) {
            ride.setAvailableToday(false);
        }
        RunConfig config = new RunConfig("Test Park", 0, 120, 12, 5L);
        RunRecord record = new SimulationEngine(park, config, new UniformArrival(),
                new FifoPolicy()).runDay();

        assertEquals(0.0, record.getStats().get("ridesCompleted"), 0.001);
    }

    @Test
    public void guestsGoHomeOnceTheirPlanIsComplete() {
        SimulationEngine engine = engine(600, 8, 42L);
        engine.runDay();

        int completed = 0;
        for (Visitor visitor : engine.getVisitors()) {
            if (visitor.hasCompletedPlan()) {
                completed++;
            }
        }
        assertTrue("some guests should complete the plan they arrived with", completed > 0);
    }

    @Test
    public void aRunCanBeAdvancedInSteps() {
        SimulationEngine engine = engine(600, 12, 11L);

        engine.step(30);
        assertEquals(30, engine.getClock().now());

        engine.step(70);
        assertEquals(100, engine.getClock().now());
    }
}
