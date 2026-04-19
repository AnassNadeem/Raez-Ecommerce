package com.raez.reviews.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    private final Path databasePath;
    private final String jdbcUrl;

    public DatabaseManager(Path databasePath) {
        this.databasePath = databasePath.toAbsolutePath();
        ensureDatabaseDirectoryExists();
        this.jdbcUrl = "jdbc:sqlite:" + this.databasePath;
    }

    public Connection getConnection() throws SQLException {
        Connection connection = DriverManager.getConnection(jdbcUrl);
        enableForeignKeys(connection);
        return connection;
    }

    public Path getDatabasePath() {
        return databasePath;
    }

    private void ensureDatabaseDirectoryExists() {
        try {
            if (databasePath.getParent() != null) {
                Files.createDirectories(databasePath.getParent());
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to create database directory.", exception);
        }
    }

    private void enableForeignKeys(Connection connection) throws SQLException {
        // SQLite disables foreign-key enforcement by default for each new connection.
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }
    }
}
