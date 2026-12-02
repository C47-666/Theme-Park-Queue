package com.cjlu.park.domain;

/**
 * A ticket answers two questions polymorphically: how strongly its holder is
 * prioritised, and whether the holder may enter a given ride. Because those
 * answers live in subclasses, no other class in the system has to compare a
 * ticket type by name.
 */
public abstract class Ticket {

    private final String code;

    protected Ticket(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    /** Higher values board earlier whenever a policy honours priority. */
    public abstract int getPriority();

    /** True when the holder may board while a fast-lane slot is required. */
    public abstract boolean canUseFastLane();

    /** True when this ticket grants admission to the given ride. */
    public abstract boolean isValidFor(Ride ride);

    /** Human readable label used by the console interface. */
    public abstract String label();
}
