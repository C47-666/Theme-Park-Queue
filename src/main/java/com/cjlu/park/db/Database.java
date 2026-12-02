package com.cjlu.park.db;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Single entry point to the embedded Apache Derby database.
 *
 * <p>Derby in embedded mode runs inside the application's own JVM, so there is
 * no database service to start and nothing to configure by hand: the first
 * connection creates the database under {@code db/parkdb}. The URL can still be
 * overridden with the {@code park.db.url} system property, which is what the
 * unit tests use to point the application at a throw-away in-memory database.</p>
 */
public final class Database {

    /** Overrides the whole JDBC URL, e.g. {@code jdbc:derby:memory:test;create=true}. */
    public static final String URL_PROPERTY = "park.db.url";
    /** Overrides only the directory used by the default file database. */
    public static final String DIR_PROPERTY = "park.db.dir";

    private static final String PREFIX = "jdbc:derby:";
    private static final String DEFAULT_DIR = "db/parkdb";

    private static Database defaultInstance;

    private final String url;

    public Database(String url) {
        if (url == null || !url.startsWith(PREFIX)) {
            throw new IllegalArgumentException("not a Derby URL: " + url);
        }
        this.url = url;
        createParentDirectory();
    }

    /** The application-wide database, created on first use. */
    public static synchronized Database getDefault() {
        if (defaultInstance == null) {
            defaultInstance = new Database(defaultUrl());
        }
        return defaultInstance;
    }

    /** Replaces the application-wide database; used by tests to isolate data. */
    public static synchronized void installDefault(Database database) {
        defaultInstance = database;
    }

    private static String defaultUrl() {
        String explicit = System.getProperty(URL_PROPERTY);
        if (explicit != null && !explicit.isBlank()) {
            return explicit;
        }
        return PREFIX + System.getProperty(DIR_PROPERTY, DEFAULT_DIR) + ";create=true";
    }

    public Connection openConnection() throws SQLException {
        return DriverManager.getConnection(url);
    }

    public String getUrl() {
        return url;
    }

    /** Short label for the status bar, e.g. {@code db/parkdb}. */
    public String describe() {
        String body = url.substring(PREFIX.length());
        int options = body.indexOf(';');
        return options < 0 ? body : body.substring(0, options);
    }

    public boolean isInMemory() {
        return url.startsWith(PREFIX + "memory:");
    }

    /**
     * Shuts the embedded engine down so that the database files are flushed.
     * Derby signals a successful shutdown by throwing an SQLException with
     * state 08006, so that exception is expected here and deliberately ignored.
     */
    public void shutdown() {
        String target = baseUrl();
        try {
            DriverManager.getConnection(target + (isInMemory() ? ";drop=true" : ";shutdown=true"));
        } catch (SQLException expected) {
            // 08006 (or 08001 for the memory variant) is the documented success signal.
        }
    }

    private String baseUrl() {
        int options = url.indexOf(';');
        return options < 0 ? url : url.substring(0, options);
    }

    /** Derby creates the database directory itself, but not its parent folders. */
    private void createParentDirectory() {
        if (isInMemory()) {
            return;
        }
        String body = describe();
        Path directory = Paths.get(body).toAbsolutePath();
        Path parent = directory.getParent();
        if (parent == null) {
            return;
        }
        try {
            Files.createDirectories(parent);
        } catch (IOException e) {
            throw new DatabaseException("cannot create the database directory " + parent, e);
        }
    }
}
