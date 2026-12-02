package com.cjlu.park.policy;

import com.cjlu.park.engine.RandomSource;

/**
 * Arrivals follow a Poisson process, which produces the bursty pattern seen at
 * a real park gate. Implemented with Knuth's algorithm.
 */
public class PoissonArrival implements ArrivalStrategy {

    @Override
    public int arrivalsAt(int minute, int ratePerMinute, RandomSource random) {
        if (ratePerMinute <= 0) {
            return 0;
        }
        double limit = Math.exp(-ratePerMinute);
        double product = 1.0;
        int count = 0;
        do {
            count++;
            product *= random.nextDouble();
        } while (product > limit);
        return count - 1;
    }

    @Override
    public String name() {
        return "Poisson";
    }
}
