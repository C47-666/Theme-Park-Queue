package com.cjlu.park.engine;

/**
 * The simulated clock: a plain integer minute counter. It never reads wall
 * clock time, which is what makes a run reproducible and testable.
 */
public class SimulationClock {

    private int minute;

    public SimulationClock(int startMinute) {
        this.minute = startMinute;
    }

    public int now() {
        return minute;
    }

    public void advance(int minutes) {
        if (minutes < 0) {
            throw new IllegalArgumentException("cannot move the clock backwards");
        }
        minute += minutes;
    }

    public void reset(int minute) {
        this.minute = minute;
    }
}
