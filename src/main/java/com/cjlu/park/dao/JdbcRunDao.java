package com.cjlu.park.dao;

import com.cjlu.park.db.Database;
import com.cjlu.park.db.DatabaseException;
import com.cjlu.park.engine.RunConfig;
import com.cjlu.park.model.RideStats;
import com.cjlu.park.model.RunSummary;
import com.cjlu.park.model.TimeBucket;
import com.cjlu.park.persist.RunRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * JDBC implementation of {@link RunDao}.
 *
 * <p>A run is one header row in {@code runs} plus one row per ride in
 * {@code ride_results}. Both are written inside a single transaction: a run that
 * half-saved would show up in the history with missing ride figures, which is
 * worse than not being saved at all.</p>
 */
public class JdbcRunDao implements RunDao {

    private static final String INSERT_RUN =
            "INSERT INTO runs (run_id, park_name, policy_name, arrival_name, seed, open_minute,"
            + " close_minute, arrival_rate, finished_at, arrivals, average_wait, max_wait,"
            + " rides_completed, left_without_riding)"
            + " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String INSERT_RESULT =
            "INSERT INTO ride_results (run_id, ride_name, boarded, abandoned, wait_samples,"
            + " total_wait, max_wait, utilisation) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String INSERT_BUCKET =
            "INSERT INTO run_buckets (run_id, bucket_index, arrivals, boarded, abandoned,"
            + " wait_samples, total_wait) VALUES (?, ?, ?, ?, ?, ?, ?)";

    private static final String SELECT_BUCKET =
            "SELECT bucket_index, arrivals, boarded, abandoned, wait_samples, total_wait"
            + " FROM run_buckets WHERE run_id = ? ORDER BY bucket_index";

    private static final String SELECT_RUN =
            "SELECT run_id, park_name, policy_name, arrival_name, seed, open_minute, close_minute,"
            + " arrival_rate, finished_at, arrivals, average_wait, max_wait, rides_completed,"
            + " left_without_riding FROM runs";

    private static final String SELECT_RESULT =
            "SELECT ride_name, boarded, abandoned, wait_samples, total_wait, max_wait, utilisation"
            + " FROM ride_results WHERE run_id = ? ORDER BY ride_name";

    private final Database database;

    public JdbcRunDao(Database database) {
        this.database = database;
    }

    @Override
    public void save(RunRecord record) {
        try (Connection connection = database.openConnection()) {
            boolean autoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                insertRun(connection, record);
                insertRideResults(connection, record);
                insertBuckets(connection, record);
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw new DatabaseException("could not save run " + record.getRunId(), e);
            } finally {
                connection.setAutoCommit(autoCommit);
            }
        } catch (SQLException e) {
            throw new DatabaseException("could not connect to save run " + record.getRunId(), e);
        }
    }

    private void insertRun(Connection connection, RunRecord record) throws SQLException {
        RunConfig config = record.getConfig();
        try (PreparedStatement statement = connection.prepareStatement(INSERT_RUN)) {
            statement.setString(1, record.getRunId());
            statement.setString(2, config.getParkName());
            statement.setString(3, record.getPolicyName());
            statement.setString(4, record.getArrivalName());
            statement.setLong(5, record.getSeed());
            statement.setInt(6, config.getOpenMinute());
            statement.setInt(7, config.getCloseMinute());
            statement.setInt(8, config.getArrivalRatePerMinute());
            statement.setTimestamp(9, Timestamp.valueOf(record.getFinishedAt()));
            statement.setInt(10, (int) record.stat("arrivals"));
            statement.setDouble(11, record.stat("averageWait"));
            statement.setInt(12, (int) record.stat("maxWait"));
            statement.setInt(13, (int) record.stat("ridesCompleted"));
            statement.setInt(14, (int) record.stat("leftWithoutRiding"));
            statement.executeUpdate();
        }
    }

    private void insertRideResults(Connection connection, RunRecord record) throws SQLException {
        if (record.getRideStats().isEmpty()) {
            return;
        }
        try (PreparedStatement statement = connection.prepareStatement(INSERT_RESULT)) {
            for (RideStats stats : record.getRideStats().values()) {
                statement.setString(1, record.getRunId());
                statement.setString(2, stats.getRideName());
                statement.setInt(3, stats.getBoarded());
                statement.setInt(4, stats.getAbandoned());
                statement.setInt(5, stats.getSamples());
                statement.setLong(6, stats.getTotalWait());
                statement.setInt(7, stats.getMaxWait());
                statement.setDouble(8, stats.getUtilisation());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private void insertBuckets(Connection connection, RunRecord record) throws SQLException {
        if (record.getIntervals().isEmpty()) {
            return;
        }
        try (PreparedStatement statement = connection.prepareStatement(INSERT_BUCKET)) {
            for (TimeBucket bucket : record.getIntervals()) {
                statement.setString(1, record.getRunId());
                statement.setInt(2, bucket.getIndex());
                statement.setInt(3, bucket.getArrivals());
                statement.setInt(4, bucket.getBoarded());
                statement.setInt(5, bucket.getAbandoned());
                statement.setInt(6, bucket.getWaitSamples());
                statement.setLong(7, bucket.getTotalWait());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    @Override
    public List<RunSummary> findAll() {
        String sql = SELECT_RUN + " ORDER BY finished_at DESC, run_id DESC";
        List<RunSummary> runs = new ArrayList<>();
        try (Connection connection = database.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                runs.add(mapSummary(rows));
            }
        } catch (SQLException e) {
            throw new DatabaseException("could not read the run history", e);
        }
        return runs;
    }

    @Override
    public Optional<RunRecord> findByRunId(String runId) {
        String sql = SELECT_RUN + " WHERE run_id = ?";
        try (Connection connection = database.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, runId);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    return Optional.empty();
                }
                RunSummary summary = mapSummary(rows);
                RunConfig config = new RunConfig(summary.getParkName(), summary.getOpenMinute(),
                        summary.getCloseMinute(), summary.getArrivalRate(), summary.getSeed());
                RunRecord record = new RunRecord(summary.getRunId(), summary.getPolicyName(),
                        summary.getArrivalName(), summary.getSeed(), config,
                        summary.getFinishedAt());
                record.getStats().put("arrivals", (double) summary.getArrivals());
                record.getStats().put("averageWait", summary.getAverageWait());
                record.getStats().put("maxWait", (double) summary.getMaxWait());
                record.getStats().put("ridesCompleted", (double) summary.getRidesCompleted());
                record.getStats().put("leftWithoutRiding",
                        (double) summary.getLeftWithoutRiding());
                loadRideStats(connection, record);
                loadBuckets(connection, record);
                return Optional.of(record);
            }
        } catch (SQLException e) {
            throw new DatabaseException("could not read run " + runId, e);
        }
    }

    private void loadRideStats(Connection connection, RunRecord record) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SELECT_RESULT)) {
            statement.setString(1, record.getRunId());
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    RideStats stats = new RideStats(
                            rows.getString("ride_name"),
                            rows.getInt("boarded"),
                            rows.getInt("abandoned"),
                            rows.getInt("wait_samples"),
                            rows.getLong("total_wait"),
                            rows.getInt("max_wait"),
                            rows.getDouble("utilisation"));
                    record.getRideStats().put(stats.getRideName(), stats);
                }
            }
        }
    }

    private void loadBuckets(Connection connection, RunRecord record) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SELECT_BUCKET)) {
            statement.setString(1, record.getRunId());
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    record.getIntervals().add(new TimeBucket(
                            rows.getInt("bucket_index"),
                            rows.getInt("arrivals"),
                            rows.getInt("boarded"),
                            rows.getInt("abandoned"),
                            rows.getInt("wait_samples"),
                            rows.getLong("total_wait")));
                }
            }
        }
    }

    @Override
    public List<RunRecord> findAllRecords() {
        List<RunRecord> records = new ArrayList<>();
        for (RunSummary summary : findAll()) {
            findByRunId(summary.getRunId()).ifPresent(records::add);
        }
        return records;
    }

    @Override
    public Map<String, Double> averageWaitByPolicy() {
        String sql = "SELECT policy_name,"
                + " CASE WHEN SUM(arrivals) = 0 THEN 0"
                + " ELSE SUM(average_wait * arrivals) / SUM(arrivals) END AS mean_wait"
                + " FROM runs GROUP BY policy_name ORDER BY mean_wait";
        Map<String, Double> averages = new LinkedHashMap<>();
        try (Connection connection = database.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                averages.put(rows.getString("policy_name"), rows.getDouble("mean_wait"));
            }
        } catch (SQLException e) {
            throw new DatabaseException("could not aggregate the runs", e);
        }
        return averages;
    }

    @Override
    public int count() {
        try (Connection connection = database.openConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT COUNT(*) FROM runs");
             ResultSet rows = statement.executeQuery()) {
            return rows.next() ? rows.getInt(1) : 0;
        } catch (SQLException e) {
            throw new DatabaseException("could not count the runs", e);
        }
    }

    @Override
    public boolean delete(String runId) {
        try (Connection connection = database.openConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM runs WHERE run_id = ?")) {
            statement.setString(1, runId);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("could not delete run " + runId, e);
        }
    }

    private RunSummary mapSummary(ResultSet rows) throws SQLException {
        Timestamp finished = rows.getTimestamp("finished_at");
        LocalDateTime finishedAt = finished == null ? null : finished.toLocalDateTime();
        return new RunSummary(
                rows.getString("run_id"),
                rows.getString("park_name"),
                rows.getString("policy_name"),
                rows.getString("arrival_name"),
                rows.getLong("seed"),
                rows.getInt("open_minute"),
                rows.getInt("close_minute"),
                rows.getInt("arrival_rate"),
                finishedAt,
                rows.getInt("arrivals"),
                rows.getDouble("average_wait"),
                rows.getInt("max_wait"),
                rows.getInt("rides_completed"),
                rows.getInt("left_without_riding"));
    }
}
