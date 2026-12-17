package com.project.cinescope.features.movie;

import com.project.cinescope.features.movie.request.MovieCreateRequestDTO;
import com.project.cinescope.features.movie.request.MovieUpdateRequestDTO;
import com.project.cinescope.features.movie.response.MovieResponseDTO;
import com.project.cinescope.core.utils.endpoints.ApiEndpoints;
import com.project.cinescope.core.health.HealthCheckService;
import com.project.cinescope.core.health.response.HealthCheckResponseDto;
import jakarta.validation.Valid;
import lombok.SneakyThrows;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping(ApiEndpoints.Movies.BASE)
public class MovieController {
    private final MovieService movieService;
    private final HealthCheckService healthCheckService;

    public MovieController(MovieService movieService, HealthCheckService healthCheckService) {
        this.movieService = movieService;
        this.healthCheckService = healthCheckService;
    }

    @GetMapping("/health")
    public ResponseEntity<HealthCheckResponseDto> health() {
        return ResponseEntity.ok(healthCheckService.healthCheck(this.getClass()));
    }

    @GetMapping
    public ResponseEntity<List<MovieResponseDTO>> getAll() {
        List<MovieResponseDTO> responseDtoList = movieService.getAll();
        return ResponseEntity.status(HttpStatus.OK).body(responseDtoList);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MovieResponseDTO> getById(
            @PathVariable Integer id
    ) {
        MovieResponseDTO responseDto = movieService.getById(id);
        return ResponseEntity.status(HttpStatus.OK).body(responseDto);
    }

    @PostMapping
    public ResponseEntity<MovieResponseDTO> post(
            @RequestBody @Valid MovieCreateRequestDTO requestDto
    ) {
        MovieResponseDTO responseDto = movieService.post(requestDto);

        URI uri = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(responseDto.id())
                .toUri();

        return ResponseEntity.created(uri).body(responseDto);
    }

    @SneakyThrows
    @PatchMapping("/{id}")
    public ResponseEntity<MovieResponseDTO> patch(
            @PathVariable Integer id,
            @RequestBody @Valid MovieUpdateRequestDTO requestDto
    ) {
        MovieResponseDTO movieResponseDto = movieService.patch(id, requestDto);
        return ResponseEntity.status(HttpStatus.OK).body(movieResponseDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Integer id
    ) {
        movieService.delete(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
