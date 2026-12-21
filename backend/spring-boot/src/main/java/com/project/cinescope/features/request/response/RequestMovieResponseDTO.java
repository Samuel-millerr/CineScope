package com.project.cinescope.features.request.response;

import com.project.cinescope.features.movie.response.MovieResponseDTO;
import com.project.cinescope.features.request.Request;
import com.project.cinescope.features.request.enums.RequestStatus;
import com.project.cinescope.features.request.enums.RequestType;
import com.project.cinescope.features.user.response.UserResponseDto;

import java.time.LocalDate;

public record   RequestMovieResponseDTO(
        Integer id,
        UserResponseDto user,
        MovieResponseDTO movie,
        RequestType requestType,
        RequestStatus requestStatus,
        String requestBody,
        String comment,
        LocalDate requestDate
) {
    @Deprecated
    public static RequestMovieResponseDTO toResponseDto(Request request) {
        return new RequestMovieResponseDTO(
                request.getId(),
                UserResponseDto.toResponseDto(request.getUser()),
                request.getMovie() != null? MovieResponseDTO.toResponseDto(request.getMovie()) : null,
                request.getType(),
                request.getStatus(),
                request.getRequestBody(),
                request.getComment(),
                request.getRequestDate()
        );
    }
}
