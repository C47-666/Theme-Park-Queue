package com.cjlu.park.model;

import java.util.List;

/**
 * One row of the {@code rides} table: the configuration of a ride rather than
 * the running ride itself. Keeping a separate value type means the GUI can edit
 * a ride without creating an engine object, and the DAO never has to deal with
 * a stateful {@code Ride} that is halfway through a simulation.
 */
public class RideDefinition {

    public static final String THRILL = "THRILL";
    public static final String FAMILY = "FAMILY";

    private final int rideId;
    private final String name;
    private final String type;
    private final int capacity;
    private final int dwellMin;
    private final int minHeightCm;
    private final boolean premium;
    private final boolean open;

    public RideDefinition(int rideId, String name, String type, int capacity, int dwellMin,
                          int minHeightCm, boolean premium, boolean open) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("a ride needs a name");
        }
        if (name.trim().length() > 60) {
            throw new IllegalArgumentException("a ride name must be 60 characters or fewer");
        }
        if (!THRILL.equals(type) && !FAMILY.equals(type)) {
            throw new IllegalArgumentException("unknown ride type: " + type);
        }
        if (capacity < 1) {
            throw new IllegalArgumentException("capacity must be at least 1");
        }
        if (dwellMin < 1) {
            throw new IllegalArgumentException("the ride duration must be at least 1 minute");
        }
        if (minHeightCm < 0) {
            throw new IllegalArgumentException("the height limit cannot be negative");
        }
        this.rideId = rideId;
        this.name = name.trim();
        this.type = type;
        this.capacity = capacity;
        this.dwellMin = dwellMin;
        this.minHeightCm = minHeightCm;
        this.premium = premium;
        this.open = open;
    }

    /** A new ride that has not been saved yet. */
    public static RideDefinition newRide(String name, String type, int capacity, int dwellMin,
                                         int minHeightCm, boolean premium) {
        return new RideDefinition(0, name, type, capacity, dwellMin, minHeightCm, premium, true);
    }

    /** The four rides the park opens with on a fresh database. */
    public static List<RideDefinition> defaults() {
        return List.of(
                newRide("Speed Coaster", THRILL, 24, 3, 140, false),
                newRide("Sky Drop", THRILL, 8, 5, 140, true),
                newRide("Carousel", FAMILY, 30, 4, 0, false),
                newRide("Tea Cups", FAMILY, 16, 3, 0, false));
    }

    public RideDefinition withId(int newId) {
        return new RideDefinition(newId, name, type, capacity, dwellMin, minHeightCm, premium, open);
    }

    public RideDefinition withOpen(boolean newOpen) {
        return new RideDefinition(rideId, name, type, capacity, dwellMin, minHeightCm, premium, newOpen);
    }

    public boolean isPersisted() {
        return rideId > 0;
    }

    public int getRideId() {
        return rideId;
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getDwellMin() {
        return dwellMin;
    }

    public int getMinHeightCm() {
        return minHeightCm;
    }

    public boolean isPremium() {
        return premium;
    }

    public boolean isOpen() {
        return open;
    }

    @Override
    public String toString() {
        return name;
    }
}
