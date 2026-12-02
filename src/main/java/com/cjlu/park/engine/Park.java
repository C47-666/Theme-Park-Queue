package com.cjlu.park.engine;

import com.cjlu.park.domain.Ride;
import com.cjlu.park.domain.RideFactory;
import com.cjlu.park.domain.Visitor;
import com.cjlu.park.model.RideDefinition;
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

    /**
     * A park built from the stored ride rows. The fallback data lives in
     * {@link RideDefinition#defaults()} so that the seeded database and this
     * method can never drift apart.
     */
    public static Park defaultPark() {
        Park park = new Park("CJLU Theme Park");
        for (Ride ride : RideFactory.createAll(RideDefinition.defaults())) {
            park.addRide(ride);
        }
        park.addStandardAdmissionRules();
        return park;
    }

    /**
     * The admission rules every park uses: the ride must be open, the guest must
     * be tall enough and the ticket must be valid for that ride.
     */
    public void addStandardAdmissionRules() {
        addRule(new MinHeightRule());
        addRule(new RideOpenRule());
        addRule(new TicketValidityRule());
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
