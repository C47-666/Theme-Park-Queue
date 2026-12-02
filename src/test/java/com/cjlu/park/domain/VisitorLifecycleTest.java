package com.cjlu.park.domain;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/** FR-13 / FR-14: the visitor lifecycle is driven by state objects. */
public class VisitorLifecycleTest {

    @Test
    public void aNewGuestStartsOutLookingForARide() {
        Visitor visitor = new Visitor(1, 150, 0, 30, new StandardTicket());
        assertTrue(visitor.getState() instanceof ArrivingState);
    }

    @Test
    public void aGuestGivesUpOnceItsPatienceIsExhausted() {
        Visitor visitor = new Visitor(1, 150, 0, 5, new StandardTicket());
        visitor.markQueued(0);
        visitor.changeState(new QueuingState());

        VisitorState state = visitor.getState();
        for (int minute = 0; minute <= 4; minute++) {
            state = state.tick(visitor, minute);
            assertTrue("still waiting at minute " + minute, state instanceof QueuingState);
        }
        assertTrue(state.tick(visitor, 5) instanceof DoneState);
    }

    @Test
    public void aRidingGuestWaitsForTheRideToFinish() {
        Visitor visitor = new Visitor(1, 150, 0, 30, new StandardTicket());
        visitor.changeState(new RidingState());

        assertSame(visitor.getState(), visitor.getState().tick(visitor, 100));
    }

    @Test
    public void aGuestKnowsWhenItsPlanIsComplete() {
        Visitor visitor = new Visitor(1, 150, 0, 30, new StandardTicket(), 2);
        assertFalse(visitor.hasCompletedPlan());
        visitor.recordRide();
        assertFalse("one ride out of two is not a finished visit", visitor.hasCompletedPlan());
        visitor.recordRide();
        assertTrue(visitor.hasCompletedPlan());
    }

    @Test
    public void waitedSoFarCountsFromTheQueueJoinMinute() {
        Visitor visitor = new Visitor(1, 150, 0, 30, new StandardTicket());
        visitor.markQueued(120);

        assertTrue(0 == visitor.waitedSoFar(120));
        assertTrue(15 == visitor.waitedSoFar(135));
    }
}
