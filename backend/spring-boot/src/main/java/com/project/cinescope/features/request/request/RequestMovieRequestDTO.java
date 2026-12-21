package com.project.cinescope.features.request.request;

import com.project.cinescope.features.request.Request;
import com.project.cinescope.features.request.enums.RequestType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import tools.jackson.databind.JsonNode;

public record RequestMovieRequestDTO(
        Integer userId,
        Integer movieId,
        @NotNull(message = "Request type is required") RequestType requestType,
        @NotNull(message = "Request body is required") JsonNode requestBody,
        String comment
) {
    @Deprecated
    public static Request toEntity(RequestMovieRequestDTO requestMovieRequestDto) {
        Request request = new Request();
        request.setType(requestMovieRequestDto.requestType());
        request.setComment(requestMovieRequestDto.comment());
        return request;
    }
}
