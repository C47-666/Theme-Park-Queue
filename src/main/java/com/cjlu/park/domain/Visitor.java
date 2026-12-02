package com.cjlu.park.domain;

/**
 * A simulated guest. Identity data is fixed at creation; the result counters
 * are updated as the visit proceeds.
 */
public class Visitor {

    private final int id;
    private final int heightCm;
    private final int arrivalMinute;
    private final int patienceMin;
    private final Ticket ticket;
    private final int plannedRides;

    private VisitorState state = new ArrivingState();
    private Ride targetRide;
    private int totalWaitMin;
    private int ridesTaken;
    private int queuedSince = -1;

    /** A guest with no fixed plan, used when the plan is not relevant. */
    public Visitor(int id, int heightCm, int arrivalMinute, int patienceMin, Ticket ticket) {
        this(id, heightCm, arrivalMinute, patienceMin, ticket, Integer.MAX_VALUE);
    }

    public Visitor(int id, int heightCm, int arrivalMinute, int patienceMin, Ticket ticket,
                   int plannedRides) {
        this.id = id;
        this.heightCm = heightCm;
        this.arrivalMinute = arrivalMinute;
        this.patienceMin = patienceMin;
        this.ticket = ticket;
        this.plannedRides = plannedRides;
    }

    public int getId() {
        return id;
    }

    public int getHeightCm() {
        return heightCm;
    }

    public int getArrivalMinute() {
        return arrivalMinute;
    }

    public int getPatienceMin() {
        return patienceMin;
    }

    public Ticket getTicket() {
        return ticket;
    }

    public VisitorState getState() {
        return state;
    }

    public Ride getTargetRide() {
        return targetRide;
    }

    public int getTotalWaitMin() {
        return totalWaitMin;
    }

    public int getRidesTaken() {
        return ridesTaken;
    }

    public int getQueuedSince() {
        return queuedSince;
    }

    /** How many rides this guest intends to do before going home. */
    public int getPlannedRides() {
        return plannedRides;
    }

    /** True when this guest satisfies the ride's own height restriction. */
    public boolean isTallEnoughFor(Ride ride) {
        return heightCm >= ride.getMinHeightCm();
    }

    /** True when both the ticket and the height allow this guest to board. */
    public boolean canEnter(Ride ride) {
        return ticket.isValidFor(ride) && isTallEnoughFor(ride);
    }

    public void addWait(int minutes) {
        if (minutes > 0) {
            totalWaitMin += minutes;
        }
    }

    public void recordRide() {
        ridesTaken++;
    }

    public void changeState(VisitorState next) {
        this.state = next;
    }

    /** True once the guest has done everything it came for. */
    public boolean hasCompletedPlan() {
        return ridesTaken >= plannedRides;
    }

    /** Remembers which ride this guest is currently waiting for. */
    public void setTargetRide(Ride ride) {
        this.targetRide = ride;
    }

    /** Marks the minute at which the guest joined its current queue. */
    public void markQueued(int minute) {
        this.queuedSince = minute;
    }

    /** Minutes spent in the current queue, or 0 when not queuing. */
    public int waitedSoFar(int minute) {
        return queuedSince < 0 ? 0 : minute - queuedSince;
    }

    @Override
    public String toString() {
        return "Guest#" + id + "(" + ticket.label() + ")";
    }
}
