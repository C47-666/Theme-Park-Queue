package com.cjlu.park;

import com.cjlu.park.ui.ConsoleUI;

/**
 * Entry point. Deliberately does nothing except hand control to the console
 * interface, so that a different front end could replace it without touching
 * anything else.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        new ConsoleUI().run();
    }
}
