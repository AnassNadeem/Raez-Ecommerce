package com.raez.finance;

import com.raez.finance.util.DBConnection;
import org.junit.jupiter.api.BeforeEach;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Shared JUnit setup: copies {@code finance_raez.db} from the module directory into a temp file
 * and points {@code raez.finance.db} at it. Resets the file before each test for isolation.
 */
public abstract class TestBase {

    private static final Path WORK_DB;
    private static final Path MASTER_DB;

    static {
        try {
            Path cwd = Paths.get(System.getProperty("user.dir", ".")).toAbsolutePath().normalize();
            Path master = cwd.resolve("finance_raez.db");
            if (!Files.isRegularFile(master)) {
                Path parent = cwd.getParent();
                if (parent != null) {
                    Path alt = parent.resolve("finance_raez.db");
                    if (Files.isRegularFile(alt)) master = alt;
                }
            }
            if (!Files.isRegularFile(master)) {
                throw new ExceptionInInitializerError(
                        "Seed database finance_raez.db not found (expected in module dir or parent).");
            }
            MASTER_DB = master;
            WORK_DB = Files.createTempFile("raez-junit", ".db");
            WORK_DB.toFile().deleteOnExit();
            Files.copy(MASTER_DB, WORK_DB, StandardCopyOption.REPLACE_EXISTING);
            System.setProperty("raez.finance.db", WORK_DB.toAbsolutePath().toString());
            System.setProperty("raez.test.disableSessionTimeline", "true");
        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    @BeforeEach
    void resetWorkingDatabase() throws Exception {
        DBConnection.resetForTests();
        Files.copy(MASTER_DB, WORK_DB, StandardCopyOption.REPLACE_EXISTING);
    }

    protected static int countRows(String table) throws SQLException {
        String sql = "SELECT COUNT(*) FROM " + table;
        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    protected static void execute(String sql, Object... params) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            ps.executeUpdate();
        }
    }

    protected static String queryString(String sql, Object... params) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString(1);
                }
                return null;
            }
        }
    }
}
