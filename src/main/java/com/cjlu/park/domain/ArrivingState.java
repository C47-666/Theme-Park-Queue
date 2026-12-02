package com.cjlu.park.domain;

/**
 * The guest has entered the park but is not waiting for any ride yet. The
 * engine resolves which ride to join, because only the engine can see the whole
 * park and its admission rules.
 */
public class ArrivingState implements VisitorState {

    @Override
    public VisitorState tick(Visitor visitor, int minute) {
        return this;
    }

    @Override
    public String name() {
        return "Arriving";
    }
}
