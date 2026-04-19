package com.raez.reviews.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.raez.reviews.app.AppContext;
import com.raez.reviews.exception.BusinessException;
import com.raez.reviews.model.ProductReviewSummary;
import com.raez.reviews.model.Review;
import com.raez.reviews.model.ReviewSortOption;
import com.raez.reviews.model.VoteType;

class ReviewServiceTest {
    @TempDir
    Path tempDir;

    @Test
    void shouldCreateReviewForPurchasedProductWithoutExistingReview() {
        AppContext context = TestAppFactory.create(tempDir);

        int newReviewId = context.getReviewService().createReview(7, 65, 4, "Balanced sound and a comfortable fit");

        Review review = context.getReviewService().getCustomerReviewForProduct(7, 65).orElseThrow();
        ProductReviewSummary summary = context.getReviewService().getProductSummary(65);

        assertEquals(newReviewId, review.getReviewId());
        assertEquals(2, summary.getProduct().getReviewCount());
        assertEquals(4.5, summary.getProduct().getAverageRating());
    }

    @Test
    void shouldRejectReviewForProductThatWasNotPurchased() {
        AppContext context = TestAppFactory.create(tempDir);

        assertThrows(BusinessException.class, () -> context.getReviewService().createReview(6, 65, 5, "Excellent headset"));
    }

    @Test
    void shouldRejectDuplicateReviewForSameCustomerAndProduct() {
        AppContext context = TestAppFactory.create(tempDir);

        assertThrows(BusinessException.class, () -> context.getReviewService().createReview(6, 59, 4, "A second review attempt"));
    }

    @Test
    void shouldRejectOutOfRangeRatingsAndInvalidText() {
        AppContext context = TestAppFactory.create(tempDir);

        assertThrows(BusinessException.class, () -> context.getReviewService().createReview(9, 67, 0, "Invalid rating"));
        assertThrows(BusinessException.class, () -> context.getReviewService().createReview(9, 67, 6, "Invalid rating"));
        assertThrows(BusinessException.class, () -> context.getReviewService().createReview(9, 67, 4, "Comment with @ symbol"));
        assertThrows(BusinessException.class,
                () -> context.getReviewService().createReview(9, 67, 4, "x".repeat(501)));
    }

    @Test
    void shouldAcceptExactlyFiveHundredCharacters() {
        AppContext context = TestAppFactory.create(tempDir);

        int reviewId = context.getReviewService().createReview(9, 67, 4, "x".repeat(500));

        assertTrue(reviewId > 0);
    }

    @Test
    void shouldAllowImmediateEditButBlockExpiredEditWindow() {
        AppContext context = TestAppFactory.create(tempDir);

        int reviewId = context.getReviewService().createReview(7, 65, 5, "Great for travel and daily listening");
        context.getReviewService().editReview(7, reviewId, 4, "Great for travel with clearer mids");

        assertThrows(BusinessException.class, () -> context.getReviewService().editReview(6, 1, 4, "Expired edit attempt"));
    }

    @Test
    void shouldRecalculateAverageAfterDelete() {
        AppContext context = TestAppFactory.create(tempDir);

        int reviewId = context.getReviewService().createReview(7, 65, 4, "Balanced sound and a comfortable fit");
        ProductReviewSummary summaryAfterCreate = context.getReviewService().getProductSummary(65);

        context.getReviewService().deleteReview(7, reviewId);
        ProductReviewSummary summaryAfterDelete = context.getReviewService().getProductSummary(65);

        assertEquals(2, summaryAfterCreate.getProduct().getReviewCount());
        assertEquals(1, summaryAfterDelete.getProduct().getReviewCount());
    }

    @Test
    void shouldSortReviewsByHelpfulness() {
        AppContext context = TestAppFactory.create(tempDir);

        context.getVoteService().addVote(9, 1, VoteType.HELPFUL);
        List<Review> reviews = context.getReviewService().getReviewsForProduct(59, ReviewSortOption.HELPFULNESS);

        assertEquals(1, reviews.get(0).getReviewId());
        assertTrue(reviews.get(0).getHelpfulCount() >= reviews.get(1).getHelpfulCount());
    }
}
