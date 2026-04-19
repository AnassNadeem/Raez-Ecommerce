package com.raez.reviews.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DatabaseInitializer {
    private static final String SCHEMA_RESOURCE = "/sql/reviews-unified-schema.sql";
    private static final String SEED_RESOURCE = "/sql/reviews-unified-seed.sql";

    private final DatabaseManager databaseManager;

    public DatabaseInitializer(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    public void initialize() {
        try (Connection connection = databaseManager.getConnection()) {
            if (requiresSchema(connection)) {
                runScript(connection, SCHEMA_RESOURCE);
            }
            if (requiresSeed(connection)) {
                connection.setAutoCommit(false);
                runScript(connection, SEED_RESOURCE);
                connection.commit();
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to initialize the application database.", exception);
        }
    }

    private boolean requiresSchema(Connection connection) throws SQLException {
        return !tableExists(connection, "users") || !tableExists(connection, "reviews_settings");
    }

    private boolean requiresSeed(Connection connection) throws SQLException {
        if (!tableExists(connection, "users")) {
            return true;
        }
        return countRows(connection, "users") == 0;
    }

    private boolean tableExists(Connection connection, String tableName) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT COUNT(*) FROM sqlite_master WHERE type = 'table' AND name = ?")) {
            statement.setString(1, tableName);
            try (var resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getInt(1) > 0;
            }
        }
    }

    private int countRows(Connection connection, String tableName) throws SQLException {
        try (Statement statement = connection.createStatement();
                var resultSet = statement.executeQuery("SELECT COUNT(*) FROM " + tableName)) {
            resultSet.next();
            return resultSet.getInt(1);
        }
    }

    private void runScript(Connection connection, String resourcePath) {
        List<String> statements = loadStatements(resourcePath);
        try (Statement statement = connection.createStatement()) {
            for (String sql : statements) {
                statement.execute(sql);
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to execute SQL resource " + resourcePath + ".", exception);
        }
    }

    private List<String> loadStatements(String resourcePath) {
        try (InputStream inputStream = DatabaseInitializer.class.getResourceAsStream(resourcePath)) {
            if (inputStream == null) {
                throw new IllegalStateException("Missing SQL resource: " + resourcePath);
            }
            StringBuilder builder = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String trimmed = line.trim();
                    if (trimmed.isBlank() || trimmed.startsWith("--")) {
                        continue;
                    }
                    builder.append(line).append('\n');
                }
            }
            return splitStatements(builder.toString());
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to read SQL resource " + resourcePath + ".", exception);
        }
    }

    private List<String> splitStatements(String script) {
        List<String> statements = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inString = false;

        for (int index = 0; index < script.length(); index++) {
            char currentChar = script.charAt(index);
            if (currentChar == '\'') {
                inString = !inString;
            }
            if (currentChar == ';' && !inString) {
                addStatement(statements, current.toString());
                current.setLength(0);
                continue;
            }
            current.append(currentChar);
        }

        addStatement(statements, current.toString());
        return statements;
    }

    private void addStatement(List<String> statements, String sql) {
        String trimmed = sql.trim();
        if (trimmed.isBlank()) {
            return;
        }
        String normalized = trimmed.toUpperCase();
        if (normalized.startsWith("BEGIN") || normalized.startsWith("COMMIT")) {
            return;
        }
        statements.add(trimmed);
    }
}
