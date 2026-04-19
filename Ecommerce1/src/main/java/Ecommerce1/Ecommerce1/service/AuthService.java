package Ecommerce1.Ecommerce1.service;

import Ecommerce1.Ecommerce1.DatabaseConnection;
import Ecommerce1.Ecommerce1.util.ValidationUtil;

import java.sql.*;

/**
 * AuthService — handles all authentication logic.
 * Only WarehouseStaff and WarehouseUser can access the warehouse portal.
 *
 * OOP principles applied:
 *  - Single Responsibility: only handles authentication
 *  - Encapsulation: database queries are private methods
 *  - Separation of Concerns: keeps auth logic out of controllers
 */
public class AuthService {

    // ====================================================
    // STAFF AUTH — checks WarehouseStaff table
    // ====================================================

    public AuthResult authenticateStaff(String email, String password) {
        if (email == null || email.isBlank())
            return AuthResult.fail("Please enter your email.");
        if (password == null || password.isBlank())
            return AuthResult.fail("Please enter your password.");
        if (!ValidationUtil.isValidStaffEmail(email))
            return AuthResult.fail("Access denied: Only staff email accounts (@raez.org.uk) are allowed.");

        String sql = "SELECT passwordHash FROM WarehouseStaff WHERE email = ? AND isActive = 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email.trim().toLowerCase());
            ResultSet rs = stmt.executeQuery();

            if (!rs.next())
                return AuthResult.fail("Invalid email or password.");

            String storedHash = rs.getString("passwordHash");
            // TODO: replace with BCrypt.checkpw(password, storedHash)
            if (!storedHash.equals(password))
                return AuthResult.fail("Invalid email or password.");

            return AuthResult.success(email, "staff");

        } catch (SQLException e) {
            System.err.println("AuthService.authenticateStaff error: " + e.getMessage());
            return AuthResult.fail("Database error. Please try again.");
        }
    }

    // ====================================================
    // USER AUTH — checks WarehouseUser table only
    // Only authorised warehouse users can log in
    // ====================================================

    public AuthResult authenticateUser(String email, String password) {
        if (email == null || email.isBlank())
            return AuthResult.fail("Please enter your email.");
        if (password == null || password.isBlank())
            return AuthResult.fail("Please enter your password.");

        ValidationUtil.ValidationResult emailCheck = ValidationUtil.validateUserEmail(email);
        if (!emailCheck.isSuccess())
            return AuthResult.fail(emailCheck.getMessage());

        // ── Check against WarehouseUser table only ──
        String sql = "SELECT passwordHash FROM WarehouseUser WHERE email = ? AND isActive = 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email.trim().toLowerCase());
            ResultSet rs = stmt.executeQuery();

            if (!rs.next())
                return AuthResult.fail("Invalid email or password. " +
                        "Only authorised warehouse users can access this portal.");

            String storedHash = rs.getString("passwordHash");
            // TODO: replace with BCrypt.checkpw(password, storedHash)
            if (!storedHash.equals(password))
                return AuthResult.fail("Invalid email or password.");

            return AuthResult.success(email, "user");

        } catch (SQLException e) {
            System.err.println("AuthService.authenticateUser error: " + e.getMessage());
            return AuthResult.fail("Database error. Please try again.");
        }
    }

    // ====================================================
    // AUTH RESULT
    // ====================================================

    public static class AuthResult {
        private final boolean success;
        private final String  message;
        private final String  email;
        private final String  role;

        private AuthResult(boolean success, String message, String email, String role) {
            this.success = success;
            this.message = message;
            this.email   = email;
            this.role    = role;
        }

        public static AuthResult success(String email, String role) {
            return new AuthResult(true, null, email, role);
        }

        public static AuthResult fail(String message) {
            return new AuthResult(false, message, null, null);
        }

        public boolean isSuccess() { return success; }
        public String  getMessage() { return message; }
        public String  getEmail()   { return email; }
        public String  getRole()    { return role; }
    }
}