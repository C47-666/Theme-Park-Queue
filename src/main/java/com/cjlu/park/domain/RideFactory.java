package com.cjlu.park.domain;

import com.cjlu.park.model.RideDefinition;

import java.util.ArrayList;
import java.util.List;

/**
 * Builds engine rides from their stored definition. Creating rides in one place
 * keeps the mapping between the {@code rides} table and the {@code Ride} class
 * hierarchy out of the DAO, so new ride types are added here only.
 */
public final class RideFactory {

    private RideFactory() {
    }

    public static Ride create(RideDefinition definition) {
        Ride ride;
        if (RideDefinition.THRILL.equals(definition.getType())) {
            ride = new ThrillRide(definition.getName(), definition.getCapacity(),
                    definition.getDwellMin(), definition.getMinHeightCm(), definition.isPremium());
        } else {
            ride = new FamilyRide(definition.getName(), definition.getCapacity(),
                    definition.getDwellMin(), definition.getMinHeightCm());
        }
        ride.setAvailableToday(definition.isOpen());
        ride.setSchedule(definition.getOpenMinute(), definition.getCloseMinute());
        ride.setOpen(definition.isOpen());
        return ride;
    }

    public static List<Ride> createAll(List<RideDefinition> definitions) {
        List<Ride> rides = new ArrayList<>();
        for (RideDefinition definition : definitions) {
            rides.add(create(definition));
        }
        return rides;
    }
}
