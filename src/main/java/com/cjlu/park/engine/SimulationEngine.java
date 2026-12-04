package com.cjlu.park.engine;

import com.cjlu.park.domain.ArrivingState;
import com.cjlu.park.domain.DoneState;
import com.cjlu.park.domain.QueuingState;
import com.cjlu.park.domain.Ride;
import com.cjlu.park.domain.RidingState;
import com.cjlu.park.domain.Ticket;
import com.cjlu.park.domain.Visitor;
import com.cjlu.park.domain.VisitorState;
import com.cjlu.park.observe.SimulationObserver;
import com.cjlu.park.observe.StatsCollector;
import com.cjlu.park.persist.RunRecord;
import com.cjlu.park.policy.ArrivalStrategy;
import com.cjlu.park.policy.QueuePolicy;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.ArrayList;
import java.util.List;

/**
 * Drives the simulation. It owns the clock, the park, the configuration, the
 * guests and the active strategies, and it notifies its observers. It contains
 * no admission logic of its own and no statistics logic of its own: those live
 * in the admission rules and in the observers.
 */
public class SimulationEngine {

    private static final DateTimeFormatter RUN_ID_FORMAT =
            DateTimeFormatter.ofPattern("MMdd-HHmmss-SSS");
    private static final AtomicInteger RUN_SEQUENCE = new AtomicInteger();

    private final SimulationClock clock;
    private final Park park;
    private final RunConfig config;
    private final ArrivalStrategy arrival;
    private final QueuePolicy policy;
    private final RandomSource random;
    private final VisitorFactory visitorFactory = new VisitorFactory();
    private final StatsCollector stats;

    private final List<Visitor> visitors = new ArrayList<>();
    private final List<SimulationObserver> observers = new ArrayList<>();

    private boolean dayFinished;

    public SimulationEngine(Park park, RunConfig config, ArrivalStrategy arrival,
                            QueuePolicy policy) {
        this.park = park;
        this.config = config;
        this.arrival = arrival;
        this.policy = policy;
        policy.reset();
        this.clock = new SimulationClock(config.getOpenMinute());
        this.random = new SeededRandomSource(config.getSeed());
        this.stats = new StatsCollector(park, config);
        // The statistics collector is always attached, so that runDay() can
        // always return a fully populated record.
        this.observers.add(stats);
    }

    public SimulationClock getClock() {
        return clock;
    }

    public Park getPark() {
        return park;
    }

    public RunConfig getConfig() {
        return config;
    }

    public ArrivalStrategy getArrival() {
        return arrival;
    }

    public QueuePolicy getPolicy() {
        return policy;
    }

    public List<Visitor> getVisitors() {
        return visitors;
    }

    public StatsCollector getStats() {
        return stats;
    }

    public boolean isDayFinished() {
        return dayFinished;
    }

    public void addObserver(SimulationObserver observer) {
        observers.add(observer);
    }

    /** Advances the simulation by the given number of simulated minutes. */
    public void step(int minutes) {
        if (minutes < 0) {
            throw new IllegalArgumentException("cannot step backwards");
        }
        for (int i = 0; i < minutes && !dayFinished; i++) {
            tickOneMinute();
        }
    }

    /**
     * Runs from the current minute to the closing minute and returns the result
     * of the run.
     */
    public RunRecord runDay() {
        while (!dayFinished) {
            tickOneMinute();
        }
        RunRecord record = new RunRecord(nextRunId(), policy.displayName(), arrival.name(),
                config.getSeed(), config);
        for (SimulationObserver observer : new ArrayList<>(observers)) {
            observer.onRunFinished(record);
        }
        return record;
    }

    private void tickOneMinute() {
        int now = clock.now();

        // 0. The daily schedule decides which rides are running this minute.
        // Ride windows are relative to opening time, not to midnight, so a day
        // that starts at minute 540 still opens a ride scheduled for 0.
        for (Ride ride : park.getRides()) {
            ride.setOpen(ride.isWithinSchedule(now - config.getOpenMinute()));
        }

        for (SimulationObserver observer : new ArrayList<>(observers)) {
            observer.onMinuteStarted(now);
        }

        // 1. New guests enter the park (FR-7).
        spawnVisitors(now);

        // 2. Rides advance and release the guests whose trip has finished.
        for (Ride ride : park.getRides()) {
            for (Visitor released : ride.tick()) {
                // A ride is counted when the guest boards, in dispatch(). If it
                // were counted here instead, a guest still on board when the
                // park closes would be reported as never having ridden.
                released.changeState(released.hasCompletedPlan()
                        ? new DoneState() : new ArrivingState());
            }
        }

        // 3. Guests act: decide where to wait, or give up waiting.
        for (Visitor visitor : visitors) {
            VisitorState before = visitor.getState();
            VisitorState after = before.tick(visitor, now);
            if (after == before) {
                if (before instanceof ArrivingState) {
                    chooseRide(visitor, now);
                }
                continue;
            }
            visitor.changeState(after);
            if (before instanceof QueuingState && after instanceof DoneState) {
                abandonQueue(visitor, now);
            }
        }

        // 4. Rides dispatch a batch when they are free (FR-9, FR-10).
        for (Ride ride : park.getRides()) {
            dispatch(ride, now);
        }

        // 5. Time moves on. When the park closes, the day is over.
        clock.advance(1);
        if (clock.now() >= config.getCloseMinute()) {
            closePark(now);
        }
    }

    /** Creates the guests that arrive during this minute. */
    private void spawnVisitors(int minute) {
        int arrivals = arrival.arrivalsAt(minute, config.getArrivalRatePerMinute(), random);
        for (int i = 0; i < arrivals; i++) {
            Visitor visitor = visitorFactory.create(minute, random);
            visitors.add(visitor);
            for (SimulationObserver observer : new ArrayList<>(observers)) {
                observer.onVisitorArrived(visitor);
            }
        }
    }

    /**
     * Picks the ride with the shortest expected wait that this guest may enter.
     * A guest that would have to wait longer than its own tolerance balks and
     * will look again on the next minute (FR-12).
     */
    private void chooseRide(Visitor visitor, int minute) {
        Ride best = null;
        int bestWait = Integer.MAX_VALUE;
        for (Ride ride : park.getRides()) {
            if (!ride.isAccepting(visitor) || !park.accepts(visitor, ride)) {
                continue;
            }
            int wait = ride.estimatedWait();
            if (wait < bestWait) {
                bestWait = wait;
                best = ride;
            }
        }
        if (best == null || bestWait > visitor.getPatienceMin()) {
            return; // balk: keep looking next minute
        }
        best.enqueue(visitor);
        visitor.setTargetRide(best);
        visitor.markQueued(minute);
        visitor.changeState(new QueuingState());
    }

    /** Removes a guest that ran out of patience, and records what it waited. */
    private void abandonQueue(Visitor visitor, int minute) {
        Ride target = visitor.getTargetRide();
        if (target == null) {
            return;
        }
        target.getQueue().remove(visitor);
        int waited = visitor.waitedSoFar(minute);
        visitor.addWait(waited);
        visitor.setTargetRide(null);
        for (SimulationObserver observer : new ArrayList<>(observers)) {
            observer.onVisitorAbandoned(target, visitor, waited);
        }
    }

    /** Fills one departure for the ride, if the ride is free. */
    private void dispatch(Ride ride, int minute) {
        if (ride.getRemainingDwell() > 0 || !ride.isOpen()) {
            return;
        }
        List<Visitor> batch = new ArrayList<>();
        for (int seat = 0; seat < ride.getCapacity(); seat++) {
            Visitor next = policy.selectNext(ride);
            if (next == null) {
                break;
            }
            ride.getQueue().remove(next);
            int waited = next.waitedSoFar(minute);
            next.addWait(waited);
            next.setTargetRide(null);
            next.changeState(new RidingState());
            next.recordRide();
            batch.add(next);
            for (SimulationObserver observer : new ArrayList<>(observers)) {
                observer.onVisitorBoarded(ride, next, waited);
            }
        }
        if (batch.isEmpty()) {
            return;
        }
        ride.loadBatch(batch);
        for (SimulationObserver observer : new ArrayList<>(observers)) {
            observer.onBatchLoaded(ride, batch);
        }
    }

    /** At closing time every remaining guest leaves the park. */
    private void closePark(int minute) {
        for (Visitor visitor : visitors) {
            if (!(visitor.getState() instanceof DoneState)) {
                if (visitor.getState() instanceof QueuingState) {
                    abandonQueue(visitor, minute);
                }
                visitor.changeState(new DoneState());
            }
        }
        dayFinished = true;
    }

    /** A short key that is unique per run; policy, arrival and seed travel with the record. */
    private String nextRunId() {
        return "R" + LocalDateTime.now().format(RUN_ID_FORMAT)
                + "-" + String.format("%02d", RUN_SEQUENCE.incrementAndGet() % 100);
    }

    /** Convenience used by the console interface when listing queues. */
    public int queueLengthOf(Ride ride) {
        return ride.getQueue().size();
    }

    /** Convenience used by the console interface when listing queues. */
    public int estimatedWaitOf(Ride ride) {
        return ride.estimatedWait();
    }

    /** Counts guests currently holding a ticket of the given class. */
    public int countVisitorsWith(Class<? extends Ticket> ticketType) {
        int count = 0;
        for (Visitor visitor : visitors) {
            if (ticketType.isInstance(visitor.getTicket())) {
                count++;
            }
        }
        return count;
    }
}
