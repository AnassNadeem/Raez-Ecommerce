package com.raez.finance.util;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class DBConnection {

    private static String resolveDbPath() {
        String explicit = System.getProperty("raez.finance.db");
        if (explicit != null && !explicit.isBlank()) {
            String e = explicit.trim();
            if (":memory:".equals(e)) {
                return ":memory:";
            }
            return Paths.get(explicit).toAbsolutePath().normalize().toString();
        }
        Path base = Paths.get(System.getProperty("user.dir", ".")).toAbsolutePath().normalize();
        Path appDir = base;
        Path childApp = base.resolve("finance-reporting-app");
        Path nestedApp = base.resolve("finance-reporting-module").resolve("finance-reporting-app");
        if (Files.isDirectory(childApp)) {
            appDir = childApp;
        } else if (Files.isDirectory(nestedApp)) {
            appDir = nestedApp;
        }
        return appDir.resolve("finance_raez.db").toAbsolutePath().normalize().toString();
    }

    private static boolean printedPath = false;
    private static boolean bootstrapping = false;
    private static boolean integrityChecked = false;
    private static boolean schemaChecked = false;
    private static boolean compatMigrationsDone = false;

    private DBConnection() {
    }

    /** Resets one-shot flags so the next {@link #getConnection()} behaves like a fresh JVM (used by tests). */
    public static void resetForTests() {
        printedPath = false;
        bootstrapping = false;
        integrityChecked = false;
        schemaChecked = false;
        compatMigrationsDone = false;
    }

    private static String getDbFile() {
        return resolveDbPath();
    }

    private static String getDbUrl() {
        return "jdbc:sqlite:" + getDbFile();
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException ignored) {
        }

        String dbFile = getDbFile();

        if (!printedPath) {
            printedPath = true;
            System.out.println("Using SQLite DB file: " + dbFile);
        }

        if (!":memory:".equals(dbFile)) {
            Path dbPath = Paths.get(dbFile);
            Path parent = dbPath.getParent();
            if (parent != null) {
                try {
                    Files.createDirectories(parent);
                } catch (Exception e) {
                    throw new SQLException("Cannot create database directory for " + dbFile + ": " + e.getMessage(), e);
                }
            }
        }

        Connection conn;
        try {
            conn = DriverManager.getConnection(getDbUrl());
        } catch (SQLException e) {
            throw new SQLException("Error opening connection to database at " + dbFile + ". " + e.getMessage(), e);
        }

        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA journal_mode=WAL;");
            stmt.execute("PRAGMA busy_timeout = 5000;");
            stmt.execute("PRAGMA foreign_keys = ON;");
            stmt.execute("PRAGMA synchronous = NORMAL;");
        }

        if (!integrityChecked) {
            integrityChecked = true;
            try (Statement icStmt = conn.createStatement();
                 ResultSet icRs = icStmt.executeQuery("PRAGMA integrity_check")) {
                if (icRs.next()) {
                    String result = icRs.getString(1);
                    if ("ok".equalsIgnoreCase(result)) {
                        System.out.println("[DB] Integrity check: OK");
                    } else {
                        System.err.println("[DB] Integrity check FAILED: " + result);
                    }
                }
            } catch (SQLException ignored) {
            }
        }

        if (!bootstrapping && !compatMigrationsDone) {
            try {
                DatabaseInitialiser.applyCompatibilityMigrations(conn);
                compatMigrationsDone = true;
            } catch (SQLException ex) {
                System.err.println("[DB] Compatibility migrations failed: " + ex.getMessage());
                ex.printStackTrace();
            }
        }

        if (!bootstrapping && !schemaChecked) {
            boolean requiresInit;
            try {
                requiresInit = DatabaseInitialiser.isInitialisationRequired(conn);
            } catch (SQLException ex) {
                requiresInit = true;
            }
            if (requiresInit) {
                conn.close();
                bootstrapping = true;
                try {
                    DatabaseInitialiser.initialise();
                } catch (Exception ex) {
                    throw new SQLException("Failed to initialise database", ex);
                } finally {
                    bootstrapping = false;
                }
                schemaChecked = true;
                return getConnection();
            }
            schemaChecked = true;
        }

        return conn;
    }
}
