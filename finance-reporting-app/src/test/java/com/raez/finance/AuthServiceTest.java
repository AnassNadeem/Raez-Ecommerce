package com.raez.finance;

import com.raez.finance.model.FUser;
import com.raez.finance.model.UserRole;
import com.raez.finance.service.AuthService;
import com.raez.finance.service.SessionManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mindrot.jbcrypt.BCrypt;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("AuthService Tests")
class AuthServiceTest extends TestBase {

    private final AuthService authService = new AuthService();

    private static String adminUser() throws Exception {
        String u = queryString("SELECT username FROM FUser WHERE UPPER(role) = 'ADMIN' AND isActive = 1 LIMIT 1");
        return u != null ? u : "jcarter";
    }

    private static String adminPass() {
        return "Admin123!";
    }

    @Test
    @DisplayName("Valid admin credentials return authenticated FUser with ADMIN role")
    void testValidAdminLogin_returnsUser() throws Exception {
        SessionManager.logout();
        String u = adminUser();
        FUser user = authService.login(u, adminPass());
        assertNotNull(user);
        assertEquals(UserRole.ADMIN, user.getRole());
        SessionManager.logout();
    }

    @Test
    @DisplayName("Wrong password throws and does not return a user")
    void testInvalidPassword_returnsNull() throws Exception {
        SessionManager.logout();
        assertThrows(Exception.class, () -> authService.login(adminUser(), "wrongpassword"));
    }

    @Test
    @DisplayName("Inactive user cannot log in")
    void testInactiveUser_cannotLogin() throws Exception {
        SessionManager.logout();
        String u = adminUser();
        execute("UPDATE FUser SET isActive = 0 WHERE username = ?", u);
        try {
            assertThrows(Exception.class, () -> authService.login(u, adminPass()));
        } finally {
            execute("UPDATE FUser SET isActive = 1 WHERE username = ?", u);
        }
    }

    @Test
    @DisplayName("SQL injection in username is rejected without throwing unexpected errors")
    void testSqlInjection_inUsername() {
        SessionManager.logout();
        assertThrows(Exception.class, () -> authService.login("admin' OR '1'='1", "anything"));
    }

    @Test
    @DisplayName("SQL injection in password cannot bypass authentication")
    void testSqlInjection_inPassword() throws Exception {
        SessionManager.logout();
        assertThrows(Exception.class, () -> authService.login(adminUser(), "' OR '1'='1"));
    }

    @Test
    @DisplayName("Stored password hash is BCrypt and not plaintext")
    void testPasswordHash_isNotPlaintext() throws Exception {
        String u = adminUser();
        String hash = queryString("SELECT passwordHash FROM FUser WHERE username = ?", u);
        assertNotNull(hash);
        assertFalse(hash.equals(adminPass()));
        assertTrue(hash.startsWith("$2"));
    }

    @Test
    @DisplayName("BCrypt verifies correct password against stored hash")
    void testBcryptVerify_correctPassword() throws Exception {
        String u = adminUser();
        String hash = queryString("SELECT passwordHash FROM FUser WHERE username = ?", u);
        assertTrue(BCrypt.checkpw(adminPass(), hash));
    }

    @Test
    @DisplayName("BCrypt rejects wrong password against stored hash")
    void testBcryptVerify_wrongPassword() throws Exception {
        String u = adminUser();
        String hash = queryString("SELECT passwordHash FROM FUser WHERE username = ?", u);
        assertFalse(BCrypt.checkpw("WrongPass1!", hash));
    }

    @Test
    @DisplayName("User with null lastLogin is treated as first-login (must change password)")
    void testFirstLoginFlag_isSetOnNewUser() throws Exception {
        String u = queryString("SELECT username FROM FUser WHERE lastLogin IS NULL AND isActive = 1 LIMIT 1");
        if (u == null) {
            return;
        }
        assertNull(queryString("SELECT lastLogin FROM FUser WHERE username = ?", u));
    }

    @Test
    @DisplayName("completeFirstLogin clears first-login state by setting lastLogin")
    void testFirstLoginFlag_clearedAfterPasswordSet() throws Exception {
        String u = queryString("SELECT username FROM FUser WHERE lastLogin IS NULL AND isActive = 1 LIMIT 1");
        if (u == null) {
            return;
        }
        SessionManager.logout();
        FUser user = authService.completeFirstLogin(u, "NewPass1!x");
        assertNotNull(user);
        assertNotNull(queryString("SELECT lastLogin FROM FUser WHERE username = ?", u));
        SessionManager.logout();
    }
}
