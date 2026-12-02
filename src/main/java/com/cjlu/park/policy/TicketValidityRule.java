package com.cjlu.park.policy;

import com.cjlu.park.domain.Ride;
import com.cjlu.park.domain.Visitor;

/** Rejects visitors whose ticket does not grant access to the ride. */
public class TicketValidityRule implements AdmissionRule {

    @Override
    public boolean isSatisfiedBy(Visitor visitor, Ride ride) {
        return visitor.getTicket().isValidFor(ride);
    }

    @Override
    public String describe() {
        return "ticket validity";
    }
}
