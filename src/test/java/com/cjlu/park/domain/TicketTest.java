package com.cjlu.park.domain;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** FR-7 / FR-11: ticket priority and validity must be polymorphic. */
public class TicketTest {

    private final Ride familyRide = new FamilyRide("Carousel", 20, 3, 0);
    private final Ride premiumRide = new ThrillRide("Sky Drop", 8, 4, 140, true);

    @Test
    public void standardTicketHasLowestPriority() {
        assertEquals(1, new StandardTicket().getPriority());
        assertFalse(new StandardTicket().canUseFastLane());
    }

    @Test
    public void fastPassOutranksStandard() {
        assertTrue(new FastPassTicket(0, 60).getPriority()
                > new StandardTicket().getPriority());
    }

    @Test
    public void vipOutranksFastPass() {
        assertTrue(new VipPass().getPriority()
                > new FastPassTicket(0, 60).getPriority());
    }

    @Test
    public void standardTicketIsRejectedByPremiumRide() {
        assertFalse(new StandardTicket().isValidFor(premiumRide));
        assertTrue(new StandardTicket().isValidFor(familyRide));
    }

    @Test
    public void vipTicketIsValidEverywhere() {
        assertTrue(new VipPass().isValidFor(premiumRide));
        assertTrue(new VipPass().isValidFor(familyRide));
    }

    @Test
    public void fastPassWindowIsRespected() {
        FastPassTicket ticket = new FastPassTicket(100, 160);
        assertFalse(ticket.isWithinWindow(99));
        assertTrue(ticket.isWithinWindow(130));
        assertFalse(ticket.isWithinWindow(161));
    }
}
