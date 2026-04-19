package com.raez.reviews.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.raez.reviews.app.AppContext;
import com.raez.reviews.exception.BusinessException;

class SettingsServiceTest {
    @TempDir
    Path tempDir;

    @Test
    void shouldUpdateEditWindowWithinAllowedRange() {
        AppContext context = TestAppFactory.create(tempDir);

        context.getSettingsService().updateReviewEditWindowMinutes(15);

        assertEquals(15, context.getSettingsService().getReviewEditWindowMinutes());
    }

    @Test
    void shouldRejectInvalidEditWindowValue() {
        AppContext context = TestAppFactory.create(tempDir);

        assertThrows(BusinessException.class, () -> context.getSettingsService().updateReviewEditWindowMinutes(0));
        assertThrows(BusinessException.class, () -> context.getSettingsService().updateReviewEditWindowMinutes(121));
    }
}
