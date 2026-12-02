package com.cjlu.park.policy;

import com.cjlu.park.domain.FamilyRide;
import com.cjlu.park.domain.FastPassTicket;
import com.cjlu.park.domain.Ride;
import com.cjlu.park.domain.StandardTicket;
import com.cjlu.park.domain.Visitor;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/** FR-9: the fast-lane ratio must be honoured without starving the regular queue. */
public class FastPassRatioPolicyTest {

    private Ride ride() {
        return new FamilyRide("Ride", 1, 1, 0);
    }

    private Visitor guest(int id, boolean fastLane) {
        return new Visitor(id, 150, 0, 999,
                fastLane ? new FastPassTicket(0, 9999) : new StandardTicket());
    }

    /** Pulls the next `count` boarders out of the queue in policy order. */
    private List<Visitor> drain(Ride ride, QueuePolicy policy, int count) {
        List<Visitor> order = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Visitor next = policy.selectNext(ride);
            if (next == null) {
                break;
            }
            order.add(next);
            ride.getQueue().remove(next);
        }
        return order;
    }

    @Test
    public void admissionsAlternateAccordingToOneToOne() {
        Ride ride = ride();
        for (int i = 1; i <= 3; i++) {
            ride.enqueue(guest(100 + i, true));
            ride.enqueue(guest(i, false));
        }

        List<Visitor> order = drain(ride, new FastPassRatioPolicy(1), 6);

        assertEquals(6, order.size());
        for (int i = 0; i < order.size(); i++) {
            boolean expectedFast = i % 2 == 0;
            assertEquals("position " + i,
                    expectedFast, order.get(i).getTicket().canUseFastLane());
        }
    }

    @Test
    public void theRegularQueueIsNeverStarved() {
        Ride ride = ride();
        for (int i = 1; i <= 4; i++) {
            ride.enqueue(guest(i, false));
        }

        List<Visitor> order = drain(ride, new FastPassRatioPolicy(3), 4);

        assertEquals("the regular queue must still be served", 4, order.size());
        for (Visitor visitor : order) {
            assertTrue(!visitor.getTicket().canUseFastLane());
        }
    }

    @Test
    public void anEmptyLaneFallsBackToTheOtherOne() {
        Ride ride = ride();
        ride.enqueue(guest(1, true));

        List<Visitor> order = drain(ride, new FastPassRatioPolicy(2), 1);

        assertEquals(1, order.size());
        assertNotNull(order.get(0));
        assertTrue(order.get(0).getTicket().canUseFastLane());
    }

    @Test
    public void theRatioIsReportedInThePolicyName() {
        assertEquals("FastPassRatio(4:1)", new FastPassRatioPolicy(4).name());
    }

    @Test(expected = IllegalArgumentException.class)
    public void theRatioMustBeAtLeastOne() {
        new FastPassRatioPolicy(0);
    }
}
