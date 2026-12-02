package com.cjlu.park.domain;

/** A height-restricted thrill ride; premium access can be enabled per ride. */
public class ThrillRide extends Ride {

    private final boolean premium;

    public ThrillRide(String name, int capacity, int dwellMin, int minHeightCm, boolean premium) {
        super(name, capacity, dwellMin, minHeightCm);
        this.premium = premium;
    }

    @Override
    public boolean isPremium() {
        return premium;
    }
}
