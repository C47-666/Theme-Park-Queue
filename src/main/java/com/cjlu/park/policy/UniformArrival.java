package com.cjlu.park.policy;

import com.cjlu.park.engine.RandomSource;

/** Every minute sees the same number of arrivals, with a small random jitter. */
public class UniformArrival implements ArrivalStrategy {

    @Override
    public int arrivalsAt(int minute, int ratePerMinute, RandomSource random) {
        if (ratePerMinute <= 0) {
            return 0;
        }
        int jitter = random.nextInt(3) - 1;
        return Math.max(0, ratePerMinute + jitter);
    }

    @Override
    public String name() {
        return "Uniform";
    }
}
