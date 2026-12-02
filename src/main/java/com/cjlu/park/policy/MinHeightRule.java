package com.cjlu.park.policy;

import com.cjlu.park.domain.Ride;
import com.cjlu.park.domain.Visitor;

/** Rejects visitors shorter than the ride's minimum height. */
public class MinHeightRule implements AdmissionRule {

    @Override
    public boolean isSatisfiedBy(Visitor visitor, Ride ride) {
        return visitor.getHeightCm() >= ride.getMinHeightCm();
    }

    @Override
    public String describe() {
        return "minimum height";
    }
}
