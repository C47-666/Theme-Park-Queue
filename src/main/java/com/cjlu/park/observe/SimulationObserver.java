package com.cjlu.park.observe;

import com.cjlu.park.domain.Ride;
import com.cjlu.park.domain.Visitor;
import com.cjlu.park.persist.RunRecord;

import java.util.List;

/**
 * Observation interface. Because the engine only knows this interface, new
 * metrics or new output formats never require a change to the engine.
 */
public interface SimulationObserver {

    void onVisitorArrived(Visitor visitor);

    void onBatchLoaded(Ride ride, List<Visitor> batch);

    void onVisitorLeftQueue(Visitor visitor, int waitedMin);

    void onRunFinished(RunRecord record);
}
