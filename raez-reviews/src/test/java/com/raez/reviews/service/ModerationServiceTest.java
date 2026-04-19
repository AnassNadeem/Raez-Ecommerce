package com.raez.reviews.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.raez.reviews.app.AppContext;
import com.raez.reviews.model.ProductReviewSummary;
import com.raez.reviews.model.ReviewStatus;

class ModerationServiceTest {
    @TempDir
    Path tempDir;

    @Test
    void shouldRemoveReviewAndWriteAuditEntry() {
        AppContext context = TestAppFactory.create(tempDir);

        context.getModerationService().removeReview(1, 2, "Contains misleading statements");

        ProductReviewSummary summary = context.getReviewService().getProductSummary(59);

        assertEquals(1, summary.getProduct().getReviewCount());
        assertFalse(context.getModerationService().getReviews(null, ReviewStatus.REMOVED, "").isEmpty());
        assertTrue(context.getModerationService().getAuditEntries().stream()
                .anyMatch(entry -> "REMOVED".equals(entry.getAction()) && entry.getReviewId() == 2));
    }
}
