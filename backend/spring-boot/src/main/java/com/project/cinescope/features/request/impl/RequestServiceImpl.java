package com.project.cinescope.features.request.impl;

import com.project.cinescope.core.exception.DefaultException;
import com.project.cinescope.core.utils.message.ErrorEnum;
import com.project.cinescope.features.auth.service.AuthenticatedUserService;
import com.project.cinescope.features.movie.Movie;
import com.project.cinescope.features.movie.MovieService;
import com.project.cinescope.features.movie.request.MovieCreateRequestDTO;
import com.project.cinescope.features.movie.request.MovieUpdateRequestDTO;
import com.project.cinescope.features.request.Request;
import com.project.cinescope.features.request.mapper.RequestMapper;
import com.project.cinescope.features.request.RequestRepository;
import com.project.cinescope.features.request.RequestService;
import com.project.cinescope.features.request.enums.RequestStatus;
import com.project.cinescope.features.request.enums.RequestType;
import com.project.cinescope.features.request.mapper.RequestPayloadMapper;
import com.project.cinescope.features.request.request.RequestMovieRequestDTO;
import com.project.cinescope.features.request.response.RequestMovieResponseDTO;
import com.project.cinescope.features.user.User;
import com.project.cinescope.features.user.UserRepository;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.beans.IntrospectionException;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.Set;

@Service
public class RequestServiceImpl implements RequestService {

    private final RequestRepository requestRepository;
    private final RequestMapper requestMapper;
    private final RequestPayloadMapper requestPayloadMapper;
    private final UserRepository userRepository;
    private final MovieService movieService;
    private final AuthenticatedUserService authenticatedUserService;

    public RequestServiceImpl(
            RequestRepository requestRepository,
            RequestMapper requestMapper,
            RequestPayloadMapper requestPayloadMapper,
            UserRepository userRepository,
            MovieService movieService,
            AuthenticatedUserService authenticatedUserService
    ) {
        this.requestRepository = requestRepository;
        this.requestMapper = requestMapper;
        this.requestPayloadMapper = requestPayloadMapper;
        this.userRepository = userRepository;
        this.movieService = movieService;
        this.authenticatedUserService = authenticatedUserService;
    }

    @Override
    public List<RequestMovieResponseDTO> getAll() {
        List<Request> requestList = requestRepository.findAll();
        return requestList.stream()
                .map(requestMapper::toResponse)
                .toList();
    }

    @Override
    public RequestMovieResponseDTO getById(Integer id) {
        Request request = findRequestById(id);
        return requestMapper.toResponse(request);
    }

    @Override
    public List<RequestMovieResponseDTO> getRequestsByCurrentUser() {
        User user = authenticatedUserService.getCurrentUser();
        List<Request> requestList = requestRepository.findByUser(user);
        return requestList.stream()
                .map(requestMapper::toResponse)
                .toList();
    }

    @Override
    public List<RequestMovieResponseDTO> getRequestsByUserId(Integer userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new DefaultException(
                                HttpStatus.NOT_FOUND,
                                ErrorEnum.NOT_FOUND.formatDetailedTemplate("User", "id", userId)
                        )
                );

        List<Request> requestList = requestRepository.findByUser(user);
        return requestList.stream()
                .map(requestMapper::toResponse)
                .toList();
    }

    @Override
    public RequestMovieResponseDTO post(RequestMovieRequestDTO request) {
        User user = authenticatedUserService.getCurrentUser();

        Request movieRequest = requestMapper.toEntity(request);
        movieRequest.setUser(user);

        String requestBody = requestPayloadMapper.mapToString(request.requestType(), request.requestBody());
        movieRequest.setRequestBody(requestBody);

        Request createdRequest = requestRepository.save(movieRequest);
        return requestMapper.toResponse(createdRequest);
    }

    @Override
    public RequestMovieResponseDTO updateStatus(
            Integer id,
            RequestStatus requestStatus
    ) {

        Request movieRequest = findRequestById(id);

        switch (requestStatus) {
            case RequestStatus.APPROVED -> {
                if (movieRequest.getType() == RequestType.ADDITION) {
                    MovieCreateRequestDTO movieCreateRequestDTO = requestPayloadMapper.mapAddition(movieRequest.getRequestBody());
                    movieService.post(movieCreateRequestDTO);
                } else if (movieRequest.getType() == RequestType.EDITION) {
                    MovieUpdateRequestDTO movieUpdateRequestDTO = requestPayloadMapper.mapEdition(movieRequest.getRequestBody());
                    movieService.patch(movieRequest.getMovie().getId(), movieUpdateRequestDTO);
                }

                movieRequest.setStatus(requestStatus);
            }
            case RequestStatus.REJECTED -> {
                movieRequest.setStatus(requestStatus);
            }
        }

        requestRepository.save(movieRequest);

        return requestMapper.toResponse(movieRequest);
    }

    @Override
    public void delete(Integer id) {
        Request request = findRequestById(id);

        request.setActive(false);
        requestRepository.save(request);
    }

    @Override
    public void deleteRequestByCurrentUser(Integer id) {
        Request request = findRequestById(id);

        User user = authenticatedUserService.getCurrentUser();

        if (user != request.getUser()) {
            throw new DefaultException(
                    HttpStatus.FORBIDDEN,
                    "You don't have permission to delete another user's requests."
            );
        }

        request.setActive(false);
        requestRepository.save(request);
    }

    private Request findRequestById(Integer id) {
        return requestRepository.findById(id)
                .orElseThrow(() -> new DefaultException(
                                HttpStatus.NOT_FOUND,
                                ErrorEnum.NOT_FOUND.formatDetailedTemplate("Request", "id", id)
                        )
                );
    }
}
