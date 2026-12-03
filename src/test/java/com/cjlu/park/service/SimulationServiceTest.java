package com.cjlu.park.service;

import com.cjlu.park.db.Database;
import com.cjlu.park.engine.RunConfig;
import com.cjlu.park.model.RideStats;
import com.cjlu.park.model.RunSummary;
import com.cjlu.park.persist.RunRecord;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** End to end: a simulated day is stored and can be reopened from the database. */
public class SimulationServiceTest {

    private Database database;
    private SimulationService service;

    @Before
    public void setUp() {
        database = new Database("jdbc:derby:memory:service_"
                + UUID.randomUUID().toString().replace("-", "") + ";create=true");
        service = new SimulationService(database);
    }

    @After
    public void tearDown() {
        database.shutdown();
    }

    private RunConfig config(long seed) {
        return new RunConfig("CJLU Theme Park", 0, 240, 10, seed);
    }

    @Test
    public void aSimulatedDayIsStoredWithFiguresForEveryRide() {
        RunRecord record = service.runAndSave(config(7L), PolicyFactory.FIFO, 2,
                PolicyFactory.UNIFORM);

        assertEquals(1, service.runCount());
        assertEquals(4, record.getRideStats().size());
        assertTrue("guests should arrive during the day", record.stat("arrivals") > 0);
        double boarded = 0;
        for (RideStats stats : record.getRideStats().values()) {
            boarded += stats.getBoarded();
        }
        assertEquals(record.stat("ridesCompleted"), boarded, 0.001);
    }

    @Test
    public void aStoredRunCanBeReopenedFromTheHistory() {
        RunRecord saved = service.runAndSave(config(11L), PolicyFactory.VIP_FIRST, 2,
                PolicyFactory.POISSON);

        List<RunSummary> history = service.history();
        assertEquals(1, history.size());
        assertEquals(saved.getRunId(), history.get(0).getRunId());

        RunRecord reopened = service.findRun(saved.getRunId()).orElseThrow();
        assertEquals(saved.stat("averageWait"), reopened.stat("averageWait"), 0.001);
        assertEquals(saved.getRideStats().size(), reopened.getRideStats().size());
    }

    @Test
    public void allThreePoliciesCanBeRunWithTheSameCrowd() {
        java.util.List<String> ids = service.runAllPolicies(config(23L),
                PolicyFactory.UNIFORM, 2);

        assertEquals(3, ids.size());
        assertEquals(3, service.runCount());
        assertEquals("different run ids", 3, new java.util.HashSet<>(ids).size());

        long arrivals = (long) service.findRun(ids.get(0)).orElseThrow().stat("arrivals");
        for (String id : ids) {
            RunRecord run = service.findRun(id).orElseThrow();
            assertEquals("same seed means the same crowd", arrivals,
                    (long) run.stat("arrivals"));
            assertEquals(4, run.getRideStats().size());
        }
    }

    @Test
    public void deletingARunRemovesItFromTheHistory() {
        RunRecord saved = service.runAndSave(config(13L), PolicyFactory.FIFO, 2,
                PolicyFactory.UNIFORM);

        assertTrue(service.deleteRun(saved.getRunId()));
        assertFalse(service.findRun(saved.getRunId()).isPresent());
        assertEquals(0, service.runCount());
    }

    /**
     * Each ride offers a fixed number of seats per departure, so the share of
     * seats actually used has to be a fraction; a ride that carried guests can
     * never report zero utilisation.
     */
    @Test
    public void aRideThatCarriedGuestsHasPositiveUtilisation() {
        RunRecord record = service.runAndSave(config(17L), PolicyFactory.FIFO, 2,
                PolicyFactory.UNIFORM);

        for (RideStats stats : record.getRideStats().values()) {
            if (stats.getBoarded() > 0) {
                assertTrue(stats.getRideName() + " carried " + stats.getBoarded()
                                + " guests but reported utilisation " + stats.getUtilisation(),
                        stats.getUtilisation() > 0.0);
            }
            assertTrue(stats.getRideName() + " utilisation above 1.0",
                    stats.getUtilisation() <= 1.0);
        }
    }
}
