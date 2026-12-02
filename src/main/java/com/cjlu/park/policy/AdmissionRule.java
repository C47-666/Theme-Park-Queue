package com.cjlu.park.policy;

import com.cjlu.park.domain.Ride;
import com.cjlu.park.domain.Visitor;

/**
 * One admission restriction. Rules are separate objects so that a new
 * restriction never forces a change to Ride.
 */
public interface AdmissionRule {

    boolean isSatisfiedBy(Visitor visitor, Ride ride);

    /** Explanation shown to the visitor when the rule rejects them. */
    String describe();
}
