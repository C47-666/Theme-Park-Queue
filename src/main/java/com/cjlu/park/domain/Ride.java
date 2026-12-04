package com.cjlu.park.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A ride owns a queue, a capacity per departure, the guests currently on board
 * and a dwell countdown. The subclass decides which restrictions apply; the
 * shared behaviour stays here.
 */
public abstract class Ride {

    private final String name;
    private final int capacity;
    private final int dwellMin;
    private final int minHeightCm;

    private boolean open = true;
    private boolean availableToday = true;
    private int openMinute;
    private int closeMinute = Integer.MAX_VALUE;
    private int remainingDwell;
    private final List<Visitor> queue = new ArrayList<>();
    private final List<Visitor> onBoard = new ArrayList<>();

    protected Ride(String name, int capacity, int dwellMin, int minHeightCm) {
        if (capacity < 1) {
            throw new IllegalArgumentException("capacity must be at least 1");
        }
        if (dwellMin < 1) {
            throw new IllegalArgumentException("dwellMin must be at least 1");
        }
        this.name = name;
        this.capacity = capacity;
        this.dwellMin = dwellMin;
        this.minHeightCm = minHeightCm;
    }

    public String getName() {
        return name;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getDwellMin() {
        return dwellMin;
    }

    public int getMinHeightCm() {
        return minHeightCm;
    }

    public boolean isOpen() {
        return open;
    }

    /** Called by the engine once a minute to open or close the ride. */
    public void setOpen(boolean open) {
        this.open = open;
    }

    /** True when the ride is scheduled to run at all today. */
    public boolean isAvailableToday() {
        return availableToday;
    }

    public void setAvailableToday(boolean availableToday) {
        this.availableToday = availableToday;
    }

    public int getOpenMinute() {
        return openMinute;
    }

    public int getCloseMinute() {
        return closeMinute;
    }

    /**
     * Sets the daily operating window, in minutes from the moment the park
     * opens. A window of 0 to the end of the day means the ride never closes.
     */
    public void setSchedule(int openMinute, int closeMinute) {
        if (openMinute < 0) {
            throw new IllegalArgumentException("a ride cannot open before the park does");
        }
        if (closeMinute <= openMinute) {
            throw new IllegalArgumentException("a ride must close after it opens");
        }
        this.openMinute = openMinute;
        this.closeMinute = closeMinute;
    }

    /** True when the ride is scheduled to be running at that minute since opening. */
    public boolean isWithinSchedule(int minute) {
        return availableToday && minute >= openMinute && minute < closeMinute;
    }

    public int getRemainingDwell() {
        return remainingDwell;
    }

    public List<Visitor> getQueue() {
        return queue;
    }

    public List<Visitor> getOnBoard() {
        return onBoard;
    }

    /** True when this ride reserves part of its capacity for premium guests. */
    public abstract boolean isPremium();

    /** True when the ride is currently able to take a new guest into its queue. */
    public boolean isAccepting(Visitor visitor) {
        return open && remainingDwell == 0 && !queue.contains(visitor);
    }

    public void enqueue(Visitor visitor) {
        if (!queue.contains(visitor)) {
            queue.add(visitor);
        }
    }

    /** Rough estimate of how long a newly arrived guest would wait. */
    public int estimatedWait() {
        if (queue.isEmpty()) {
            return 0;
        }
        int departures = (int) Math.ceil(queue.size() / (double) capacity);
        return departures * dwellMin;
    }

    /** Loads a batch and starts the dwell countdown. */
    public void loadBatch(List<Visitor> batch) {
        if (remainingDwell > 0) {
            throw new IllegalStateException(name + " is still carrying guests");
        }
        queue.removeAll(batch);
        onBoard.clear();
        onBoard.addAll(batch);
        remainingDwell = dwellMin;
    }

    /**
     * Advances the ride by one simulated minute.
     *
     * @return the guests whose ride finished during this minute, or an empty
     *         list when the ride is still running.
     */
    public List<Visitor> tick() {
        if (remainingDwell == 0) {
            return Collections.emptyList();
        }
        remainingDwell--;
        if (remainingDwell > 0) {
            return Collections.emptyList();
        }
        List<Visitor> finished = new ArrayList<>(onBoard);
        onBoard.clear();
        return finished;
    }

    @Override
    public String toString() {
        return name;
    }
}
