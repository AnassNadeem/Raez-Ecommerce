package com.raez.raez_marketplace.dao;

import com.raez.raez_marketplace.model.User;
import com.raez.raez_marketplace.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AdminDAO {

    // ── Staff login ───────────────────────────────────────────
    public User staffLogin(String email, String password) throws SQLException {
        String sql = "SELECT * FROM fuser WHERE email = ? AND password_hash = ? AND role = 'STAFF'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            stmt.setString(2, password);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return mapUser(rs);
        }
        return null;
    }

    // ── Super Admin login ─────────────────────────────────────
    public User superAdminLogin(String email, String password) throws SQLException {
        String sql = "SELECT * FROM fuser WHERE email = ? AND password_hash = ? AND role = 'SUPER_ADMIN'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            stmt.setString(2, password);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return mapUser(rs);
        }
        return null;
    }

    // ── Get all customers ─────────────────────────────────────
    public List<User> getAllCustomers() throws SQLException {
        String sql = "SELECT * FROM fuser WHERE role = 'CUSTOMER'";
        List<User> customers = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                customers.add(mapUser(rs));
            }
        }
        return customers;
    }

    // ── Search customers ──────────────────────────────────────
    public List<User> searchCustomers(String keyword, String status) throws SQLException {
        String sql;
        List<User> customers = new ArrayList<>();

        if (status.equals("All")) {
            sql = "SELECT * FROM fuser WHERE role = 'CUSTOMER' AND " +
                  "(name LIKE ? OR email LIKE ? OR CAST(id AS TEXT) LIKE ?)";
        } else {
            sql = "SELECT * FROM fuser WHERE role = 'CUSTOMER' AND status = ? AND " +
                  "(name LIKE ? OR email LIKE ? OR CAST(id AS TEXT) LIKE ?)";
        }

        String search = "%" + keyword + "%";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            if (status.equals("All")) {
                stmt.setString(1, search);
                stmt.setString(2, search);
                stmt.setString(3, search);
            } else {
                stmt.setString(1, status);
                stmt.setString(2, search);
                stmt.setString(3, search);
                stmt.setString(4, search);
            }

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                customers.add(mapUser(rs));
            }
        }
        return customers;
    }

    // ── Get total revenue ─────────────────────────────────────
    public double getTotalRevenue() throws SQLException {
        String sql = "SELECT SUM(total_amount) FROM orders";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) return rs.getDouble(1);
        }
        return 0.0;
    }

    // ── Count active accounts ─────────────────────────────────
    public int countByStatus(String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM fuser WHERE role = 'CUSTOMER' AND status = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    // ── Map ResultSet to User ─────────────────────────────────
    private User mapUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setName(rs.getString("name"));
        user.setEmail(rs.getString("email"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setRole(rs.getString("role"));
        user.setStatus(rs.getString("status"));
        return user;
    }
}
