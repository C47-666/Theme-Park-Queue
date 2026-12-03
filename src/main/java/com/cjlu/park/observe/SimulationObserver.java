package com.cjlu.park.observe;

import com.cjlu.park.domain.Ride;
import com.cjlu.park.domain.Visitor;
import com.cjlu.park.persist.RunRecord;

import java.util.List;

/**
 * Observation interface. Because the engine only knows this interface, new
 * metrics or new output formats never require a change to the engine.
 *
 * <p>The ride-aware callbacks were added for the operations dashboard. They have
 * default implementations that forward to the original two-argument form, so the
 * console reporter written for Project 1 keeps working unchanged.</p>
 */
public interface SimulationObserver {

    /**
     * Called once for every simulated minute, before anything happens in it.
     * Collectors use it as a time stamp for events that do not carry a minute of
     * their own, such as a boarding.
     */
    default void onMinuteStarted(int minute) {
    }

    void onVisitorArrived(Visitor visitor);

    void onBatchLoaded(Ride ride, List<Visitor> batch);

    void onVisitorLeftQueue(Visitor visitor, int waitedMin);

    void onRunFinished(RunRecord record);

    /** A guest left the queue because it boarded the ride. */
    default void onVisitorBoarded(Ride ride, Visitor visitor, int waitedMin) {
        onVisitorLeftQueue(visitor, waitedMin);
    }

    /** A guest gave up waiting and left the queue without riding. */
    default void onVisitorAbandoned(Ride ride, Visitor visitor, int waitedMin) {
        onVisitorLeftQueue(visitor, waitedMin);
    }
}
