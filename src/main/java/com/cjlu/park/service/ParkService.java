package com.cjlu.park.service;

import com.cjlu.park.dao.RideDao;
import com.cjlu.park.db.Database;
import com.cjlu.park.db.SchemaBootstrap;
import com.cjlu.park.domain.Ride;
import com.cjlu.park.domain.RideFactory;
import com.cjlu.park.engine.Park;
import com.cjlu.park.model.RideDefinition;

import java.util.List;
import java.util.Optional;

/**
 * Business rules around the rides of the park: what is stored, what may be
 * changed, and how the stored rows are turned into a park the engine can
 * simulate. The GUI never talks to the DAO directly, so these rules cannot be
 * bypassed by a screen.
 */
public class ParkService {

    private final RideDao rideDao;

    public ParkService(Database database, RideDao rideDao) {
        this.rideDao = rideDao;
        new SchemaBootstrap(database, rideDao).ensureSchema();
    }

    public List<RideDefinition> listRides() {
        return rideDao.findAll();
    }

    public Optional<RideDefinition> findRide(String name) {
        return rideDao.findByName(name);
    }

    public int rideCount() {
        return rideDao.count();
    }

    /**
     * Adds a ride after checking that no other ride already uses the name. Derby
     * would reject the duplicate as well, but this check produces the message the
     * user sees, instead of a constraint-violation error.
     */
    public RideDefinition addRide(RideDefinition ride) {
        requireUniqueName(ride.getName(), 0);
        return rideDao.insert(ride);
    }

    public boolean updateRide(RideDefinition ride) {
        if (!ride.isPersisted()) {
            throw new IllegalArgumentException("this ride has not been saved yet");
        }
        requireUniqueName(ride.getName(), ride.getRideId());
        return rideDao.update(ride);
    }

    /**
     * Removes a ride. The last ride cannot be deleted, because a park without
     * rides cannot be simulated and the setup screen would become unusable.
     */
    public boolean deleteRide(int rideId) {
        if (rideDao.count() <= 1) {
            throw new IllegalStateException("The park must keep at least one ride.");
        }
        return rideDao.delete(rideId);
    }

    /** Builds the park the engine simulates from the stored ride rows. */
    public Park loadPark(String parkName) {
        Park park = new Park(parkName);
        for (Ride ride : RideFactory.createAll(rideDao.findAll())) {
            park.addRide(ride);
        }
        park.addStandardAdmissionRules();
        return park;
    }

    private void requireUniqueName(String name, int ownId) {
        Optional<RideDefinition> existing = rideDao.findByName(name);
        if (existing.isPresent() && existing.get().getRideId() != ownId) {
            throw new IllegalArgumentException("A ride called \"" + name + "\" already exists.");
        }
    }
}
