package com.cjlu.park.policy;

import com.cjlu.park.domain.Ride;
import com.cjlu.park.domain.StandardTicket;
import com.cjlu.park.domain.ThrillRide;
import com.cjlu.park.domain.Visitor;
import com.cjlu.park.domain.VipPass;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

/** FR-9: the selection contract each queue policy must honour. */
public class QueuePolicyTest {

    private Ride ride() {
        return new ThrillRide("Sky Drop", 8, 4, 140, false);
    }

    private Visitor visitor(int id, int height, boolean vip) {
        return new Visitor(id, height, 0, 30, vip ? new VipPass() : new StandardTicket());
    }

    @Test
    public void fifoReturnsTheEarliestArrival() {
        Ride ride = ride();
        Visitor first = visitor(1, 150, false);
        Visitor second = visitor(2, 150, false);
        ride.enqueue(first);
        ride.enqueue(second);

        assertEquals(first, new FifoPolicy().selectNext(ride));
    }

    @Test
    public void vipFirstSkipsShorterQueueMembers() {
        Ride ride = ride();
        Visitor standard = visitor(1, 150, false);
        Visitor vip = visitor(2, 150, true);
        ride.enqueue(standard);
        ride.enqueue(vip);

        assertEquals(vip, new VipFirstPolicy().selectNext(ride));
    }

    @Test
    public void aVisitorTooShortToRideIsNeverSelected() {
        Ride ride = ride();
        ride.enqueue(visitor(1, 120, true));

        assertNull(new FifoPolicy().selectNext(ride));
        assertNull(new VipFirstPolicy().selectNext(ride));
    }
}
