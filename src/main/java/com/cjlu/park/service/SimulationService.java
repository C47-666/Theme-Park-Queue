package com.cjlu.park.service;

import com.cjlu.park.dao.JdbcRideDao;
import com.cjlu.park.dao.JdbcRunDao;
import com.cjlu.park.dao.RunDao;
import com.cjlu.park.db.Database;
import com.cjlu.park.engine.Park;
import com.cjlu.park.engine.RunConfig;
import com.cjlu.park.engine.SimulationEngine;
import com.cjlu.park.model.RunSummary;
import com.cjlu.park.persist.RunRecord;
import com.cjlu.park.policy.ArrivalStrategy;
import com.cjlu.park.policy.QueuePolicy;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Application service that the user interfaces talk to. It wires the park stored
 * in the database to the simulation engine, and it is the only place where a
 * finished run is written back.
 */
public class SimulationService {

    private final Database database;
    private final ParkService parkService;
    private final RunDao runDao;

    public SimulationService(Database database) {
        this.database = database;
        this.parkService = new ParkService(database, new JdbcRideDao(database));
        this.runDao = new JdbcRunDao(database);
    }

    public ParkService getParkService() {
        return parkService;
    }

    public Database getDatabase() {
        return database;
    }

    /** Prepares an engine for the given settings, using the rides from the database. */
    public SimulationEngine createEngine(RunConfig config, String policyLabel,
                                         int fastPassPerRegular, String arrivalLabel) {
        Park park = parkService.loadPark(config.getParkName());
        QueuePolicy policy = PolicyFactory.createQueuePolicy(policyLabel, fastPassPerRegular);
        ArrivalStrategy arrival = PolicyFactory.createArrival(arrivalLabel);
        return new SimulationEngine(park, config, arrival, policy);
    }

    /** Runs a whole day and stores the result. */
    public RunRecord runAndSave(RunConfig config, String policyLabel,
                                int fastPassPerRegular, String arrivalLabel) {
        SimulationEngine engine = createEngine(config, policyLabel, fastPassPerRegular, arrivalLabel);
        RunRecord record = engine.runDay();
        runDao.save(record);
        return record;
    }

    /**
     * Runs the same day under every queue policy and stores all three results.
     * This is the comparison an operations planner asked for when they chose
     * the topic: same crowd, same seed, different rule, directly comparable.
     */
    public List<String> runAllPolicies(RunConfig config, String arrivalLabel,
                                       int fastPassPerRegular) {
        List<String> runIds = new ArrayList<>();
        for (String policy : PolicyFactory.queuePolicyLabels()) {
            runIds.add(runAndSave(config, policy, fastPassPerRegular, arrivalLabel).getRunId());
        }
        return runIds;
    }

    public void save(RunRecord record) {
        runDao.save(record);
    }

    public List<RunSummary> history() {
        return runDao.findAll();
    }

    public Optional<RunRecord> findRun(String runId) {
        return runDao.findByRunId(runId);
    }

    public List<RunRecord> allRecords() {
        return runDao.findAllRecords();
    }

    public boolean deleteRun(String runId) {
        return runDao.delete(runId);
    }

    public Map<String, Double> averageWaitByPolicy() {
        return runDao.averageWaitByPolicy();
    }

    public int runCount() {
        return runDao.count();
    }

    /** Flushes the embedded database; called when the application window closes. */
    public void shutdown() {
        database.shutdown();
    }
}
