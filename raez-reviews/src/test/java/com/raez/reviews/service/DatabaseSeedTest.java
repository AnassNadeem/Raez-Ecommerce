package com.raez.reviews.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.raez.reviews.app.AppContext;

class DatabaseSeedTest {
    @TempDir
    Path tempDir;

    @Test
    void shouldSeedUnifiedDemoDataWithoutDuplicatingOnRestart() throws SQLException {
        AppContext firstContext = TestAppFactory.create(tempDir);
        SeedSnapshot firstSnapshot = readSnapshot(firstContext);

        AppContext secondContext = TestAppFactory.create(tempDir);
        SeedSnapshot secondSnapshot = readSnapshot(secondContext);

        assertEquals(firstSnapshot, secondSnapshot);
        assertTrue(firstSnapshot.userCount() >= 15);
        assertTrue(firstSnapshot.customerCount() >= 10);
        assertTrue(firstSnapshot.productCount() >= 10);
        assertTrue(firstSnapshot.orderCount() >= 10);
        assertTrue(firstSnapshot.reviewCount() >= 5);
        assertTrue(firstSnapshot.voteCount() >= 6);
        assertTrue(firstSnapshot.auditCount() >= 2);
        assertTrue(firstSnapshot.settingsCount() >= 3);
    }

    @Test
    void shouldGiveAliceSharedPurchaseRecordForCustomerDemo() {
        AppContext context = TestAppFactory.create(tempDir);

        assertTrue(context.getEligibilityService().hasPurchasedProduct(6, 59));
        assertTrue(!context.getEligibilityService().hasPurchasedProduct(6, 65));
    }

    private SeedSnapshot readSnapshot(AppContext context) throws SQLException {
        try (Connection connection = context.getDatabaseManager().getConnection()) {
            return new SeedSnapshot(
                    queryCount(connection, "SELECT COUNT(*) FROM users"),
                    queryCount(connection, "SELECT COUNT(*) FROM customers"),
                    queryCount(connection, "SELECT COUNT(*) FROM products"),
                    queryCount(connection, "SELECT COUNT(*) FROM orders"),
                    queryCount(connection, "SELECT COUNT(*) FROM reviews_reviews"),
                    queryCount(connection, "SELECT COUNT(*) FROM reviews_votes"),
                    queryCount(connection, "SELECT COUNT(*) FROM reviews_moderation"),
                    queryCount(connection, "SELECT COUNT(*) FROM reviews_settings"));
        }
    }

    private int queryCount(Connection connection, String sql) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()) {
            resultSet.next();
            return resultSet.getInt(1);
        }
    }

    private record SeedSnapshot(int userCount, int customerCount, int productCount, int orderCount, int reviewCount, int voteCount,
            int auditCount, int settingsCount) {
    }
}
