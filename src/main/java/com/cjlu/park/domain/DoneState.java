package com.cjlu.park.domain;

/** The guest has finished the visit and left the park. A terminal state. */
public class DoneState implements VisitorState {

    @Override
    public VisitorState tick(Visitor visitor, int minute) {
        return this;
    }

    @Override
    public String name() {
        return "Done";
    }
}
