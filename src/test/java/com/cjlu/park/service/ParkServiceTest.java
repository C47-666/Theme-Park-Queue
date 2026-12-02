package com.cjlu.park.service;

import com.cjlu.park.dao.JdbcRideDao;
import com.cjlu.park.db.Database;
import com.cjlu.park.domain.Ride;
import com.cjlu.park.engine.Park;
import com.cjlu.park.model.RideDefinition;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/** Business rules around ride configuration: unique names, a non-empty park. */
public class ParkServiceTest {

    private Database database;
    private ParkService service;

    @Before
    public void setUp() {
        database = new Database("jdbc:derby:memory:park_"
                + UUID.randomUUID().toString().replace("-", "") + ";create=true");
        service = new ParkService(database, new JdbcRideDao(database));
    }

    @After
    public void tearDown() {
        database.shutdown();
    }

    @Test
    public void aFreshParkIsSeededWithFourRides() {
        assertEquals(4, service.rideCount());
    }

    @Test
    public void addingARideStoresItAndUsesItInTheNextRun() {
        service.addRide(RideDefinition.newRide("Haunted House",
                RideDefinition.FAMILY, 12, 6, 0, false));

        Park park = service.loadPark("Test Park");

        assertEquals(5, service.rideCount());
        Ride added = park.findRide("Haunted House");
        assertNotNull(added);
        assertEquals(12, added.getCapacity());
        assertTrue(park.getRides().size() == 5);
    }

    @Test(expected = IllegalArgumentException.class)
    public void aDuplicateRideNameIsRejectedWithAClearMessage() {
        service.addRide(RideDefinition.newRide("Carousel",
                RideDefinition.FAMILY, 10, 3, 0, false));
    }

    @Test
    public void renamingARideToItsOwnNameIsAllowed() {
        RideDefinition carousel = service.findRide("Carousel").orElseThrow();
        RideDefinition changed = new RideDefinition(carousel.getRideId(), "Carousel",
                carousel.getType(), 26, carousel.getDwellMin(), 0, false, true);

        assertTrue(service.updateRide(changed));
        assertEquals(26, service.findRide("Carousel").orElseThrow().getCapacity());
    }

    @Test
    public void theLastRideCannotBeDeleted() {
        List<RideDefinition> rides = service.listRides();
        for (int i = 0; i < rides.size() - 1; i++) {
            service.deleteRide(rides.get(i).getRideId());
        }
        assertEquals(1, service.rideCount());

        try {
            service.deleteRide(service.listRides().get(0).getRideId());
            org.junit.Assert.fail("the last ride should not be removable");
        } catch (IllegalStateException expected) {
            assertTrue(expected.getMessage().contains("at least one ride"));
        }
    }
}
