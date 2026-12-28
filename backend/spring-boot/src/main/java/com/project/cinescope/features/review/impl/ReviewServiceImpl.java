package com.project.cinescope.features.review.impl;

import com.project.cinescope.core.exception.DefaultException;
import com.project.cinescope.core.utils.message.ErrorEnum;
import com.project.cinescope.features.movie.Movie;
import com.project.cinescope.features.movie.MovieRepository;
import com.project.cinescope.features.movie.MovieService;
import com.project.cinescope.features.review.Review;
import com.project.cinescope.features.review.ReviewRepository;
import com.project.cinescope.features.review.ReviewService;
import com.project.cinescope.features.review.request.ReviewRequestDTO;
import com.project.cinescope.features.review.response.ReviewResponseDTO;
import com.project.cinescope.features.user.User;
import com.project.cinescope.features.user.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final MovieService movieService;
    private final MovieRepository movieRepository;
    private final UserService userService;

    public ReviewServiceImpl(
            ReviewRepository reviewRepository,
            MovieService movieService,
            MovieRepository movieRepository,
            UserService userService
    ) {
        this.reviewRepository = reviewRepository;
        this.movieService = movieService;
        this.movieRepository = movieRepository;
        this.userService = userService;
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
    public List<ReviewResponseDTO> getReviewsByCurrentUser() {
        User user = userService.findCurrentUser();

        List<Review> reviewList = reviewRepository.findByUser(user);
        return reviewList.stream()
                .map(ReviewResponseDTO::toResponseDto)
                .toList();
    }

    @Override
    public List<ReviewResponseDTO> getReviewsByUserId(Integer userId) {
        User user = userService.findUserById(userId);

        List<Review> reviewList = reviewRepository.findByUser(user);
        return reviewList.stream()
                .map(ReviewResponseDTO::toResponseDto)
                .toList();
    }

    @Override
    public ReviewResponseDTO post(ReviewRequestDTO requestDto) {
        Review review = ReviewRequestDTO.toEntity(requestDto);

        User user = userService.findCurrentUser();
        review.setUser(user);

        Movie movie = movieService.findMovieById(requestDto.movieId());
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

        User user = userService.findCurrentUser();

        if (user != review.getUser()) {
            throw new DefaultException(
                    HttpStatus.FORBIDDEN, "You don't have permission to delete another user's reviews."
            );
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
