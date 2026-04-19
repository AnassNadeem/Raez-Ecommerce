package com.raez.raez_marketplace.dao;

import com.raez.raez_marketplace.model.CustomerProfile;
import com.raez.raez_marketplace.model.User;
import com.raez.raez_marketplace.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {

    // ── Login ─────────────────────────────────────────────────
    public User login(String email, String password) throws SQLException {
        String sql = "SELECT * FROM fuser WHERE email = ? AND password_hash = ? AND role = 'CUSTOMER'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            stmt.setString(2, password);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return mapUser(rs);
            }
        }
        return null;
    }

    // ── Register ──────────────────────────────────────────────
    public User register(String name, String email, String password,
                         String phone, String address,
                         String idCardPath) throws SQLException {

        // Check if email already exists
        if (emailExists(email)) {
            throw new SQLException(
                    "This email address already exists. Please use a different email.");
        }

        Connection conn = DatabaseConnection.getConnection();

        // Generate unique customer code
        String customerCode = generateCustomerCode(conn);

        // Insert into fuser
        String insertUser = "INSERT INTO fuser (name, email, password_hash, role, status, customer_code) " +
                            "VALUES (?, ?, ?, 'CUSTOMER', 'ACTIVE', ?)";

        try (PreparedStatement stmt = conn.prepareStatement(insertUser,
                Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, name);
            stmt.setString(2, email);
            stmt.setString(3, password);
            stmt.setString(4, customerCode);
            stmt.executeUpdate();

            ResultSet keys = stmt.getGeneratedKeys();
            if (keys.next()) {
                int userId = keys.getInt(1);

                // Insert into customer_registration with id_card_path
                String insertProfile =
                        "INSERT INTO customer_registration (user_id, phone, address, id_card_path) " +
                        "VALUES (?, ?, ?, ?)";
                try (PreparedStatement profileStmt = conn.prepareStatement(insertProfile)) {
                    profileStmt.setInt(1, userId);
                    profileStmt.setString(2, phone);
                    profileStmt.setString(3, address);
                    profileStmt.setString(4, idCardPath != null ? idCardPath : "");
                    profileStmt.executeUpdate();
                }

                // Insert empty preferences
                String insertPrefs =
                        "INSERT INTO customer_preferences (user_id, preferred_categories, delivery_notes) " +
                        "VALUES (?, '', '')";
                try (PreparedStatement prefsStmt = conn.prepareStatement(insertPrefs)) {
                    prefsStmt.setInt(1, userId);
                    prefsStmt.executeUpdate();
                }

                return getById(userId);
            }
        }
        return null;
    }

    // ── Overloaded register without image (backwards compat) ──
    public User register(String name, String email, String password,
                         String phone, String address) throws SQLException {
        return register(name, email, password, phone, address, "");
    }

    // ── Generate unique customer code ─────────────────────────
    private String generateCustomerCode(Connection conn) throws SQLException {
        String sql = "SELECT COUNT(*) FROM fuser WHERE role = 'CUSTOMER'";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                int count = rs.getInt(1) + 1;
                return String.format("CUST-%03d", count);
            }
        }
        return "CUST-001";
    }

    // ── Get customer by ID ────────────────────────────────────
    public User getById(int id) throws SQLException {
        String sql = "SELECT * FROM fuser WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return mapUser(rs);
        }
        return null;
    }

    // ── Get customer profile ──────────────────────────────────
    public CustomerProfile getProfile(int userId) throws SQLException {
        String sql = "SELECT * FROM customer_registration WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                CustomerProfile profile = new CustomerProfile(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        rs.getString("phone"),
                        rs.getString("address")
                );
                // Set id card path if column exists
                try {
                    profile.setIdCardPath(rs.getString("id_card_path"));
                } catch (Exception ignored) {}
                return profile;
            }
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
    public List<User> searchCustomers(String keyword) throws SQLException {
        String sql = "SELECT * FROM fuser WHERE role = 'CUSTOMER' AND " +
                     "(name LIKE ? OR email LIKE ? OR CAST(id AS TEXT) LIKE ? OR customer_code LIKE ?)";
        List<User> customers = new ArrayList<>();
        String search = "%" + keyword + "%";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, search);
            stmt.setString(2, search);
            stmt.setString(3, search);
            stmt.setString(4, search);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                customers.add(mapUser(rs));
            }
        }
        return customers;
    }

    // ── Update profile ────────────────────────────────────────
    public void updateProfile(int userId, String name,
                              String phone, String address) throws SQLException {

        Connection conn = DatabaseConnection.getConnection();

        // Update fuser name
        String updateUser = "UPDATE fuser SET name = ? WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(updateUser)) {
            stmt.setString(1, name);
            stmt.setInt(2, userId);
            stmt.executeUpdate();
        }

        // Update customer_registration
        String updateProfile =
                "UPDATE customer_registration SET phone = ?, address = ? WHERE user_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(updateProfile)) {
            stmt.setString(1, phone);
            stmt.setString(2, address);
            stmt.setInt(3, userId);
            stmt.executeUpdate();
        }

        logUpdate(userId, "profile", "updated", name + " / " + phone);
    }

    // ── Update email (Super Admin only) ───────────────────────
    public void updateEmail(int userId, String newEmail) throws SQLException {
        if (emailExists(newEmail)) {
            throw new SQLException("This email address already exists.");
        }

        User current = getById(userId);
        if (current != null) {
            logUpdate(userId, "email", current.getEmail(), newEmail);
        }

        String sql = "UPDATE fuser SET email = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newEmail);
            stmt.setInt(2, userId);
            stmt.executeUpdate();
        }
    }

    // ── Update ID card (Super Admin only) ─────────────────────
    public void updateIdCard(int userId, String idCardPath) throws SQLException {
        String sql = "UPDATE customer_registration SET id_card_path = ? WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, idCardPath);
            stmt.setInt(2, userId);
            stmt.executeUpdate();
        }
        logUpdate(userId, "id_card", "updated", idCardPath);
    }

    // ── Deactivate account ────────────────────────────────────
    public void deactivateAccount(int userId) throws SQLException {
        String sql = "UPDATE fuser SET status = 'INACTIVE' WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.executeUpdate();
        }

        logUpdate(userId, "status", "ACTIVE", "INACTIVE");
    }

    // ── Activate account ──────────────────────────────────────
    public void activateAccount(int userId) throws SQLException {
        String sql = "UPDATE fuser SET status = 'ACTIVE' WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.executeUpdate();
        }

        logUpdate(userId, "status", "INACTIVE", "ACTIVE");
    }

    // ── Filter by status ──────────────────────────────────────
    public List<User> getCustomersByStatus(String status) throws SQLException {
        String sql = "SELECT * FROM fuser WHERE role = 'CUSTOMER' AND status = ?";
        List<User> customers = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                customers.add(mapUser(rs));
            }
        }
        return customers;
    }

    // ── Log update ────────────────────────────────────────────
    private void logUpdate(int userId, String field,
                           String oldValue, String newValue) throws SQLException {
        String sql = "INSERT INTO customer_update (user_id, updated_field, old_value, new_value) " +
                     "VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setString(2, field);
            stmt.setString(3, oldValue);
            stmt.setString(4, newValue);
            stmt.executeUpdate();
        }
    }

    // ── Check email exists ────────────────────────────────────
    public boolean emailExists(String email) throws SQLException {
        String sql = "SELECT COUNT(*) FROM fuser WHERE email = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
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
        try {
            user.setCustomerCode(rs.getString("customer_code"));
        } catch (Exception ignored) {}
        return user;
    }
}