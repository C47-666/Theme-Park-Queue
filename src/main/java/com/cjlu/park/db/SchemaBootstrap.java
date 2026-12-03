package com.cjlu.park.db;

import com.cjlu.park.dao.RideDao;
import com.cjlu.park.model.RideDefinition;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Creates the schema on first start and fills the ride table with the four rides
 * the park opens with. Running it again is harmless, which is what makes the
 * application start with no manual database setup at all.
 */
public final class SchemaBootstrap {

    private static final String CREATE_RIDES =
            "CREATE TABLE rides ("
            + " ride_id INTEGER NOT NULL GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1),"
            + " name VARCHAR(60) NOT NULL,"
            + " ride_type VARCHAR(16) NOT NULL,"
            + " capacity INTEGER NOT NULL,"
            + " dwell_min INTEGER NOT NULL,"
            + " min_height_cm INTEGER NOT NULL,"
            + " premium SMALLINT NOT NULL,"
            + " is_open SMALLINT NOT NULL,"
            + " open_minute INTEGER NOT NULL,"
            + " close_minute INTEGER NOT NULL,"
            + " CONSTRAINT pk_rides PRIMARY KEY (ride_id),"
            + " CONSTRAINT uq_rides_name UNIQUE (name),"
            + " CONSTRAINT ck_rides_capacity CHECK (capacity >= 1),"
            + " CONSTRAINT ck_rides_dwell CHECK (dwell_min >= 1))";

    private static final String CREATE_RUNS =
            "CREATE TABLE runs ("
            + " run_id VARCHAR(40) NOT NULL,"
            + " park_name VARCHAR(60) NOT NULL,"
            + " policy_name VARCHAR(40) NOT NULL,"
            + " arrival_name VARCHAR(40) NOT NULL,"
            + " seed BIGINT NOT NULL,"
            + " open_minute INTEGER NOT NULL,"
            + " close_minute INTEGER NOT NULL,"
            + " arrival_rate INTEGER NOT NULL,"
            + " finished_at TIMESTAMP NOT NULL,"
            + " arrivals INTEGER NOT NULL,"
            + " average_wait DOUBLE NOT NULL,"
            + " max_wait INTEGER NOT NULL,"
            + " rides_completed INTEGER NOT NULL,"
            + " left_without_riding INTEGER NOT NULL,"
            + " CONSTRAINT pk_runs PRIMARY KEY (run_id))";

    private static final String CREATE_RIDE_RESULTS =
            "CREATE TABLE ride_results ("
            + " result_id INTEGER NOT NULL GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1),"
            + " run_id VARCHAR(40) NOT NULL,"
            + " ride_name VARCHAR(60) NOT NULL,"
            + " boarded INTEGER NOT NULL,"
            + " abandoned INTEGER NOT NULL,"
            + " wait_samples INTEGER NOT NULL,"
            + " total_wait BIGINT NOT NULL,"
            + " max_wait INTEGER NOT NULL,"
            + " utilisation DOUBLE NOT NULL,"
            + " CONSTRAINT pk_ride_results PRIMARY KEY (result_id),"
            + " CONSTRAINT fk_ride_results_run FOREIGN KEY (run_id) REFERENCES runs (run_id)"
            + " ON DELETE CASCADE)";

    private static final String CREATE_RUN_BUCKETS =
            "CREATE TABLE run_buckets ("
            + " run_id VARCHAR(40) NOT NULL,"
            + " bucket_index INTEGER NOT NULL,"
            + " arrivals INTEGER NOT NULL,"
            + " boarded INTEGER NOT NULL,"
            + " abandoned INTEGER NOT NULL,"
            + " wait_samples INTEGER NOT NULL,"
            + " total_wait BIGINT NOT NULL,"
            + " CONSTRAINT pk_run_buckets PRIMARY KEY (run_id, bucket_index),"
            + " CONSTRAINT fk_run_buckets_run FOREIGN KEY (run_id) REFERENCES runs (run_id)"
            + " ON DELETE CASCADE)";

    private final Database database;
    private final RideDao rideDao;

    public SchemaBootstrap(Database database, RideDao rideDao) {
        this.database = database;
        this.rideDao = rideDao;
    }

    /** Creates whatever is missing and seeds the default rides once. */
    public void ensureSchema() {
        try (Connection connection = database.openConnection()) {
            if (!tableExists(connection, "RIDES")) {
                execute(connection, CREATE_RIDES);
            } else {
                // A database created by an earlier version has no operating
                // window yet; adding the columns keeps the upgrade manual-free.
                addColumnIfMissing(connection, "RIDES", "OPEN_MINUTE",
                        "ALTER TABLE rides ADD COLUMN open_minute INTEGER NOT NULL DEFAULT 0");
                addColumnIfMissing(connection, "RIDES", "CLOSE_MINUTE",
                        "ALTER TABLE rides ADD COLUMN close_minute INTEGER NOT NULL DEFAULT 1440");
            }
            if (!tableExists(connection, "RUNS")) {
                execute(connection, CREATE_RUNS);
            }
            if (!tableExists(connection, "RUN_BUCKETS")) {
                execute(connection, CREATE_RUN_BUCKETS);
            }
            if (!tableExists(connection, "RIDE_RESULTS")) {
                execute(connection, CREATE_RIDE_RESULTS);
                execute(connection, "CREATE INDEX idx_ride_results_run"
                        + " ON ride_results (run_id)");
            }
        } catch (SQLException e) {
            throw new DatabaseException("could not prepare the database schema", e);
        }
        seedDefaultRides();
    }

    /**
     * A fresh database has no rides, and a park with no rides cannot be
     * simulated, so the four standard rides are inserted once.
     */
    private void seedDefaultRides() {
        if (rideDao.count() > 0) {
            return;
        }
        for (RideDefinition ride : RideDefinition.defaults()) {
            rideDao.insert(ride);
        }
    }

    private void addColumnIfMissing(Connection connection, String table, String column,
                                    String sql) throws SQLException {
        if (!columnExists(connection, table, column)) {
            execute(connection, sql);
        }
    }

    private boolean columnExists(Connection connection, String table, String column)
            throws SQLException {
        DatabaseMetaData meta = connection.getMetaData();
        try (ResultSet rows = meta.getColumns(null, null, table, column)) {
            return rows.next();
        }
    }

    private boolean tableExists(Connection connection, String table) throws SQLException {
        DatabaseMetaData meta = connection.getMetaData();
        try (ResultSet rows = meta.getTables(null, null, table, new String[]{"TABLE"})) {
            return rows.next();
        }
    }

    private void execute(Connection connection, String sql) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate(sql);
        }
    }
}
