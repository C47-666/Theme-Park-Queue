package com.cjlu.park.domain;

/**
 * The guest is on the ride. The ride itself controls how long the trip lasts,
 * so this state simply holds until the engine releases the guest.
 */
public class RidingState implements VisitorState {

    @Override
    public VisitorState tick(Visitor visitor, int minute) {
        return this;
    }

    @Override
    public String name() {
        return "Riding";
    }
}
