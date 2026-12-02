package com.cjlu.park.domain;

/** A timed ticket that grants access to the fast lane of any ride. */
public class FastPassTicket extends Ticket {

    private final int validFromMinute;
    private final int validToMinute;

    public FastPassTicket(int validFromMinute, int validToMinute) {
        super("FASTPASS");
        this.validFromMinute = validFromMinute;
        this.validToMinute = validToMinute;
    }

    public int getValidFromMinute() {
        return validFromMinute;
    }

    public int getValidToMinute() {
        return validToMinute;
    }

    /** True when the given simulated minute falls inside the validity window. */
    public boolean isWithinWindow(int minute) {
        return minute >= validFromMinute && minute <= validToMinute;
    }

    @Override
    public int getPriority() {
        return 2;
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
        return "FastPass";
    }
}
