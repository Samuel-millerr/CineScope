package com.project.cinescope.features.request.mapper;

import com.project.cinescope.features.movie.request.MovieCreateRequestDTO;
import com.project.cinescope.features.movie.request.MovieUpdateRequestDTO;
import com.project.cinescope.features.request.enums.RequestType;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.Set;

@Component
public class RequestPayloadMapper {

    private final ObjectMapper objectMapper;
    private final Validator validator;

    public RequestPayloadMapper(ObjectMapper objectMapper, Validator validator) {
        this.objectMapper = objectMapper;
        this.validator = validator;
    }

    public String mapToString(RequestType requestType, JsonNode requestBody) {
        return switch (requestType) {
            case ADDITION -> serializeValidated(requestBody, MovieCreateRequestDTO.class);
            case EDITION -> serializeValidated(requestBody, MovieUpdateRequestDTO.class);
        };
    }

    public MovieCreateRequestDTO mapAddition(String requestBody) {
        return objectMapper.readValue(requestBody, MovieCreateRequestDTO.class);
    }

    public MovieUpdateRequestDTO mapEdition(String requestBody) {
        return objectMapper.readValue(requestBody, MovieUpdateRequestDTO.class);
    }


    private <T> String serializeValidated(JsonNode requestBody, Class<T> dtoType) {
        T dto = objectMapper.treeToValue(requestBody, dtoType);
        Set<ConstraintViolation<T>> violations = validator.validate(dto);

        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }

        return objectMapper.writeValueAsString(dto);
    }
}
