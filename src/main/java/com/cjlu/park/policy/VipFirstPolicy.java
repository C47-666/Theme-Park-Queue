package com.cjlu.park.policy;

import com.cjlu.park.domain.Ride;
import com.cjlu.park.domain.Visitor;

/** Strict priority: highest ticket priority boards first. */
public class VipFirstPolicy implements QueuePolicy {

    @Override
    public Visitor selectNext(Ride ride) {
        Visitor best = null;
        for (Visitor visitor : ride.getQueue()) {
            if (!visitor.canEnter(ride)) {
                continue;
            }
            if (best == null || visitor.getTicket().getPriority() > best.getTicket().getPriority()) {
                best = visitor;
            }
        }
        return best;
    }

    @Override
    public String name() {
        return "VipFirst";
    }

    @Override
    public String displayName() {
        return "VIP first";
    }
}
