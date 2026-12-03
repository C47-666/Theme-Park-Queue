package com.cjlu.park.dao;

import com.cjlu.park.db.Database;
import com.cjlu.park.db.DatabaseException;
import com.cjlu.park.model.RideDefinition;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** JDBC implementation of {@link RideDao} against the embedded Derby database. */
public class JdbcRideDao implements RideDao {

    private static final String COLUMNS =
            "ride_id, name, ride_type, capacity, dwell_min, min_height_cm, premium, is_open,"
                    + " open_minute, close_minute";

    private final Database database;

    public JdbcRideDao(Database database) {
        this.database = database;
    }

    @Override
    public List<RideDefinition> findAll() {
        String sql = "SELECT " + COLUMNS + " FROM rides ORDER BY name";
        List<RideDefinition> rides = new ArrayList<>();
        try (Connection connection = database.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                rides.add(map(rows));
            }
        } catch (SQLException e) {
            throw new DatabaseException("could not read the rides", e);
        }
        return rides;
    }

    @Override
    public Optional<RideDefinition> findByName(String name) {
        String sql = "SELECT " + COLUMNS + " FROM rides WHERE name = ?";
        try (Connection connection = database.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? Optional.of(map(rows)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("could not read the ride " + name, e);
        }
    }

    @Override
    public Optional<RideDefinition> findById(int rideId) {
        String sql = "SELECT " + COLUMNS + " FROM rides WHERE ride_id = ?";
        try (Connection connection = database.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, rideId);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? Optional.of(map(rows)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("could not read ride " + rideId, e);
        }
    }

    @Override
    public RideDefinition insert(RideDefinition ride) {
        String sql = "INSERT INTO rides (name, ride_type, capacity, dwell_min, min_height_cm,"
                + " premium, is_open, open_minute, close_minute) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = database.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql,
                     Statement.RETURN_GENERATED_KEYS)) {
            bind(statement, ride);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return ride.withId(keys.getInt(1));
                }
            }
            // Derby returns generated keys for identity columns; the lookup is a
            // safety net for drivers that do not.
            return findByName(ride.getName()).orElseThrow(
                    () -> new DatabaseException("the ride was saved but cannot be read back"));
        } catch (SQLException e) {
            throw translate("could not save the ride " + ride.getName(), e);
        }
    }

    @Override
    public boolean update(RideDefinition ride) {
        String sql = "UPDATE rides SET name = ?, ride_type = ?, capacity = ?, dwell_min = ?,"
                + " min_height_cm = ?, premium = ?, is_open = ?, open_minute = ?, close_minute = ?"
                + " WHERE ride_id = ?";
        try (Connection connection = database.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, ride);
            statement.setInt(10, ride.getRideId());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw translate("could not update the ride " + ride.getName(), e);
        }
    }

    @Override
    public boolean delete(int rideId) {
        String sql = "DELETE FROM rides WHERE ride_id = ?";
        try (Connection connection = database.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, rideId);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("could not delete ride " + rideId, e);
        }
    }

    @Override
    public int count() {
        try (Connection connection = database.openConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT COUNT(*) FROM rides");
             ResultSet rows = statement.executeQuery()) {
            return rows.next() ? rows.getInt(1) : 0;
        } catch (SQLException e) {
            throw new DatabaseException("could not count the rides", e);
        }
    }

    private void bind(PreparedStatement statement, RideDefinition ride) throws SQLException {
        statement.setString(1, ride.getName());
        statement.setString(2, ride.getType());
        statement.setInt(3, ride.getCapacity());
        statement.setInt(4, ride.getDwellMin());
        statement.setInt(5, ride.getMinHeightCm());
        statement.setInt(6, ride.isPremium() ? 1 : 0);
        statement.setInt(7, ride.isOpen() ? 1 : 0);
        statement.setInt(8, ride.getOpenMinute());
        statement.setInt(9, ride.getCloseMinute());
    }

    private RideDefinition map(ResultSet rows) throws SQLException {
        return new RideDefinition(
                rows.getInt("ride_id"),
                rows.getString("name"),
                rows.getString("ride_type"),
                rows.getInt("capacity"),
                rows.getInt("dwell_min"),
                rows.getInt("min_height_cm"),
                rows.getInt("premium") == 1,
                rows.getInt("is_open") == 1,
                rows.getInt("open_minute"),
                rows.getInt("close_minute"));
    }

    /**
     * Derby reports a duplicate ride name as SQL state 23505. Translating it here
     * lets the GUI show a sentence a user can act on instead of a driver dump.
     */
    private DatabaseException translate(String message, SQLException e) {
        if ("23505".equals(e.getSQLState())) {
            return new DatabaseException("A ride with that name already exists.", e);
        }
        return new DatabaseException(message, e);
    }
}
