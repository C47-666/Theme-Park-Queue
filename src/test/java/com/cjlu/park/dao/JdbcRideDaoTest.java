package com.cjlu.park.dao;

import com.cjlu.park.db.Database;
import com.cjlu.park.db.DatabaseException;
import com.cjlu.park.db.SchemaBootstrap;
import com.cjlu.park.model.RideDefinition;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Component 2.2: the ride table is created, seeded and fully maintained. */
public class JdbcRideDaoTest {

    private Database database;
    private JdbcRideDao dao;

    @Before
    public void setUp() {
        database = new Database("jdbc:derby:memory:rides_"
                + UUID.randomUUID().toString().replace("-", "") + ";create=true");
        dao = new JdbcRideDao(database);
        new SchemaBootstrap(database, dao).ensureSchema();
    }

    @After
    public void tearDown() {
        database.shutdown();
    }

    @Test
    public void freshDatabaseIsSeededWithTheFourDefaultRides() {
        List<RideDefinition> rides = dao.findAll();

        assertEquals(4, rides.size());
        assertEquals("Carousel", rides.get(0).getName());
        assertTrue(rides.stream().anyMatch(ride -> "Speed Coaster".equals(ride.getName())));
        assertTrue(rides.stream().anyMatch(RideDefinition::isPremium));
    }

    @Test
    public void insertingARideAssignsAnIdentityAndFindsItByName() {
        RideDefinition saved = dao.insert(
                RideDefinition.newRide("Haunted House", RideDefinition.FAMILY, 12, 6, 0, false));

        assertTrue(saved.isPersisted());
        Optional<RideDefinition> found = dao.findByName("Haunted House");
        assertTrue(found.isPresent());
        assertEquals(12, found.get().getCapacity());
        assertEquals(6, found.get().getDwellMin());
        assertEquals(5, dao.count());
    }

    @Test
    public void updatingARideChangesTheStoredValues() {
        RideDefinition coaster = dao.findByName("Speed Coaster").orElseThrow();
        RideDefinition changed = new RideDefinition(coaster.getRideId(), coaster.getName(),
                RideDefinition.THRILL, 30, 4, 150, false, false);

        assertTrue(dao.update(changed));

        RideDefinition reloaded = dao.findByName("Speed Coaster").orElseThrow();
        assertEquals(30, reloaded.getCapacity());
        assertEquals(4, reloaded.getDwellMin());
        assertEquals(150, reloaded.getMinHeightCm());
        assertFalse(reloaded.isOpen());
    }

    @Test
    public void deletingARideRemovesTheRow() {
        RideDefinition saved = dao.insert(
                RideDefinition.newRide("Bumper Cars", RideDefinition.FAMILY, 10, 3, 0, false));

        assertTrue(dao.delete(saved.getRideId()));
        assertFalse(dao.findById(saved.getRideId()).isPresent());
        assertEquals(4, dao.count());
    }

    @Test(expected = DatabaseException.class)
    public void aDuplicateRideNameIsRejectedByTheDatabase() {
        dao.insert(RideDefinition.newRide("Carousel", RideDefinition.FAMILY, 10, 3, 0, false));
    }
}
