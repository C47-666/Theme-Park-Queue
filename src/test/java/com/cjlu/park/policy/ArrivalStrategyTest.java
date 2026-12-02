package com.cjlu.park.policy;

import com.cjlu.park.engine.RandomSource;
import com.cjlu.park.engine.SeededRandomSource;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** FR-7: the arrival pattern controls how busy the park gets. */
public class ArrivalStrategyTest {

    @Test
    public void uniformArrivalAveragesTheConfiguredRate() {
        RandomSource random = new SeededRandomSource(11L);
        UniformArrival strategy = new UniformArrival();

        int total = 0;
        int minutes = 2000;
        for (int minute = 0; minute < minutes; minute++) {
            total += strategy.arrivalsAt(minute, 10, random);
        }

        assertEquals(10.0, total / (double) minutes, 0.5);
    }

    @Test
    public void poissonArrivalAveragesTheConfiguredRate() {
        RandomSource random = new SeededRandomSource(13L);
        PoissonArrival strategy = new PoissonArrival();

        int total = 0;
        int minutes = 5000;
        for (int minute = 0; minute < minutes; minute++) {
            total += strategy.arrivalsAt(minute, 10, random);
        }

        assertEquals(10.0, total / (double) minutes, 1.0);
    }

    @Test
    public void poissonArrivalIsBursty() {
        RandomSource random = new SeededRandomSource(17L);
        PoissonArrival strategy = new PoissonArrival();

        int quiet = 0;
        int busy = 0;
        for (int minute = 0; minute < 5000; minute++) {
            int arrivals = strategy.arrivalsAt(minute, 10, random);
            if (arrivals < 5) {
                quiet++;
            }
            if (arrivals > 15) {
                busy++;
            }
        }

        assertTrue("a Poisson process should have both quiet and busy minutes",
                quiet > 0 && busy > 0);
    }

    @Test
    public void aZeroRateProducesNoArrivals() {
        RandomSource random = new SeededRandomSource(19L);

        assertEquals(0, new UniformArrival().arrivalsAt(0, 0, random));
        assertEquals(0, new PoissonArrival().arrivalsAt(0, 0, random));
    }
}
