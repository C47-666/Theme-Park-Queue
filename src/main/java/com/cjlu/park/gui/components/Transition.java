package com.cjlu.park.gui.components;

import javax.swing.JComponent;
import javax.swing.Timer;
import java.util.function.DoubleConsumer;

/**
 * A small eased transition for hover and focus states. Swing has no animation
 * framework of its own, so this drives a 0..1 value on the event thread and
 * repaints the owner until the value settles. One instance per component, no
 * background threads and nothing to shut down.
 */
public final class Transition {

    private final JComponent owner;
    private final DoubleConsumer tick;
    private float value;
    private float target;
    private Timer timer;

    public Transition(JComponent owner, DoubleConsumer tick) {
        this.owner = owner;
        this.tick = tick;
    }

    /** Starts (or reverses) the animation towards {@code target}. */
    public void to(float target) {
        this.target = target;
        if (timer == null) {
            timer = new Timer(16, event -> {
                float difference = this.target - value;
                if (Math.abs(difference) < 0.008f) {
                    value = this.target;
                    ((Timer) event.getSource()).stop();
                } else {
                    value += difference * 0.24f;
                }
                tick.accept(value);
                owner.repaint();
            });
        }
        if (!timer.isRunning()) {
            timer.start();
        }
    }

    /** Jumps straight to a value, used for the resting state before any input. */
    public void set(float value) {
        this.value = Math.max(0f, Math.min(1f, value));
        this.target = this.value;
        if (timer != null) {
            timer.stop();
        }
        tick.accept(this.value);
        owner.repaint();
    }

    /** Current eased value, always between 0 and 1. */
    public float value() {
        return value;
    }
}
