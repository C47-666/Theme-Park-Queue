package com.cjlu.park.domain;

/**
 * The visitor lifecycle. Modelling the status as a state object rather than a
 * set of boolean flags makes illegal combinations impossible, and keeps the
 * patience rule in one place instead of spreading it through the engine.
 */
public interface VisitorState {

    /**
     * Applies one simulated minute of this state's behaviour.
     *
     * @param visitor the guest
     * @param minute  the current simulated minute
     * @return the state the visitor is in after this minute; return {@code this}
     *         to remain in the current state
     */
    VisitorState tick(Visitor visitor, int minute);

    String name();
}
