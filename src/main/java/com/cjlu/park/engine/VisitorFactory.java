package com.cjlu.park.engine;

import com.cjlu.park.domain.FastPassTicket;
import com.cjlu.park.domain.StandardTicket;
import com.cjlu.park.domain.Ticket;
import com.cjlu.park.domain.Visitor;
import com.cjlu.park.domain.VipPass;

/**
 * The single place where visitors are constructed, so that the ticket mix and
 * the height/patience distributions are defined once.
 */
public class VisitorFactory {

    private static final int MIN_HEIGHT_CM = 100;
    private static final int MAX_HEIGHT_CM = 195;
    private static final int MIN_PATIENCE_MIN = 20;
    private static final int MAX_PATIENCE_MIN = 60;
    private static final int MIN_PLANNED_RIDES = 2;
    private static final int MAX_PLANNED_RIDES = 4;

    private int nextId = 1;

    /** Ticket mix: 10% VIP, 30% FastPass, 60% Standard. */
    public Visitor create(int minute, RandomSource random) {
        int roll = random.nextInt(10);
        Ticket ticket;
        if (roll == 0) {
            ticket = new VipPass();
        } else if (roll < 4) {
            ticket = new FastPassTicket(minute, minute + 120);
        } else {
            ticket = new StandardTicket();
        }

        int height = MIN_HEIGHT_CM + random.nextInt(MAX_HEIGHT_CM - MIN_HEIGHT_CM + 1);
        int patience = MIN_PATIENCE_MIN
                + random.nextInt(MAX_PATIENCE_MIN - MIN_PATIENCE_MIN + 1);

        int planned = MIN_PLANNED_RIDES
                + random.nextInt(MAX_PLANNED_RIDES - MIN_PLANNED_RIDES + 1);

        return new Visitor(nextId++, height, minute, patience, ticket, planned);
    }
}
