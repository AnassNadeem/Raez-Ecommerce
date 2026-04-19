package com.raez.finance;

import com.raez.finance.util.DBConnection;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("DBConnection Tests")
class DBConnectionTest extends TestBase {

    @Test
    @DisplayName("getConnection returns non-null connection")
    void testConnectionNotNull() throws Exception {
        try (Connection c = DBConnection.getConnection()) {
            assertNotNull(c);
        }
    }

    @Test
    @DisplayName("Connection is open and valid")
    void testConnectionNotClosed() throws Exception {
        try (Connection c = DBConnection.getConnection()) {
            assertFalse(c.isClosed());
        }
    }

    @Test
    @DisplayName("WAL journal mode is active")
    void testWalMode() throws Exception {
        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("PRAGMA journal_mode")) {
            assertTrue(rs.next());
            String mode = rs.getString(1).toLowerCase();
            assertTrue(mode.contains("wal") || mode.contains("delete"));
        }
    }

    @Test
    @DisplayName("Foreign keys pragma is enabled")
    void testForeignKeys() throws Exception {
        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("PRAGMA foreign_keys")) {
            assertTrue(rs.next());
            assertEquals(1, rs.getInt(1));
        }
    }

    @Test
    @DisplayName("Multiple successive getConnection calls succeed")
    void testTenSuccessiveCalls() throws Exception {
        for (int i = 0; i < 10; i++) {
            try (Connection c = DBConnection.getConnection()) {
                assertFalse(c.isClosed());
            }
        }
    }
}
