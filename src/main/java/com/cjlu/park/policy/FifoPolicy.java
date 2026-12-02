package com.cjlu.park.policy;

import com.cjlu.park.domain.Ride;
import com.cjlu.park.domain.Visitor;

/** Plain first in, first out: nobody is prioritised. */
public class FifoPolicy implements QueuePolicy {

    @Override
    public Visitor selectNext(Ride ride) {
        for (Visitor visitor : ride.getQueue()) {
            if (visitor.canEnter(ride)) {
                return visitor;
            }
        }
        return null;
    }

    @Override
    public String name() {
        return "FIFO";
    }

    @Override
    public String displayName() {
        return "First come, first served";
    }
}
