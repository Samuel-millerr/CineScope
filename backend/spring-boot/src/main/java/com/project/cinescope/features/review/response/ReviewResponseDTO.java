package com.project.cinescope.features.review.response;

import com.project.cinescope.features.movie.response.MovieResponseDTO;
import com.project.cinescope.features.review.Review;
import com.project.cinescope.features.user.response.UserResponseDto;

import java.time.LocalDate;

public record ReviewResponseDto(
        Integer id,
        UserResponseDto user,
        MovieResponseDTO movie,
        String reviewText,
        Double reviewRating,
        LocalDate reviewDate
) {
    public static ReviewResponseDto toResponseDto(Review review) {
        return new ReviewResponseDto(
                review.getId(),
                UserResponseDto.toResponseDto(review.getUser()),
                MovieResponseDTO.toResponseDto(review.getMovie()),
                review.getReviewText(),
                review.getReviewRating(),
                review.getReviewDate()
        );
    }
}
