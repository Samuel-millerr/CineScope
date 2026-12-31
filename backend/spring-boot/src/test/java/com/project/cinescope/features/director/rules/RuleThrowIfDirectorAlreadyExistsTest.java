package com.project.cinescope.features.director.rules;

import com.project.cinescope.core.exception.DefaultException;
import com.project.cinescope.features.director.DirectorRepository;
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
class RuleThrowIfDirectorAlreadyExistsTest {

    @Mock
    private DirectorRepository directorRepository;

    @InjectMocks
    private RuleThrowIfDirectorAlreadyExists rule;

    @Test
    void shouldNotThrowWhenDirectorDoesNotExist() {
        when(directorRepository.existsByName("Steven Spielberg")).thenReturn(false);

        assertThatCode(() -> rule.apply("Steven Spielberg")).doesNotThrowAnyException();

        verify(directorRepository).existsByName("Steven Spielberg");
    }

    @Test
    void shouldThrowConflictWhenDirectorAlreadyExists() {
        when(directorRepository.existsByName("Steven Spielberg")).thenReturn(true);

        assertThatThrownBy(() -> rule.apply("Steven Spielberg"))
                .isInstanceOf(DefaultException.class)
                .hasMessage("Director already exists with name: Steven Spielberg");

        verify(directorRepository).existsByName("Steven Spielberg");
    }
}
