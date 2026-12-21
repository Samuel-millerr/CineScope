package com.project.cinescope.features.review;

import com.project.cinescope.features.review.request.ReviewRequestDTO;
import com.project.cinescope.features.review.response.ReviewResponseDTO;

import java.util.List;

public interface ReviewService {
    List<ReviewResponseDTO> getAll();

    ReviewResponseDTO getById(Integer id);

    List<ReviewResponseDTO> findReviewsByCurrentUser();

    List<ReviewResponseDTO> findReviewsByUserId(Integer userId);

    ReviewResponseDTO post(ReviewRequestDTO requestDto);

    void delete(Integer id);

    void deleteReviewByCurrentUser(Integer id);
}
