package com.cjlu.park.model;

import java.util.List;

/**
 * One row of the {@code rides} table: the configuration of a ride rather than
 * the running ride itself. Keeping a separate value type means the GUI can edit
 * a ride without creating an engine object, and the DAO never has to deal with
 * a stateful {@code Ride} that is halfway through a simulation.
 *
 * <p>Besides its capacity and restrictions, a ride has a daily operating window
 * measured in minutes from the moment the park opens. The window is what makes
 * a maintenance break possible: a ride that opens at minute 120 and closes at
 * minute 180 simply is not available for the rest of the day.</p>
 */
public class RideDefinition {

    public static final String THRILL = "THRILL";
    public static final String FAMILY = "FAMILY";

    /** The whole simulated day; the longest day the setup screen allows is 720. */
    public static final int FULL_DAY = 1440;

    private final int rideId;
    private final String name;
    private final String type;
    private final int capacity;
    private final int dwellMin;
    private final int minHeightCm;
    private final boolean premium;
    private final boolean open;
    private final int openMinute;
    private final int closeMinute;

    public RideDefinition(int rideId, String name, String type, int capacity, int dwellMin,
                          int minHeightCm, boolean premium, boolean open) {
        this(rideId, name, type, capacity, dwellMin, minHeightCm, premium, open, 0, FULL_DAY);
    }

    public RideDefinition(int rideId, String name, String type, int capacity, int dwellMin,
                          int minHeightCm, boolean premium, boolean open,
                          int openMinute, int closeMinute) {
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
        if (openMinute < 0 || closeMinute > FULL_DAY) {
            throw new IllegalArgumentException("the operating window must fall inside the day");
        }
        if (closeMinute <= openMinute) {
            throw new IllegalArgumentException("a ride must close after it opens");
        }
        this.rideId = rideId;
        this.name = name.trim();
        this.type = type;
        this.capacity = capacity;
        this.dwellMin = dwellMin;
        this.minHeightCm = minHeightCm;
        this.premium = premium;
        this.open = open;
        this.openMinute = openMinute;
        this.closeMinute = closeMinute;
    }

    /** A new ride that has not been saved yet and is available all day. */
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
        return new RideDefinition(newId, name, type, capacity, dwellMin, minHeightCm, premium,
                open, openMinute, closeMinute);
    }

    public RideDefinition withOpen(boolean newOpen) {
        return new RideDefinition(rideId, name, type, capacity, dwellMin, minHeightCm, premium,
                newOpen, openMinute, closeMinute);
    }

    public RideDefinition withSchedule(int newOpenMinute, int newCloseMinute) {
        return new RideDefinition(rideId, name, type, capacity, dwellMin, minHeightCm, premium,
                open, newOpenMinute, newCloseMinute);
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

    /** True when the ride is scheduled to run at all today. */
    public boolean isOpen() {
        return open;
    }

    public int getOpenMinute() {
        return openMinute;
    }

    public int getCloseMinute() {
        return closeMinute;
    }

    /** True when the window covers the whole day, used by the GUI to keep labels short. */
    public boolean isOpenAllDay() {
        return openMinute == 0 && closeMinute >= FULL_DAY;
    }

    @Override
    public String toString() {
        return name;
    }
}
