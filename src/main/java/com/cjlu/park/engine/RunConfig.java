package com.cjlu.park.engine;

/** Immutable parameters of a single run. */
public class RunConfig {

    private final String parkName;
    private final int openMinute;
    private final int closeMinute;
    private final int arrivalRatePerMinute;
    private final long seed;

    public RunConfig(String parkName, int openMinute, int closeMinute,
                     int arrivalRatePerMinute, long seed) {
        if (closeMinute <= openMinute) {
            throw new IllegalArgumentException("closing minute must be after opening minute");
        }
        if (arrivalRatePerMinute < 0) {
            throw new IllegalArgumentException("arrival rate cannot be negative");
        }
        this.parkName = parkName;
        this.openMinute = openMinute;
        this.closeMinute = closeMinute;
        this.arrivalRatePerMinute = arrivalRatePerMinute;
        this.seed = seed;
    }

    public static RunConfig defaults() {
        return new RunConfig("CJLU Theme Park", 0, 600, 8, 20260924L);
    }

    public String getParkName() {
        return parkName;
    }

    public int getOpenMinute() {
        return openMinute;
    }

    public int getCloseMinute() {
        return closeMinute;
    }

    public int getArrivalRatePerMinute() {
        return arrivalRatePerMinute;
    }

    public long getSeed() {
        return seed;
    }

    public int getDayLength() {
        return closeMinute - openMinute;
    }

    @Override
    public String toString() {
        return parkName + " [" + openMinute + "-" + closeMinute + "], rate="
                + arrivalRatePerMinute + "/min, seed=" + seed;
    }
}
