package com.project.cinescope.features.review.request;

import com.project.cinescope.features.review.Review;

public record ReviewRequestDTO(
        Integer movieId,
        String reviewText,
        Double reviewRating
) {
    @Deprecated
    public static Review toEntity(ReviewRequestDTO reviewRequestDto) {
        Review review = new Review();
        review.setReviewText(reviewRequestDto.reviewText());
        review.setReviewRating(reviewRequestDto.reviewRating());
        return review;
    }
}
