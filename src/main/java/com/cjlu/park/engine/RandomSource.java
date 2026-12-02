package com.cjlu.park.engine;

/**
 * All randomness in the simulator goes through this interface, so that a run
 * can be reproduced exactly by reusing its seed.
 */
public interface RandomSource {

    /** @return a value in [0, bound). */
    int nextInt(int bound);

    /** @return a value in [0.0, 1.0). */
    double nextDouble();
}
