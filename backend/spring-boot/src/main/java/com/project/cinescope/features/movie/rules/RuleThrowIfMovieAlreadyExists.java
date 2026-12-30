package com.project.cinescope.features.movie.rules;

import com.project.cinescope.core.exception.DefaultException;
import com.project.cinescope.core.utils.message.MessageEnum;
import com.project.cinescope.features.movie.MovieRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class RuleThrowIfMovieAlreadyExists {

    private final MovieRepository movieRepository;

    public RuleThrowIfMovieAlreadyExists(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    public void apply(String movieTitle) {
        if (movieRepository.existsByTitleIgnoreCaseAndActiveTrue(movieTitle)) {
            throw new DefaultException(
                    HttpStatus.CONFLICT,
                    MessageEnum.DUPLICATE.formatDetailedTemplate("Movie", "title", movieTitle)
            );
        }
    }

}
