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
import java.sql.SQLException;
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

    @Test
    public void theOperatingWindowIsStoredWithTheRide() {
        RideDefinition saved = dao.insert(RideDefinition
                .newRide("Night Ride", RideDefinition.FAMILY, 10, 3, 0, false)
                .withSchedule(120, 360));

        RideDefinition loaded = dao.findById(saved.getRideId()).orElseThrow();
        assertEquals(120, loaded.getOpenMinute());
        assertEquals(360, loaded.getCloseMinute());

        assertTrue(dao.update(loaded.withSchedule(0, 600)));
        assertEquals(600, dao.findById(saved.getRideId()).orElseThrow().getCloseMinute());
    }

    /**
     * A database created by the previous version has no operating window. The
     * bootstrap must add the columns instead of failing or demanding a manual
     * migration.
     */
    @Test
    public void anOlderDatabaseGainsTheOperatingWindowOnStartup() throws SQLException {
        Database old = new Database("jdbc:derby:memory:old_"
                + UUID.randomUUID().toString().replace("-", "") + ";create=true");
        try (java.sql.Connection connection = old.openConnection();
             java.sql.Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE rides ("
                    + " ride_id INTEGER NOT NULL GENERATED ALWAYS AS IDENTITY,"
                    + " name VARCHAR(60) NOT NULL, ride_type VARCHAR(16) NOT NULL,"
                    + " capacity INTEGER NOT NULL, dwell_min INTEGER NOT NULL,"
                    + " min_height_cm INTEGER NOT NULL, premium SMALLINT NOT NULL,"
                    + " is_open SMALLINT NOT NULL,"
                    + " CONSTRAINT pk_rides PRIMARY KEY (ride_id),"
                    + " CONSTRAINT uq_rides_name UNIQUE (name))");
            statement.executeUpdate("INSERT INTO rides (name, ride_type, capacity, dwell_min,"
                    + " min_height_cm, premium, is_open) VALUES"
                    + " ('Legacy Ride', 'FAMILY', 10, 3, 0, 0, 1)");
        }
        try {
            JdbcRideDao legacyDao = new JdbcRideDao(old);
            new SchemaBootstrap(old, legacyDao).ensureSchema();

            RideDefinition migrated = legacyDao.findByName("Legacy Ride").orElseThrow();
            assertEquals(0, migrated.getOpenMinute());
            assertEquals(RideDefinition.FULL_DAY, migrated.getCloseMinute());
            assertEquals("an existing park must not be seeded twice", 1, legacyDao.count());
        } finally {
            old.shutdown();
        }
    }

    @Test(expected = DatabaseException.class)
    public void aDuplicateRideNameIsRejectedByTheDatabase() {
        dao.insert(RideDefinition.newRide("Carousel", RideDefinition.FAMILY, 10, 3, 0, false));
    }
}
