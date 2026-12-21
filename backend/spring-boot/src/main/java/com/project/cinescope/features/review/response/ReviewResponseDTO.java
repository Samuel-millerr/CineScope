package com.project.cinescope.features.review.response;

import com.project.cinescope.features.movie.response.MovieResponseDTO;
import com.project.cinescope.features.review.Review;
import com.project.cinescope.features.user.response.UserResponseDto;

import java.time.LocalDate;

public record ReviewResponseDTO(
        Integer id,
        UserResponseDto user,
        MovieResponseDTO movie,
        String reviewText,
        Double reviewRating,
        LocalDate reviewDate
) {
    @Deprecated
    public static ReviewResponseDTO toResponseDto(Review review) {
        return new ReviewResponseDTO(
                review.getId(),
                UserResponseDto.toResponseDto(review.getUser()),
                MovieResponseDTO.toResponseDto(review.getMovie()),
                review.getReviewText(),
                review.getReviewRating(),
                review.getReviewDate()
        );
    }
}
