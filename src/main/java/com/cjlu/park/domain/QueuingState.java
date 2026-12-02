package com.cjlu.park.domain;

/**
 * The guest is waiting in a ride queue. This state owns the patience rule: a
 * guest that has waited longer than its own tolerance gives up.
 */
public class QueuingState implements VisitorState {

    @Override
    public VisitorState tick(Visitor visitor, int minute) {
        int waited = minute - visitor.getQueuedSince();
        if (waited >= visitor.getPatienceMin()) {
            return new DoneState();
        }
        return this;
    }

    @Override
    public String name() {
        return "Queuing";
    }
}
