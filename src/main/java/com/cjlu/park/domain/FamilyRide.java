package com.cjlu.park.domain;

/** A family ride: no height restriction and no premium access. */
public class FamilyRide extends Ride {

    public FamilyRide(String name, int capacity, int dwellMin, int minHeightCm) {
        super(name, capacity, dwellMin, minHeightCm);
    }

    @Override
    public boolean isPremium() {
        return false;
    }
}
