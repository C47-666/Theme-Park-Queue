package com.cjlu.park.domain;

/** The default ticket: no priority, no fast lane, no premium access. */
public class StandardTicket extends Ticket {

    public StandardTicket() {
        super("STANDARD");
    }

    @Override
    public int getPriority() {
        return 1;
    }

    @Override
    public boolean canUseFastLane() {
        return false;
    }

    @Override
    public boolean isValidFor(Ride ride) {
        return !ride.isPremium();
    }

    @Override
    public String label() {
        return "Standard";
    }
}
