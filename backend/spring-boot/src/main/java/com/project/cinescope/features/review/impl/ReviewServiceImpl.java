package com.project.cinescope.features.review.impl;

import com.project.cinescope.features.auth.service.AuthenticatedUserService;
import com.project.cinescope.features.movie.Movie;
import com.project.cinescope.features.movie.MovieRepository;
import com.project.cinescope.features.review.Review;
import com.project.cinescope.features.review.ReviewRepository;
import com.project.cinescope.features.review.ReviewService;
import com.project.cinescope.features.review.request.ReviewRequestDTO;
import com.project.cinescope.features.review.response.ReviewResponseDTO;
import com.project.cinescope.features.user.User;
import com.project.cinescope.features.user.UserRepository;
import com.project.cinescope.core.exception.DefaultException;
import com.project.cinescope.core.utils.message.ErrorEnum;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReviewServiceImpl implements ReviewService {
    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final MovieRepository movieRepository;
    private final AuthenticatedUserService authenticatedUserService;

    public ReviewServiceImpl(ReviewRepository reviewRepository, UserRepository userRepository, MovieRepository movieRepository, AuthenticatedUserService authenticatedUserService) {
        this.reviewRepository = reviewRepository;
        this.userRepository = userRepository;
        this.movieRepository = movieRepository;
        this.authenticatedUserService = authenticatedUserService;
    }

    @Override
    public List<ReviewResponseDTO> getAll() {
        List<Review> reviewList = reviewRepository.findAll();
        return reviewList.stream()
                .map(ReviewResponseDTO::toResponseDto)
                .toList();
    }

    @Override
    public ReviewResponseDTO getById(Integer id) {
        Review review = findReviewById(id);
        return ReviewResponseDTO.toResponseDto(review);
    }

    @Override
    public List<ReviewResponseDTO> findReviewsByCurrentUser() {
        User user = authenticatedUserService.getCurrentUser();
        List<Review> reviewList = reviewRepository.findByUser(user);
        return reviewList.stream()
                .map(ReviewResponseDTO::toResponseDto)
                .toList();
    }

    @Override
    public List<ReviewResponseDTO> findReviewsByUserId(Integer userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new DefaultException(
                                HttpStatus.NOT_FOUND,
                                ErrorEnum.NOT_FOUND.formatDetailedTemplate("User", "id", userId)
                        )
                );

        List<Review> reviewList = reviewRepository.findByUser(user);
        return reviewList.stream()
                .map(ReviewResponseDTO::toResponseDto)
                .toList();
    }

    @Override
    public ReviewResponseDTO post(ReviewRequestDTO requestDto) {
        User user = authenticatedUserService.getCurrentUser();

        Movie movie = movieRepository.findById(requestDto.movieId())
                .orElseThrow(() -> new DefaultException(
                                HttpStatus.NOT_FOUND,
                                ErrorEnum.NOT_FOUND.formatDetailedTemplate("Movie", "id", requestDto.movieId())
                        )
                );

        Review review = ReviewRequestDTO.toEntity(requestDto);
        review.setUser(user);
        review.setMovie(movie);
        Review createdReview = reviewRepository.save(review);
        return ReviewResponseDTO.toResponseDto(createdReview);
    }

    @Override
    public void delete(Integer id) {
        Review review = findReviewById(id);

        review.setActive(false);
        reviewRepository.save(review);
    }

    @Override
    public void deleteReviewByCurrentUser(Integer id) {
        Review review = findReviewById(id);

        User user = authenticatedUserService.getCurrentUser();

        if (user != review.getUser()) {
            throw new DefaultException(HttpStatus.FORBIDDEN, "You don't have permission to delete another user's reviews.");
        }

        review.setActive(false);
        reviewRepository.save(review);
    }

    private Review findReviewById(Integer id) {
        return reviewRepository.findById(id)
                .orElseThrow(() -> new DefaultException(
                                HttpStatus.NOT_FOUND,
                                ErrorEnum.NOT_FOUND.formatDetailedTemplate("Review", "id", id)
                        )
                );
    }
}
