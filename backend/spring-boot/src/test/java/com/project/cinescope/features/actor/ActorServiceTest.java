package com.project.cinescope.features.actor;

import com.project.cinescope.features.actor.impl.ActorServiceImpl;
import com.project.cinescope.features.actor.request.ActorRequestDTO;
import com.project.cinescope.features.actor.response.ActorResponseDTO;
import com.project.cinescope.features.actor.rules.RuleThrowIfActorAlreadyExists;
import com.project.cinescope.core.exception.DefaultException;
import com.project.cinescope.core.utils.message.MessageEnum;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.http.HttpStatus;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ActorServiceTest {

    @Mock
    private ActorRepository actorRepository;

    @Mock
    private ActorMapper actorMapper;

    @Mock
    private RuleThrowIfActorAlreadyExists ruleThrowIfActorAlreadyExists;

    @InjectMocks
    private ActorServiceImpl actorService;

    private Actor actor1;
    private Actor actor2;
    private Actor actor3;

    @BeforeEach
    void setUp() {
        actor1 = new Actor(1, "Tom Hanks", "photo1.jpg", true, null);
        actor2 = new Actor(2, "Meryl Streep", "photo2.jpg", true, null);
        actor3 = new Actor(3, "Leonardo DiCaprio", "photo3.jpg", true, null);
    }

    @Test
    @DisplayName("Should return all actors")
    void shouldReturnAllActors() {
        when(actorRepository.findAll()).thenReturn(Arrays.asList(actor1, actor2, actor3));
        when(actorMapper.toResponse(any(Actor.class))).thenAnswer(invocation -> {
            Actor actor = invocation.getArgument(0);
            return new ActorResponseDTO(actor.getId(), actor.getName(), actor.getPhoto());
        });

        List<ActorResponseDTO> result = actorService.getAll();

        assertThat(result)
                .hasSize(3)
                .extracting(ActorResponseDTO::id, ActorResponseDTO::name)
                .containsExactly(
                        tuple(1, "Tom Hanks"),
                        tuple(2, "Meryl Streep"),
                        tuple(3, "Leonardo DiCaprio")
                );
    }

    @Test
    @DisplayName("Should return an actor by ID")
    void shouldReturnActorById() {
        when(actorRepository.findById(1)).thenReturn(Optional.of(actor1));
        when(actorMapper.toResponse(actor1)).thenReturn(new ActorResponseDTO(1, "Tom Hanks", "photo1.jpg"));

        ActorResponseDTO result = actorService.getById(1);

        assertThat(result)
                .isNotNull()
                .extracting(ActorResponseDTO::id, ActorResponseDTO::name, ActorResponseDTO::photo)
                .containsExactly(1, "Tom Hanks", "photo1.jpg");

        verify(actorRepository, times(1)).findById(1);
    }

    @Test
    @DisplayName("Should throw NOT_FOUND exception when try get actor by ID that not exists")
    void shouldThrowNotFoundExceptionWhenTryGetActorByIdThatNotExists() {
        when(actorRepository.findById(999)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> actorService.getById(999))
                .isInstanceOf(DefaultException.class)
                .hasMessage("Actor not found with id: 999");

        verify(actorRepository, times(1)).findById(999);
    }

    @Test
    @DisplayName("Should create a new actor")
    void shouldCreateNewActor() {
        ActorRequestDTO requestDto = new ActorRequestDTO("Tom Cruise", "photo_cruise.jpg");
        Actor newActor = new Actor(4, "Tom Cruise", "photo_cruise.jpg", true, null);

        doNothing().when(ruleThrowIfActorAlreadyExists).apply("Tom Cruise");
        when(actorMapper.toEntity(requestDto)).thenReturn(newActor);
        when(actorMapper.toResponse(newActor)).thenReturn(new ActorResponseDTO(4, "Tom Cruise", "photo_cruise.jpg"));
        when(actorRepository.save(any(Actor.class))).thenReturn(newActor);

        ActorResponseDTO result = actorService.post(requestDto);

        assertThat(result)
                .isNotNull()
                .extracting(ActorResponseDTO::id, ActorResponseDTO::name, ActorResponseDTO::photo)
                .containsExactly(4, "Tom Cruise", "photo_cruise.jpg");

        verify(ruleThrowIfActorAlreadyExists).apply("Tom Cruise");
        verify(actorRepository, times(1)).save(any(Actor.class));
    }

    @Test
    @DisplayName("Should throw CONFLICT exception when try save actor with actor name already exists")
    void shouldThrowConflictExceptionWhenTrySaveActorWithActorNameAlreadyExists() {
        ActorRequestDTO requestDto = new ActorRequestDTO("Tom Hanks", "photo.jpg");

        doThrow(new DefaultException(
                HttpStatus.CONFLICT,
                MessageEnum.DUPLICATE.formatDetailedTemplate("Actor", "name", "Tom Hanks")
        )).when(ruleThrowIfActorAlreadyExists).apply("Tom Hanks");

        assertThatThrownBy(() -> actorService.post(requestDto))
                .isInstanceOf(DefaultException.class)
                .hasMessage("Actor already exists with name: Tom Hanks");

        verify(ruleThrowIfActorAlreadyExists).apply("Tom Hanks");
        verify(actorRepository, never()).save(any(Actor.class));
    }

    @Test
    @DisplayName("Should update an existing actor")
    void shouldUpdateExistingActor() {
        ActorRequestDTO updateDto = new ActorRequestDTO("Tom Hanks Updated", "updated_photo.jpg");
        Actor existingActor = new Actor(1, "Tom Hanks", "photo1.jpg", true, null);
        Actor updatedActor = new Actor(1, "Tom Hanks Updated", "updated_photo.jpg", true, null);

        when(actorRepository.findById(1)).thenReturn(Optional.of(existingActor));
        doAnswer(invocation -> {
            ActorRequestDTO request = invocation.getArgument(0);
            Actor actor = invocation.getArgument(1);
            actor.setName(request.name());
            actor.setPhoto(request.photo());
            return null;
        }).when(actorMapper).updateEntity(any(ActorRequestDTO.class), any(Actor.class));
        when(actorRepository.save(any(Actor.class))).thenReturn(updatedActor);
        when(actorMapper.toResponse(updatedActor)).thenReturn(new ActorResponseDTO(1, "Tom Hanks Updated", "updated_photo.jpg"));

        ActorResponseDTO result = actorService.patch(1, updateDto);

        assertThat(result)
                .isNotNull()
                .extracting(ActorResponseDTO::id, ActorResponseDTO::name, ActorResponseDTO::photo)
                .containsExactly(1, "Tom Hanks Updated", "updated_photo.jpg");

        verify(actorRepository, times(1)).findById(1);
        verify(actorRepository, times(1)).save(any(Actor.class));
    }

    @Test
    @DisplayName("Should throw NOT_FOUND exception when try patch actor by ID that not exists")
    void shouldThrowNotFoundExceptionWhenTryPatchActorByIdThatNotExists() {
        ActorRequestDTO updateDto = new ActorRequestDTO("Updated Name", "updated_photo.jpg");

        when(actorRepository.findById(999)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> actorService.patch(999, updateDto))
                .isInstanceOf(DefaultException.class)
                .hasMessage("Actor not found with id: 999");

        verify(actorRepository, times(1)).findById(999);
        verify(actorRepository, never()).save(any(Actor.class));
    }

    @Test
    @DisplayName("Should delete an actor")
    void shouldDeleteActor() {
        when(actorRepository.findById(1)).thenReturn(Optional.of(actor1));

        actorService.delete(1);

        verify(actorRepository, times(1)).findById(1);
        assertThat(actor1.getActive()).isFalse();
        verify(actorRepository, times(1)).save(actor1);
    }

    @Test
    @DisplayName("Should throw NOT_FOUND exception when try delete actor by ID that not exists")
    void shouldThrowNotFoundExceptionWhenTryDeleteActorByIdThatNotExists() {
        when(actorRepository.findById(999)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> actorService.delete(999))
                .isInstanceOf(DefaultException.class)
                .hasMessage("Actor not found with id: 999");

        verify(actorRepository, times(1)).findById(999);
        verify(actorRepository, never()).save(any(Actor.class));
    }
}
