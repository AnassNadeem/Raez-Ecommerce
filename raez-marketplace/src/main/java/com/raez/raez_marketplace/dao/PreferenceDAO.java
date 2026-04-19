package com.raez.raez_marketplace.dao;

import com.raez.raez_marketplace.model.Preference;
import com.raez.raez_marketplace.util.DatabaseConnection;

import java.sql.*;

public class PreferenceDAO {

    // ── Get preferences by user ID ────────────────────────────
    public Preference getByUserId(int userId) throws SQLException {
        String sql = "SELECT * FROM customer_preferences WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new Preference(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        rs.getString("preferred_categories"),
                        rs.getString("delivery_notes")
                );
            }
        }
        return null;
    }

    // ── Save or update preferences ────────────────────────────
    public void savePreferences(int userId, String categories,
                                String deliveryNotes) throws SQLException {

        // Check if preferences already exist
        Preference existing = getByUserId(userId);

        if (existing == null) {
            // Insert new
            String sql = "INSERT INTO customer_preferences " +
                         "(user_id, preferred_categories, delivery_notes) VALUES (?, ?, ?)";

            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, userId);
                stmt.setString(2, categories);
                stmt.setString(3, deliveryNotes);
                stmt.executeUpdate();
            }
        } else {
            // Update existing
            String sql = "UPDATE customer_preferences SET preferred_categories = ?, " +
                         "delivery_notes = ? WHERE user_id = ?";

            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, categories);
                stmt.setString(2, deliveryNotes);
                stmt.setInt(3, userId);
                stmt.executeUpdate();
            }
        }
    }
}
