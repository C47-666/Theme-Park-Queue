package com.cjlu.park.model;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Boundary checks for the value type that maps directly to the rides table. */
public class RideDefinitionTest {

    @Test
    public void aNameOfExactlySixtyCharactersIsAccepted() {
        String name = "x".repeat(60);
        RideDefinition ride = RideDefinition.newRide(name, RideDefinition.FAMILY, 10, 3, 0, false);
        assertEquals(name, ride.getName());
    }

    @Test(expected = IllegalArgumentException.class)
    public void aNameLongerThanTheColumnIsRejectedBeforeReachingSql() {
        RideDefinition.newRide("x".repeat(61), RideDefinition.FAMILY, 10, 3, 0, false);
    }

    @Test
    public void aNewRideRunsForTheWholeDayByDefault() {
        RideDefinition ride = RideDefinition.newRide("Carousel", RideDefinition.FAMILY, 10, 3, 0, false);
        assertEquals(0, ride.getOpenMinute());
        assertEquals(RideDefinition.FULL_DAY, ride.getCloseMinute());
        assertTrue(ride.isOpenAllDay());
    }

    @Test
    public void aWindowCanBeAppliedToARide() {
        RideDefinition ride = RideDefinition.newRide("Sky Drop", RideDefinition.THRILL, 8, 5, 140, true)
                .withSchedule(120, 300);
        assertEquals(120, ride.getOpenMinute());
        assertEquals(300, ride.getCloseMinute());
        assertFalse(ride.isOpenAllDay());
    }

    @Test(expected = IllegalArgumentException.class)
    public void aRideCannotCloseBeforeItOpens() {
        RideDefinition.newRide("Backwards", RideDefinition.FAMILY, 10, 3, 0, false)
                .withSchedule(300, 120);
    }

    @Test(expected = IllegalArgumentException.class)
    public void theWindowCannotLeaveTheSimulatedDay() {
        RideDefinition.newRide("All night", RideDefinition.FAMILY, 10, 3, 0, false)
                .withSchedule(0, RideDefinition.FULL_DAY + 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void aRideWithNoSeatsIsRejected() {
        RideDefinition.newRide("Too small", RideDefinition.FAMILY, 0, 3, 0, false);
    }
}
