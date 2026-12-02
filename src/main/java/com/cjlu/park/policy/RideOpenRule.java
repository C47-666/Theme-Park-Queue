package com.cjlu.park.policy;

import com.cjlu.park.domain.Ride;
import com.cjlu.park.domain.Visitor;

/** Rejects visitors when the ride is closed for maintenance. */
public class RideOpenRule implements AdmissionRule {

    @Override
    public boolean isSatisfiedBy(Visitor visitor, Ride ride) {
        return ride.isOpen();
    }

    @Override
    public String describe() {
        return "ride is open";
    }
}
