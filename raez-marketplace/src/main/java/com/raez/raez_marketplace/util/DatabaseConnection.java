package com.raez.raez_marketplace.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {

    // Absolute path to data.db in project root
    private static final String URL = "jdbc:sqlite:" +
            System.getProperty("user.dir") + "/data.db";

    // ── Always returns a fresh connection ─────────────────────
    // Each DAO method should call this and close it in a
    // try-with-resources block so connections never stay open
    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(URL);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON");
        }
        return conn;
    }

    // ── Test connection ───────────────────────────────────────
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            System.out.println("✅ Database connected: " +
                    System.getProperty("user.dir") + "/data.db");
            return true;
        } catch (SQLException e) {
            System.out.println("❌ Database failed: " + e.getMessage());
            return false;
        }
    }
}