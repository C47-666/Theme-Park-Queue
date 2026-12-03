package com.cjlu.park.model;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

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

    @Test(expected = IllegalArgumentException.class)
    public void aRideWithNoSeatsIsRejected() {
        RideDefinition.newRide("Too small", RideDefinition.FAMILY, 0, 3, 0, false);
    }
}
