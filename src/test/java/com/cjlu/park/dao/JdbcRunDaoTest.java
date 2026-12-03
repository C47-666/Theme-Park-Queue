package com.cjlu.park.dao;

import com.cjlu.park.db.Database;
import com.cjlu.park.db.DatabaseException;
import com.cjlu.park.db.SchemaBootstrap;
import com.cjlu.park.engine.RunConfig;
import com.cjlu.park.model.RideStats;
import com.cjlu.park.model.TimeBucket;
import com.cjlu.park.model.RunSummary;
import com.cjlu.park.persist.RunRecord;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/** Component 2.2 / 2.3.4: storing runs, reading them back and keeping them consistent. */
public class JdbcRunDaoTest {

    private Database database;
    private JdbcRunDao dao;

    @Before
    public void setUp() {
        database = new Database("jdbc:derby:memory:runs_"
                + UUID.randomUUID().toString().replace("-", "") + ";create=true");
        new SchemaBootstrap(database, new JdbcRideDao(database)).ensureSchema();
        dao = new JdbcRunDao(database);
    }

    @After
    public void tearDown() {
        database.shutdown();
    }

    private RunRecord record(String runId, String policy, double averageWait,
                             LocalDateTime finishedAt) {
        RunConfig config = new RunConfig("CJLU Theme Park", 0, 600, 8, 20261201L);
        RunRecord record = new RunRecord(runId, policy, "Uniform", 20261201L, config, finishedAt);
        record.getStats().put("arrivals", 480.0);
        record.getStats().put("averageWait", averageWait);
        record.getStats().put("maxWait", 35.0);
        record.getStats().put("ridesCompleted", 900.0);
        record.getStats().put("leftWithoutRiding", 20.0);
        record.getRideStats().put("Carousel",
                new RideStats("Carousel", 320, 12, 332, 2656, 25, 0.44));
        record.getRideStats().put("Speed Coaster",
                new RideStats("Speed Coaster", 240, 30, 270, 3510, 45, 0.33));
        return record;
    }

    @Test
    public void aSavedRunKeepsItsFiguresAndItsPerRideRows() {
        dao.save(record("R001", "FIFO", 8.5, LocalDateTime.of(2026, 12, 1, 17, 30)));

        RunRecord reloaded = dao.findByRunId("R001").orElseThrow();

        assertEquals("FIFO", reloaded.getPolicyName());
        assertEquals(480.0, reloaded.stat("arrivals"), 0.001);
        assertEquals(8.5, reloaded.stat("averageWait"), 0.001);
        assertEquals(2, reloaded.getRideStats().size());
        RideStats carousel = reloaded.getRideStats().get("Carousel");
        assertEquals(320, carousel.getBoarded());
        assertEquals(12, carousel.getAbandoned());
        assertEquals(332, carousel.getSamples());
        assertEquals(8.0, carousel.getAverageWait(), 0.001);
        assertEquals(0.44, carousel.getUtilisation(), 0.001);
    }

    @Test
    public void theHistoryListsTheNewestRunFirst() {
        dao.save(record("R-old", "FIFO", 10.0, LocalDateTime.of(2026, 11, 1, 12, 0)));
        dao.save(record("R-new", "VIP first", 6.0, LocalDateTime.of(2026, 12, 1, 12, 0)));

        List<RunSummary> history = dao.findAll();

        assertEquals(2, history.size());
        assertEquals("R-new", history.get(0).getRunId());
        assertEquals("R-old", history.get(1).getRunId());
        assertEquals(6.0, history.get(0).getAverageWait(), 0.001);
    }

    @Test
    public void deletingARunAlsoDeletesItsPerRideRows() throws SQLException {
        dao.save(record("R002", "FIFO", 9.0, LocalDateTime.of(2026, 12, 1, 18, 0)));

        assertTrue(dao.delete("R002"));
        assertFalse(dao.findByRunId("R002").isPresent());
        assertEquals(0, countRideResults("R002"));
    }

    @Test
    public void averageWaitIsGroupedPerQueuePolicy() {
        dao.save(record("R010", "FIFO", 10.0, LocalDateTime.of(2026, 12, 1, 10, 0)));
        dao.save(record("R011", "FIFO", 14.0, LocalDateTime.of(2026, 12, 1, 11, 0)));
        dao.save(record("R012", "VIP first", 6.0, LocalDateTime.of(2026, 12, 1, 12, 0)));

        Map<String, Double> averages = dao.averageWaitByPolicy();

        assertEquals(2, averages.size());
        assertEquals(6.0, averages.get("VIP first"), 0.001);
        assertEquals(12.0, averages.get("FIFO"), 0.001);
        assertEquals("VIP first", averages.keySet().iterator().next());
    }

    /**
     * The header row is written before the per-ride rows, so a failure in the
     * second insert must roll the first one back; otherwise the history would
     * show a run with no figures at all.
     */
    @Test
    public void aFailingPerRideInsertRollsBackTheWholeRun() {
        RunRecord broken = record("R003", "FIFO", 9.0, LocalDateTime.of(2026, 12, 1, 18, 0));
        String tooLong = "x".repeat(80);
        broken.getRideStats().put(tooLong, new RideStats(tooLong, 1, 0, 1, 5, 5, 0.1));

        try {
            dao.save(broken);
            fail("the oversized ride name should have been rejected");
        } catch (DatabaseException expected) {
            // expected
        }

        assertFalse(dao.findByRunId("R003").isPresent());
        try {
            assertEquals(0, countRideResults("R003"));
        } catch (SQLException e) {
            fail("could not count the per-ride rows: " + e.getMessage());
        }
    }

    @Test
    public void hourlySlicesSurviveTheRoundTrip() {
        RunRecord record = record("R020", "FIFO", 8.0, LocalDateTime.of(2026, 12, 1, 18, 0));
        record.getIntervals().add(new TimeBucket(0, 160, 140, 6, 146, 1100));
        record.getIntervals().add(new TimeBucket(1, 190, 175, 9, 184, 1930));
        dao.save(record);

        RunRecord loaded = dao.findByRunId("R020").orElseThrow();

        assertEquals(2, loaded.getIntervals().size());
        TimeBucket first = loaded.getIntervals().get(0);
        assertEquals(0, first.getIndex());
        assertEquals(160, first.getArrivals());
        assertEquals(140, first.getBoarded());
        assertEquals(1100.0 / 146, first.getAverageWait(), 0.001);
        assertEquals(175, loaded.getIntervals().get(1).getBoarded());
    }

    @Test
    public void deletingARunAlsoDeletesItsHourlySlices() throws SQLException {
        RunRecord record = record("R021", "FIFO", 9.0, LocalDateTime.of(2026, 12, 1, 19, 0));
        record.getIntervals().add(new TimeBucket(0, 10, 9, 0, 9, 45));
        dao.save(record);

        assertTrue(dao.delete("R021"));
        assertEquals(0, countRows("run_buckets", "R021"));
    }

    private int countRows(String table, String runId) throws SQLException {
        try (java.sql.Connection connection = database.openConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT COUNT(*) FROM " + table + " WHERE run_id = ?")) {
            statement.setString(1, runId);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? rows.getInt(1) : 0;
            }
        }
    }

    private int countRideResults(String runId) throws SQLException {
        try (Connection connection = database.openConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT COUNT(*) FROM ride_results WHERE run_id = ?")) {
            statement.setString(1, runId);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? rows.getInt(1) : 0;
            }
        }
    }

    @Test
    public void countingRunsMatchesTheStoredRows() {
        assertEquals(0, dao.count());
        dao.save(record("R004", "FIFO", 9.0, LocalDateTime.of(2026, 12, 1, 18, 0)));
        assertEquals(1, dao.count());
        assertTrue(dao.findByRunId("missing").isEmpty());
    }
}
