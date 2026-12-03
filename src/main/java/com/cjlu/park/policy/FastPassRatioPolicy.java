package com.cjlu.park.policy;

import com.cjlu.park.domain.Ride;
import com.cjlu.park.domain.Visitor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Admits a fixed number of fast-lane guests for every regular guest, so that
 * the fast lane cannot starve the ordinary queue.
 *
 * <p>Among fast-lane guests the highest ticket priority goes first, and the
 * same holds for the regular queue, so the policy degrades gracefully when one
 * of the two groups is empty.</p>
 *
 * <p>The counter is kept per ride. One policy object serves every ride in the
 * park, so a single shared counter would let the first ride in the dispatch
 * loop spend the fast-lane quota of the others and make the ratio depend on the
 * order the rides happen to be stored in.</p>
 */
public class FastPassRatioPolicy implements QueuePolicy {

    private final int fastPassPerRegular;
    private final Map<String, Integer> fastLaneServed = new HashMap<>();

    public FastPassRatioPolicy(int fastPassPerRegular) {
        if (fastPassPerRegular < 1) {
            throw new IllegalArgumentException("fastPassPerRegular must be at least 1");
        }
        this.fastPassPerRegular = fastPassPerRegular;
    }

    public int getFastPassPerRegular() {
        return fastPassPerRegular;
    }

    @Override
    public Visitor selectNext(Ride ride) {
        List<Visitor> queue = ride.getQueue();

        boolean fastLaneDue = served(ride) < fastPassPerRegular;
        Visitor candidate = fastLaneDue
                ? best(queue, ride, true)
                : best(queue, ride, false);

        if (candidate == null) {
            // The preferred lane is empty, so fall back to the other one rather
            // than idling the ride.
            candidate = best(queue, ride, !fastLaneDue);
            if (candidate != null) {
                record(ride, candidate);
                return candidate;
            }
            return null;
        }

        record(ride, candidate);
        return candidate;
    }

    private int served(Ride ride) {
        return fastLaneServed.getOrDefault(ride.getName(), 0);
    }

    private void record(Ride ride, Visitor visitor) {
        if (visitor.getTicket().canUseFastLane()) {
            fastLaneServed.put(ride.getName(), served(ride) + 1);
        } else {
            fastLaneServed.put(ride.getName(), 0);
        }
    }

    @Override
    public void reset() {
        fastLaneServed.clear();
    }

    private Visitor best(List<Visitor> queue, Ride ride, boolean fastLane) {
        Visitor best = null;
        for (Visitor visitor : queue) {
            if (!visitor.canEnter(ride)) {
                continue;
            }
            if (visitor.getTicket().canUseFastLane() != fastLane) {
                continue;
            }
            if (best == null || visitor.getTicket().getPriority() > best.getTicket().getPriority()) {
                best = visitor;
            }
        }
        return best;
    }

    @Override
    public String name() {
        return "FastPassRatio(" + fastPassPerRegular + ":1)";
    }

    @Override
    public String displayName() {
        return "FastPass ratio (" + fastPassPerRegular + ":1)";
    }
}
