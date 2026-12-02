package com.cjlu.park.engine;

import com.cjlu.park.domain.FamilyRide;
import com.cjlu.park.domain.Ride;
import com.cjlu.park.domain.ThrillRide;
import com.cjlu.park.domain.Visitor;
import com.cjlu.park.policy.AdmissionRule;
import com.cjlu.park.policy.AllOfRule;
import com.cjlu.park.policy.MinHeightRule;
import com.cjlu.park.policy.RideOpenRule;
import com.cjlu.park.policy.TicketValidityRule;

import java.util.ArrayList;
import java.util.List;

/** Aggregate of the park's rides and the admission rules that apply to them. */
public class Park {

    private final String name;
    private final List<Ride> rides = new ArrayList<>();
    private final AllOfRule rules = new AllOfRule();

    public Park(String name) {
        this.name = name;
    }

    /** The rides of the default park used by the console interface (FR-1). */
    public static Park defaultPark() {
        Park park = new Park("CJLU Theme Park");
        park.addRide(new ThrillRide("Speed Coaster", 24, 3, 140, false));
        park.addRide(new ThrillRide("Sky Drop", 8, 5, 140, true));
        park.addRide(new FamilyRide("Carousel", 30, 4, 0));
        park.addRide(new FamilyRide("Tea Cups", 16, 3, 0));
        park.addRule(new MinHeightRule());
        park.addRule(new RideOpenRule());
        park.addRule(new TicketValidityRule());
        return park;
    }

    public String getName() {
        return name;
    }

    public void addRide(Ride ride) {
        rides.add(ride);
    }

    public List<Ride> getRides() {
        return rides;
    }

    /** @return the ride with the given name, or {@code null} when absent. */
    public Ride findRide(String rideName) {
        for (Ride ride : rides) {
            if (ride.getName().equalsIgnoreCase(rideName)) {
                return ride;
            }
        }
        return null;
    }

    public void addRule(AdmissionRule rule) {
        rules.add(rule);
    }

    public AdmissionRule getRules() {
        return rules;
    }

    /** True when every admission rule accepts this guest for this ride. */
    public boolean accepts(Visitor visitor, Ride ride) {
        return rules.isSatisfiedBy(visitor, ride);
    }

    /**
     * @return the reason the guest was rejected, or an empty string when the
     *         guest is accepted.
     */
    public String rejectionReason(Visitor visitor, Ride ride) {
        return rules.firstFailure(visitor, ride);
    }
}
