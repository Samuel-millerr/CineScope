package com.project.cinescope.features.review;

import com.project.cinescope.features.review.request.ReviewRequestDTO;
import com.project.cinescope.features.review.response.ReviewResponseDTO;
import com.project.cinescope.core.utils.endpoints.ApiEndpoints;
import com.project.cinescope.core.health.HealthCheckService;
import com.project.cinescope.core.health.response.HealthCheckResponseDto;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping(ApiEndpoints.Reviews.BASE)
public class ReviewController {
    private final ReviewService reviewService;
    private final HealthCheckService healthCheckService;

    public ReviewController(ReviewService reviewService, HealthCheckService healthCheckService) {
        this.reviewService = reviewService;
        this.healthCheckService = healthCheckService;
    }

    @GetMapping("/health")
    public ResponseEntity<HealthCheckResponseDto> health() {
        return ResponseEntity.ok(healthCheckService.healthCheck(this.getClass()));
    }

    @GetMapping
    public ResponseEntity<List<ReviewResponseDTO>> getAll() {
        List<ReviewResponseDTO> responseDtoList = reviewService.getAll();
        return ResponseEntity.status(HttpStatus.OK).body(responseDtoList);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReviewResponseDTO> getById(
            @PathVariable Integer id
    ) {
        ReviewResponseDTO responseDto = reviewService.getById(id);
        return ResponseEntity.status(HttpStatus.OK).body(responseDto);
    }

    @PostMapping
    public ResponseEntity<ReviewResponseDTO> post(
            @RequestBody @Valid ReviewRequestDTO requestDto
    ) {
        ReviewResponseDTO responseDto = reviewService.post(requestDto);

        URI uri = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(responseDto.id())
                .toUri();

        return ResponseEntity.created(uri).body(responseDto);
    };

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Integer id
    ) {
        reviewService.delete(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
