package com.cjlu.park.db;

/**
 * Unchecked wrapper for the JDBC failures that the application cannot recover
 * from. Keeping SQLException out of the service and GUI layers means those
 * layers do not have to know that the data is stored in a relational database.
 */
public class DatabaseException extends RuntimeException {

    public DatabaseException(String message) {
        super(message);
    }

    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
