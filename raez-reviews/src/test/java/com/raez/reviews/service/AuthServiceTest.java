package com.raez.reviews.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.raez.reviews.app.AppContext;
import com.raez.reviews.exception.BusinessException;
import com.raez.reviews.model.UserSession;

class AuthServiceTest {
    @TempDir
    Path tempDir;

    @Test
    void shouldLoginCustomerWithSeededCredentials() {
        AppContext context = TestAppFactory.create(tempDir);

        UserSession session = context.getAuthService().loginCustomer("alice@raez.com", "alice123");

        assertTrue(session.isCustomer());
        assertEquals("Alice Walker", session.getDisplayName());
    }

    @Test
    void shouldLoginReviewsAdminWithSharedCredentials() {
        AppContext context = TestAppFactory.create(tempDir);

        UserSession session = context.getAuthService().loginAdmin("reviews_admin_user", "reviews123");

        assertTrue(session.isAdmin());
        assertEquals("Reviews Admin", session.getDisplayName());
    }

    @Test
    void shouldLoginSuperAdminWithSharedCredentials() {
        AppContext context = TestAppFactory.create(tempDir);

        UserSession session = context.getAuthService().loginAdmin("superadmin", "admin123");

        assertTrue(session.isAdmin());
        assertEquals("System Admin", session.getDisplayName());
    }

    @Test
    void shouldRejectInvalidAdminCredentials() {
        AppContext context = TestAppFactory.create(tempDir);

        assertThrows(BusinessException.class, () -> context.getAuthService().loginAdmin("superadmin", "wrong-password"));
    }

    @Test
    void shouldFallbackToAdminWhenCustomerRoleIsStillSelected() {
        AppContext context = TestAppFactory.create(tempDir);

        UserSession session = context.getAuthService().loginWithFallback("Customer", "reviews_admin_user", "reviews123");

        assertTrue(session.isAdmin());
        assertEquals("Reviews Admin", session.getDisplayName());
    }

    @Test
    void shouldFallbackToCustomerWhenAdminRoleIsStillSelected() {
        AppContext context = TestAppFactory.create(tempDir);

        UserSession session = context.getAuthService().loginWithFallback("Admin", "alice@raez.com", "alice123");

        assertTrue(session.isCustomer());
        assertEquals("Alice Walker", session.getDisplayName());
    }
}
