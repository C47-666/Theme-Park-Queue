package com.cjlu.park.policy;

import com.cjlu.park.domain.Ride;
import com.cjlu.park.domain.Visitor;

/**
 * Decides which waiting visitor boards next. Making this a strategy is what
 * allows policies to be added and compared without editing Ride.
 */
public interface QueuePolicy {

    /**
     * @return the visitor that should board next, or {@code null} when the
     *         queue contains nobody who may board.
     */
    Visitor selectNext(Ride ride);

    String name();

    /**
     * Label used by the interface and stored with each run. Keeping it separate
     * from {@link #name()} means the technical name stays stable for comparisons
     * while the user sees wording that makes sense to them.
     */
    default String displayName() {
        return name();
    }

    /**
     * Clears any state the policy keeps between departures. The engine calls
     * this when a run starts, so a policy object can safely be reused for a
     * second day without carrying the first day's counters into it.
     */
    default void reset() {
        // Stateless policies have nothing to do.
    }
}
