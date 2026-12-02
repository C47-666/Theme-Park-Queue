package com.cjlu.park.dao;

import com.cjlu.park.model.RunSummary;
import com.cjlu.park.persist.RunRecord;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Persistence contract for simulated runs. A run is written together with its
 * per-ride figures so a saved run can be reopened exactly as it was reported.
 */
public interface RunDao {

    /** Writes the run and all of its per-ride rows in one transaction. */
    void save(RunRecord record);

    /** @return the history list, newest first. */
    List<RunSummary> findAll();

    /** @return the full run with its per-ride figures, or empty when unknown. */
    Optional<RunRecord> findByRunId(String runId);

    /** @return every run with its per-ride figures, newest first. */
    List<RunRecord> findAllRecords();

    /** @return the mean waiting time achieved by each queue policy. */
    Map<String, Double> averageWaitByPolicy();

    /** @return the number of recorded runs. */
    int count();

    /** @return true when a run was removed. */
    boolean delete(String runId);
}
