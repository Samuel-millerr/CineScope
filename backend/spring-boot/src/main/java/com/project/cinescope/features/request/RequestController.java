package com.project.cinescope.features.request;

import com.project.cinescope.features.auth.service.AuthenticatedUserService;
import com.project.cinescope.features.request.enums.RequestStatus;
import com.project.cinescope.features.request.request.RequestMovieRequestDTO;
import com.project.cinescope.features.request.response.RequestMovieResponseDTO;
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
@RequestMapping(ApiEndpoints.Requests.BASE)
public class RequestController {
    private final RequestService requestService;
    private final HealthCheckService healthCheckService;

    public RequestController(RequestService requestService, HealthCheckService healthCheckService, AuthenticatedUserService authenticatedUserService) {
        this.requestService = requestService;
        this.healthCheckService = healthCheckService;
    }

    @GetMapping("/health")
    public ResponseEntity<HealthCheckResponseDto> health() {
        return ResponseEntity.ok(healthCheckService.healthCheck(this.getClass()));
    }

    @GetMapping
    public ResponseEntity<List<RequestMovieResponseDTO>> getAll() {
        List<RequestMovieResponseDTO> response = requestService.getAll();
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RequestMovieResponseDTO> getById(
            @PathVariable Integer id
    ) {
        RequestMovieResponseDTO response = requestService.getById(id);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PostMapping
    public ResponseEntity<RequestMovieResponseDTO> post(
            @RequestBody @Valid RequestMovieRequestDTO request
    ) {
        RequestMovieResponseDTO response = requestService.post(request);

        URI uri = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();

        return ResponseEntity.created(uri).body(response);
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<RequestMovieResponseDTO> approveRequest(
        @PathVariable Integer id,
        @RequestParam(required = false, defaultValue = "APPROVED") RequestStatus requestStatus
    ) {
        return ResponseEntity.status(HttpStatus.OK).body(requestService.updateStatus(id, requestStatus));
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<RequestMovieResponseDTO> rejectionRequest(
            @PathVariable Integer id,
            @RequestParam(required = false, defaultValue = "REJECTED") RequestStatus requestStatus
    ) {
        return ResponseEntity.status(HttpStatus.OK).body(requestService.updateStatus(id, requestStatus));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Integer id
    ) {
        requestService.delete(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
