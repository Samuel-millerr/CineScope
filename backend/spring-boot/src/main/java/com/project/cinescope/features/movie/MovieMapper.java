package com.project.cinescope.features.movie;

import com.project.cinescope.core.config.MapperConfiguration;
import com.project.cinescope.features.movie.request.MovieCreateRequestDTO;
import com.project.cinescope.features.movie.request.MovieUpdateRequestDTO;
import com.project.cinescope.features.movie.response.MovieResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(config = MapperConfiguration.class)
public interface MovieMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "genres", ignore = true)
    @Mapping(target = "actors", ignore = true)
    @Mapping(target = "directors", ignore = true)
    @Mapping(target = "requests", ignore = true)
    @Mapping(target = "reviews", ignore = true)
    Movie toEntity(MovieCreateRequestDTO request);

    MovieResponseDTO toResponse(Movie movie);

    List<MovieResponseDTO> toResponseList(List<Movie> movies);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "genres", ignore = true)
    @Mapping(target = "actors", ignore = true)
    @Mapping(target = "directors", ignore = true)
    @Mapping(target = "requests", ignore = true)
    @Mapping(target = "reviews", ignore = true)
    void updateEntity(MovieUpdateRequestDTO request, @MappingTarget Movie movie);

}

