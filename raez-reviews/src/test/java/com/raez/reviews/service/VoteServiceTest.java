package com.raez.reviews.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.raez.reviews.app.AppContext;
import com.raez.reviews.exception.BusinessException;
import com.raez.reviews.model.Review;
import com.raez.reviews.model.VoteType;

class VoteServiceTest {
    @TempDir
    Path tempDir;

    @Test
    void shouldPreventDuplicateVotesFromSameCustomer() {
        AppContext context = TestAppFactory.create(tempDir);

        context.getVoteService().addVote(9, 1, VoteType.HELPFUL);

        Review review = context.getReviewService().getReviewsForProduct(59, com.raez.reviews.model.ReviewSortOption.NEWEST)
                .stream()
                .filter(item -> item.getReviewId() == 1)
                .findFirst()
                .orElseThrow();

        assertEquals(2, review.getHelpfulCount());
        assertThrows(BusinessException.class, () -> context.getVoteService().addVote(9, 1, VoteType.HELPFUL));
    }
}
