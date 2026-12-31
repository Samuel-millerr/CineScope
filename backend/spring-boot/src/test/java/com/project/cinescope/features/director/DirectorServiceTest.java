package com.project.cinescope.features.director;

import com.project.cinescope.core.exception.DefaultException;
import com.project.cinescope.core.utils.message.MessageEnum;
import com.project.cinescope.features.director.impl.DirectorServiceImpl;
import com.project.cinescope.features.director.request.DirectorRequestDTO;
import com.project.cinescope.features.director.response.DirectorResponseDTO;
import com.project.cinescope.features.director.rules.RuleThrowIfDirectorAlreadyExists;
import org.springframework.http.HttpStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.groups.Tuple.tuple;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DirectorServiceTest {

    @Mock
    private DirectorRepository directorRepository;

    @Mock
    private DirectorMapper directorMapper;

    @Mock
    private RuleThrowIfDirectorAlreadyExists ruleThrowIfDirectorAlreadyExists;

    @InjectMocks
    private DirectorServiceImpl directorService;

    private Director director1;
    private Director director2;
    private Director director3;

    @BeforeEach
    void setUp() {
        director1 = new Director(1, "Steven Spielberg", true, null);
        director2 = new Director(2, "Christopher Nolan", true, null);
        director3 = new Director(3, "Quentin Tarantino", true, null);
    }

    @Test
    @DisplayName("Should return all directors")
    void shouldReturnAllDirectors() {
        when(directorRepository.findAll()).thenReturn(Arrays.asList(director1, director2, director3));
        when(directorMapper.toResponse(any(Director.class))).thenAnswer(invocation -> {
            Director director = invocation.getArgument(0);
            return new DirectorResponseDTO(director.getId(), director.getName());
        });

        List<DirectorResponseDTO> result = directorService.getAll();

        assertThat(result)
                .hasSize(3)
                .extracting(DirectorResponseDTO::id, DirectorResponseDTO::name)
                .containsExactly(
                        tuple(1, "Steven Spielberg"),
                        tuple(2, "Christopher Nolan"),
                        tuple(3, "Quentin Tarantino")
                );
    }

    @Test
    @DisplayName("Should return a director by ID")
    void shouldReturnDirectorById() {
        when(directorRepository.findById(1)).thenReturn(Optional.of(director1));
        when(directorMapper.toResponse(director1)).thenReturn(new DirectorResponseDTO(1, "Steven Spielberg"));

        DirectorResponseDTO result = directorService.getById(1);

        assertThat(result)
                .isNotNull()
                .extracting(DirectorResponseDTO::id, DirectorResponseDTO::name)
                .containsExactly(1, "Steven Spielberg");

        verify(directorRepository, times(1)).findById(1);
    }

    @Test
    @DisplayName("Should throw NOT_FOUND exception when try get director by ID that not exists")
    void shouldThrowNotFoundExceptionWhenTryGetDirectorByIdThatNotExists() {
        when(directorRepository.findById(999)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> directorService.getById(999))
                .isInstanceOf(DefaultException.class)
                .hasMessage("Director not found with id: 999");

        verify(directorRepository, times(1)).findById(999);
    }

    @Test
    @DisplayName("Should create a new director")
    void shouldCreateNewDirector() {
        DirectorRequestDTO requestDto = new DirectorRequestDTO("James Cameron");
        Director newDirector = new Director(4, "James Cameron", true, null);

        doNothing().when(ruleThrowIfDirectorAlreadyExists).apply("James Cameron");
        when(directorMapper.toEntity(requestDto)).thenReturn(newDirector);
        when(directorMapper.toResponse(newDirector)).thenReturn(new DirectorResponseDTO(4, "James Cameron"));
        when(directorRepository.save(any(Director.class))).thenReturn(newDirector);

        DirectorResponseDTO result = directorService.post(requestDto);

        assertThat(result)
                .isNotNull()
                .extracting(DirectorResponseDTO::id, DirectorResponseDTO::name)
                .containsExactly(4, "James Cameron");

        verify(ruleThrowIfDirectorAlreadyExists).apply("James Cameron");
        verify(directorRepository, times(1)).save(any(Director.class));
    }

    @Test
    @DisplayName("Should throw CONFLICT exception when try save director with director name already exists")
    void shouldThrowConflictExceptionWhenTrySaveDirectorWithDirectorNameAlreadyExists() {
        DirectorRequestDTO requestDto = new DirectorRequestDTO("Steven Spielberg");

        doThrow(new DefaultException(
                HttpStatus.CONFLICT,
                MessageEnum.DUPLICATE.formatDetailedTemplate("Director", "name", "Steven Spielberg")
        )).when(ruleThrowIfDirectorAlreadyExists).apply("Steven Spielberg");

        assertThatThrownBy(() -> directorService.post(requestDto))
                .isInstanceOf(DefaultException.class)
                .hasMessage("Director already exists with name: Steven Spielberg");

        verify(ruleThrowIfDirectorAlreadyExists).apply("Steven Spielberg");
        verify(directorRepository, never()).save(any(Director.class));
    }

    @Test
    @DisplayName("Should update an existing director")
    void shouldUpdateExistingDirector() {
        DirectorRequestDTO updateDirector = new DirectorRequestDTO("Steven Spielberg Updated");
        Director existingDirector = new Director(1, "Steven Spielberg", true, null);
        Director updatedDirector = new Director(1, "Steven Spielberg Updated", true, null);

        when(directorRepository.findById(1)).thenReturn(Optional.of(existingDirector));
        doAnswer(invocation -> {
            DirectorRequestDTO request = invocation.getArgument(0);
            Director director = invocation.getArgument(1);
            director.setName(request.name());
            return null;
        }).when(directorMapper).updateEntity(any(DirectorRequestDTO.class), any(Director.class));
        when(directorRepository.save(any(Director.class))).thenReturn(updatedDirector);
        when(directorMapper.toResponse(updatedDirector)).thenReturn(new DirectorResponseDTO(1, "Steven Spielberg Updated"));

        DirectorResponseDTO result = directorService.patch(1, updateDirector);

        assertThat(result)
                .isNotNull()
                .extracting(DirectorResponseDTO::id, DirectorResponseDTO::name)
                .containsExactly(1, "Steven Spielberg Updated");

        verify(directorRepository, times(1)).findById(1);
        verify(directorRepository, times(1)).save(any(Director.class));
    }

    @Test
    @DisplayName("Should throw NOT_FOUND exception when try patch director by ID that not exists")
    void shouldThrowNotFoundExceptionWhenTryPatchDirectorByIdThatNotExists() {
        DirectorRequestDTO updateDto = new DirectorRequestDTO("Non-Existent Director");

        when(directorRepository.findById(999)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> directorService.patch(999, updateDto))
                .isInstanceOf(DefaultException.class)
                .hasMessage("Director not found with id: 999");

        verify(directorRepository, times(1)).findById(999);
        verify(directorRepository, never()).save(any(Director.class));
    }

    @Test
    @DisplayName("Should delete an existing director")
    void shouldDeleteDirector() {
        when(directorRepository.findById(1)).thenReturn(Optional.of(director1));

        directorService.delete(1);

        verify(directorRepository, times(1)).findById(1);
        assertThat(director1.getActive()).isFalse();
        verify(directorRepository, times(1)).save(director1);
    }

    @Test
    @DisplayName("Should throw NOT_FOUND exception when try delete director by ID that not exists")
    void shouldThrowNotFoundExceptionWhenTryDeleteDirectorByIdThatNotExists() {
        when(directorRepository.findById(999)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> directorService.delete(999))
                .isInstanceOf(DefaultException.class)
                .hasMessage("Director not found with id: 999");

        verify(directorRepository, times(1)).findById(999);
        verify(directorRepository, never()).save(any(Director.class));
    }
}
