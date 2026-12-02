package com.cjlu.park.gui;

/** Implemented by screens that have to reload data every time they are opened. */
public interface Refreshable {

    void onShow();
}
