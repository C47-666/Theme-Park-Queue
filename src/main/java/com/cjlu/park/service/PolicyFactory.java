package com.cjlu.park.service;

import com.cjlu.park.policy.ArrivalStrategy;
import com.cjlu.park.policy.FastPassRatioPolicy;
import com.cjlu.park.policy.FifoPolicy;
import com.cjlu.park.policy.PoissonArrival;
import com.cjlu.park.policy.QueuePolicy;
import com.cjlu.park.policy.UniformArrival;
import com.cjlu.park.policy.VipFirstPolicy;

import java.util.List;

/**
 * Maps the labels shown in the user interface back to strategy objects. Without
 * this class the GUI and the console would each need their own if-else chain,
 * and adding a policy would mean changing both of them.
 */
public final class PolicyFactory {

    public static final String FIFO = "First come, first served";
    public static final String FAST_PASS = "FastPass ratio";
    public static final String VIP_FIRST = "VIP first";

    public static final String UNIFORM = "Uniform";
    public static final String POISSON = "Poisson";

    private PolicyFactory() {
    }

    public static List<String> queuePolicyLabels() {
        return List.of(FIFO, FAST_PASS, VIP_FIRST);
    }

    public static List<String> arrivalLabels() {
        return List.of(UNIFORM, POISSON);
    }

    /**
     * @param fastPassPerRegular fast-lane guests admitted per regular guest; only
     *                           used by {@link #FAST_PASS}
     */
    public static QueuePolicy createQueuePolicy(String label, int fastPassPerRegular) {
        if (VIP_FIRST.equals(label)) {
            return new VipFirstPolicy();
        }
        if (FAST_PASS.equals(label)) {
            return new FastPassRatioPolicy(Math.max(1, fastPassPerRegular));
        }
        return new FifoPolicy();
    }

    public static ArrivalStrategy createArrival(String label) {
        return POISSON.equals(label) ? new PoissonArrival() : new UniformArrival();
    }
}
