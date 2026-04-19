package com.raez.raez_marketplace.dao;

import com.raez.raez_marketplace.model.Order;
import com.raez.raez_marketplace.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {

    // ── Get orders by user ID ─────────────────────────────────
    public List<Order> getOrdersByUserId(int userId) throws SQLException {

        // Join with order_item and product to get product name
        String sql = "SELECT o.id, o.user_id, o.order_date, o.status, o.total_amount, " +
                     "p.name AS product_name " +
                     "FROM orders o " +
                     "LEFT JOIN order_item oi ON o.id = oi.order_id " +
                     "LEFT JOIN product p ON oi.product_id = p.id " +
                     "WHERE o.user_id = ? " +
                     "ORDER BY o.order_date DESC";

        List<Order> orders = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Order order = new Order(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        rs.getString("order_date"),
                        rs.getString("status"),
                        rs.getDouble("total_amount"),
                        rs.getString("product_name")
                );
                orders.add(order);
            }
        }
        return orders;
    }

    // ── Get total spent by user ───────────────────────────────
    public double getTotalSpentByUserId(int userId) throws SQLException {
        String sql = "SELECT SUM(total_amount) FROM orders WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        }
        return 0.0;
    }
}
