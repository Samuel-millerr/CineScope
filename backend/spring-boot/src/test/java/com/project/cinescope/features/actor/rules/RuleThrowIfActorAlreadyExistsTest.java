package com.project.cinescope.features.actor.rules;

import com.project.cinescope.features.actor.ActorRepository;
import com.project.cinescope.core.exception.DefaultException;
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
class RuleThrowIfActorAlreadyExistsTest {

    @Mock
    private ActorRepository actorRepository;

    @InjectMocks
    private RuleThrowIfActorAlreadyExists rule;

    @Test
    void shouldNotThrowWhenActorDoesNotExist() {
        when(actorRepository.existsByName("Tom Hanks")).thenReturn(false);

        assertThatCode(() -> rule.apply("Tom Hanks")).doesNotThrowAnyException();

        verify(actorRepository).existsByName("Tom Hanks");
    }

    @Test
    void shouldThrowConflictWhenActorAlreadyExists() {
        when(actorRepository.existsByName("Tom Hanks")).thenReturn(true);

        assertThatThrownBy(() -> rule.apply("Tom Hanks"))
                .isInstanceOf(DefaultException.class)
                .hasMessage("Actor already exists with name: Tom Hanks");

        verify(actorRepository).existsByName("Tom Hanks");
    }
}
