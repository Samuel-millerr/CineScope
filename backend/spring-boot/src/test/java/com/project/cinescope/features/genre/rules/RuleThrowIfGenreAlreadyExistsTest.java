package com.project.cinescope.features.genre.rules;

import com.project.cinescope.core.exception.DefaultException;
import com.project.cinescope.features.genre.GenreRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RuleThrowIfGenreAlreadyExistsTest {

    @Mock
    private GenreRepository genreRepository;

    @InjectMocks
    private RuleThrowIfGenreAlreadyExists rule;

    @Test
    void shouldNotThrowWhenGenreDoesNotExist() {
        when(genreRepository.existsByGenre("Sci-Fi")).thenReturn(false);

        assertThatCode(() -> rule.apply("Sci-Fi")).doesNotThrowAnyException();

        verify(genreRepository).existsByGenre("Sci-Fi");
    }

    @Test
    void shouldThrowConflictWhenGenreAlreadyExists() {
        when(genreRepository.existsByGenre("Action")).thenReturn(true);

        assertThatThrownBy(() -> rule.apply("Action"))
                .isInstanceOf(DefaultException.class)
                .hasMessage("Genre already exists with genre: Action");

        verify(genreRepository).existsByGenre("Action");
    }
}
