package com.project.cinescope.features.request.mapper;

import com.project.cinescope.core.config.MapperConfiguration;
import com.project.cinescope.features.request.Request;
import com.project.cinescope.features.request.request.RequestMovieRequestDTO;
import com.project.cinescope.features.request.response.RequestMovieResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(config = MapperConfiguration.class)
public interface RequestMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "movie", ignore = true)
    @Mapping(target = "requestDate", ignore = true)
    @Mapping(target = "requestBody", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "type", source = "requestType")
    Request toEntity(RequestMovieRequestDTO request);

    @Mapping(target = "requestType", source = "type")
    @Mapping(target = "requestStatus", source = "status")
    RequestMovieResponseDTO toResponse(Request request);

    List<RequestMovieResponseDTO> toResponseList(List<Request> requests);

}

