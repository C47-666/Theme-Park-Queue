package com.cjlu.park.engine;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** FR-5 / C4: the same seed must always reproduce the same run. */
public class SeededRandomSourceTest {

    @Test
    public void sameSeedProducesSameSequence() {
        RandomSource a = new SeededRandomSource(42L);
        RandomSource b = new SeededRandomSource(42L);
        for (int i = 0; i < 50; i++) {
            assertEquals(a.nextInt(1000), b.nextInt(1000));
        }
    }

    @Test
    public void differentSeedsProduceDifferentSequences() {
        RandomSource a = new SeededRandomSource(1L);
        RandomSource b = new SeededRandomSource(2L);
        int differences = 0;
        for (int i = 0; i < 50; i++) {
            if (a.nextInt(1000) != b.nextInt(1000)) {
                differences++;
            }
        }
        assertTrue("expected the two seeds to diverge", differences > 0);
    }
}
