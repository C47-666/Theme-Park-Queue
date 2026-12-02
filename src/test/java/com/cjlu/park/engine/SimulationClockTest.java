package com.cjlu.park.engine;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

/** FR-5: the clock is the only source of simulated time. */
public class SimulationClockTest {

    @Test
    public void clockStartsAtTheGivenMinute() {
        assertEquals(0, new SimulationClock(0).now());
        assertEquals(540, new SimulationClock(540).now());
    }

    @Test
    public void advancingMovesForwardOnly() {
        SimulationClock clock = new SimulationClock(0);
        clock.advance(30);
        assertEquals(30, clock.now());
    }

    @Test(expected = IllegalArgumentException.class)
    public void clockRefusesToMoveBackwards() {
        new SimulationClock(10).advance(-1);
    }
}
