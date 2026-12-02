package com.cjlu.park.domain;

/** The highest priority ticket, valid for every ride including premium ones. */
public class VipPass extends Ticket {

    public VipPass() {
        super("VIP");
    }

    @Override
    public int getPriority() {
        return 3;
    }

    @Override
    public boolean canUseFastLane() {
        return true;
    }

    @Override
    public boolean isValidFor(Ride ride) {
        return true;
    }

    @Override
    public String label() {
        return "VIP";
    }
}
