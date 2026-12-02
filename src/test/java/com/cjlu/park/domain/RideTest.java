package com.cjlu.park.domain;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** FR-10: a ride carries a batch for the dwell time and then releases it. */
public class RideTest {

    private Visitor guest(int id) {
        return new Visitor(id, 150, 0, 99, new StandardTicket());
    }

    @Test
    public void guestsAreReleasedOnlyAfterTheDwellTime() {
        Ride ride = new FamilyRide("Carousel", 2, 2, 0);
        List<Visitor> batch = Arrays.asList(guest(1), guest(2));

        ride.loadBatch(batch);

        assertEquals(2, ride.getOnBoard().size());
        assertTrue("the ride is still running", ride.tick().isEmpty());
        List<Visitor> released = ride.tick();
        assertEquals(2, released.size());
        assertEquals(0, ride.getRemainingDwell());
        assertTrue(ride.getOnBoard().isEmpty());
    }

    @Test
    public void aRideThatIsRunningDoesNotAcceptNewGuests() {
        Ride ride = new FamilyRide("Carousel", 2, 3, 0);
        ride.loadBatch(Arrays.asList(guest(1)));

        assertTrue(!ride.isAccepting(guest(2)));
    }

    @Test(expected = IllegalStateException.class)
    public void aRideCannotBeLoadedWhileItIsStillCarryingGuests() {
        Ride ride = new FamilyRide("Carousel", 2, 5, 0);
        ride.loadBatch(Collections.<Visitor>emptyList());
        ride.loadBatch(Collections.<Visitor>emptyList());
    }

    @Test(expected = IllegalArgumentException.class)
    public void capacityMustBePositive() {
        new FamilyRide("Broken", 0, 3, 0);
    }

    @Test
    public void estimatedWaitGrowsWithTheQueueLength() {
        Ride ride = new FamilyRide("Carousel", 2, 4, 0);
        assertEquals(0, ride.estimatedWait());
        for (int i = 1; i <= 4; i++) {
            ride.enqueue(guest(i));
        }
        assertEquals(8, ride.estimatedWait());
    }
}
