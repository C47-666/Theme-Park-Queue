package com.cjlu.park.persist;

import java.util.List;

/**
 * Storage abstraction. The engine and the interface depend on this type only,
 * so a different storage backend can be substituted without any change to the
 * rest of the system (open-closed principle).
 */
public interface RunRepository {

    void save(RunRecord record);

    List<RunRecord> findAll();

    /** @return the record with the given id, or {@code null} when absent. */
    RunRecord findById(String runId);
}
