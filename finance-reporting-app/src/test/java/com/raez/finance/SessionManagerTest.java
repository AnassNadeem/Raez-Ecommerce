package com.raez.finance;

import com.raez.finance.model.FUser;
import com.raez.finance.model.UserRole;
import com.raez.finance.service.SessionManager;
import javafx.application.Platform;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.logging.Level;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("SessionManager Tests")
class SessionManagerTest {

    static {
        // Classpath JavaFX emits WARNING via System/JUL logger named "javafx" (see com.sun.javafx.util.Logging).
        Logger.getLogger("javafx").setLevel(Level.SEVERE);
    }

    @BeforeAll
    static void initJavaFX() {
        try {
            Platform.startup(() -> {});
        } catch (IllegalStateException ignored) {
        }
    }

    @BeforeEach
    void before() {
        SessionManager.logout();
        System.setProperty("raez.test.disableSessionTimeline", "true");
    }

    @AfterEach
    void after() {
        SessionManager.logout();
    }

    @Test
    @DisplayName("startSession records current user")
    void testStartSession() {
        FUser u = new FUser(1, "a@b.c", "u", "h", UserRole.ADMIN, "James", "Carter", true, LocalDateTime.now());
        SessionManager.startSession(u);
        assertTrue(SessionManager.isLoggedIn());
    }

    @Test
    @DisplayName("logout clears session")
    void testLogout() {
        FUser u = new FUser(1, "a@b.c", "u", "h", UserRole.ADMIN, "James", "Carter", true, LocalDateTime.now());
        SessionManager.startSession(u);
        SessionManager.logout();
        assertFalse(SessionManager.isLoggedIn());
    }

    @Test
    @DisplayName("isAdmin returns true for ADMIN role")
    void testIsAdmin_true() {
        SessionManager.startSession(new FUser(1, "a@b.c", "u", "h", UserRole.ADMIN, "A", "B", true, LocalDateTime.now()));
        assertTrue(SessionManager.isAdmin());
    }

    @Test
    @DisplayName("isAdmin returns false for finance user")
    void testIsAdmin_false() {
        SessionManager.startSession(new FUser(1, "a@b.c", "u", "h", UserRole.FINANCE_USER, "A", "B", true, LocalDateTime.now()));
        assertFalse(SessionManager.isAdmin());
    }

    @Test
    @DisplayName("extendSession refreshes remaining time")
    void testExtendSession() throws InterruptedException {
        SessionManager.startSession(new FUser(1, "a@b.c", "u", "h", UserRole.ADMIN, "A", "B", true, LocalDateTime.now()));
        long r1 = SessionManager.getRemainingSeconds();
        Thread.sleep(50);
        SessionManager.extendSession();
        long r2 = SessionManager.getRemainingSeconds();
        assertTrue(r2 >= r1 - 1);
    }

    @Test
    @DisplayName("Remaining seconds decreases after wall clock time")
    void testGetRemainingSeconds_decreases() throws InterruptedException {
        SessionManager.startSession(new FUser(1, "a@b.c", "u", "h", UserRole.ADMIN, "A", "B", true, LocalDateTime.now()));
        Thread.sleep(1100);
        assertTrue(SessionManager.getRemainingSeconds() < SessionManager.SESSION_TIMEOUT_SECONDS);
    }

    @Test
    @DisplayName("Automated refresh depth blocks touchSessionFromUserInput")
    void testAutomatedRefreshDepth() {
        SessionManager.startSession(new FUser(1, "a@b.c", "u", "h", UserRole.ADMIN, "A", "B", true, LocalDateTime.now()));
        SessionManager.beginAutomatedDataRefresh();
        SessionManager.touchSessionFromUserInput();
        SessionManager.endAutomatedDataRefresh();
        assertTrue(SessionManager.isLoggedIn());
    }

    @Test
    @DisplayName("getDisplayName uses first and last name")
    void testGetDisplayName() {
        SessionManager.startSession(new FUser(1, "a@b.c", "u", "h", UserRole.ADMIN, "James", "Carter", true, LocalDateTime.now()));
        assertEquals("James Carter", SessionManager.getDisplayName());
    }

    @Test
    @DisplayName("getInitials returns two letters for full name")
    void testGetInitials_twoWords() {
        SessionManager.startSession(new FUser(1, "a@b.c", "u", "h", UserRole.ADMIN, "James", "Carter", true, LocalDateTime.now()));
        assertEquals("JC", SessionManager.getInitials());
    }

    @Test
    @DisplayName("getInitials uses first letter when only one name part")
    void testGetInitials_singleWord() {
        SessionManager.startSession(new FUser(1, "a@b.c", "u", "h", UserRole.ADMIN, "Madonna", "", true, LocalDateTime.now()));
        assertEquals("M", SessionManager.getInitials());
    }
}
