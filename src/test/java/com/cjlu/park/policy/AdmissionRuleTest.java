package com.cjlu.park.policy;

import com.cjlu.park.domain.Ride;
import com.cjlu.park.domain.StandardTicket;
import com.cjlu.park.domain.ThrillRide;
import com.cjlu.park.domain.Visitor;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** FR-11: admission rules are individual objects and compose. */
public class AdmissionRuleTest {

    private final Ride ride = new ThrillRide("Sky Drop", 8, 4, 140, false);

    private Visitor visitor(int height) {
        return new Visitor(1, height, 0, 30, new StandardTicket());
    }

    @Test
    public void heightRuleRejectsShortVisitors() {
        assertTrue(new MinHeightRule().isSatisfiedBy(visitor(150), ride));
        assertFalse(new MinHeightRule().isSatisfiedBy(visitor(120), ride));
    }

    @Test
    public void openRuleRejectsWhenTheRideIsClosed() {
        ride.setOpen(false);
        assertFalse(new RideOpenRule().isSatisfiedBy(visitor(150), ride));
        ride.setOpen(true);
        assertTrue(new RideOpenRule().isSatisfiedBy(visitor(150), ride));
    }

    @Test
    public void compositeRuleExplainsWhichRestrictionFailed() {
        ride.setOpen(false);
        AllOfRule rules = new AllOfRule(new MinHeightRule(), new RideOpenRule());
        assertFalse(rules.isSatisfiedBy(visitor(150), ride));
        assertEquals("ride is open", rules.firstFailure(visitor(150), ride));
    }
}
