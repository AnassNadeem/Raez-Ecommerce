package com.raez.finance;

import com.raez.finance.dao.PasswordResetTokenDao;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PasswordResetTokenDao Tests")
class PasswordResetTokenDaoTest extends TestBase {

    private final PasswordResetTokenDao dao = new PasswordResetTokenDao();

    @Test
    @DisplayName("createToken returns non-empty token string")
    void testCreateToken_returnsNonEmpty() throws Exception {
        int uid = Integer.parseInt(queryString("SELECT userID FROM FUser LIMIT 1"));
        String t = dao.createToken(uid);
        assertNotNull(t);
        assertFalse(t.isBlank());
    }

    @Test
    @DisplayName("findUserIdByValidToken resolves valid token")
    void testValidToken_returnsUserId() throws Exception {
        int uid = Integer.parseInt(queryString("SELECT userID FROM FUser LIMIT 1"));
        String t = dao.createToken(uid);
        assertEquals(uid, dao.findUserIdByValidToken(t));
    }

    @Test
    @DisplayName("Expired token is rejected")
    void testExpiredToken_rejected() throws Exception {
        int uid = Integer.parseInt(queryString("SELECT userID FROM FUser LIMIT 1"));
        String tok = "expiredtokentest" + System.nanoTime();
        execute("INSERT INTO PasswordResetToken (userID, token, expiryTime) VALUES (?, ?, datetime('now', '-25 hours'))",
                uid, tok);
        assertEquals(-1, dao.findUserIdByValidToken(tok));
    }

    @Test
    @DisplayName("Used token is rejected")
    void testUsedToken_rejected() throws Exception {
        int uid = Integer.parseInt(queryString("SELECT userID FROM FUser LIMIT 1"));
        String t = dao.createToken(uid);
        dao.markUsed(t);
        assertEquals(-1, dao.findUserIdByValidToken(t));
    }

    @Test
    @DisplayName("Blank token returns negative")
    void testBlankToken() throws Exception {
        assertEquals(-1, dao.findUserIdByValidToken("  "));
    }

    @Test
    @DisplayName("markUsed does not throw for unknown token")
    void testMarkUsed_unknown() {
        assertDoesNotThrow(() -> dao.markUsed("not-a-real-token"));
    }

    @Test
    @DisplayName("deleteExpiredTokens runs without error")
    void testDeleteExpiredTokens() throws Exception {
        int uid = Integer.parseInt(queryString("SELECT userID FROM FUser LIMIT 1"));
        assertDoesNotThrow(() -> dao.deleteExpiredTokens(uid));
    }
}
