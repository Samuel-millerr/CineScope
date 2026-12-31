package com.project.cinescope.features.genre.rules;

import com.project.cinescope.core.exception.DefaultException;
import com.project.cinescope.core.utils.message.MessageEnum;
import com.project.cinescope.features.genre.GenreRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class RuleThrowIfGenreAlreadyExists {

    private final GenreRepository genreRepository;

    public RuleThrowIfGenreAlreadyExists(GenreRepository genreRepository) {
        this.genreRepository = genreRepository;
    }

    public void apply(String genreName) {
        if (genreRepository.existsByGenre(genreName)) {
            throw new DefaultException(
                    HttpStatus.CONFLICT,
                    MessageEnum.DUPLICATE.formatDetailedTemplate("Genre", "genre", genreName)
            );
        }
    }
}
