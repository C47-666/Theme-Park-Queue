package com.cjlu.park.policy;

import com.cjlu.park.engine.RandomSource;

/** Decides how many visitors enter the park during a given minute. */
public interface ArrivalStrategy {

    int arrivalsAt(int minute, int ratePerMinute, RandomSource random);

    String name();
}
