package com.project.cinescope.features.movie.response;

import com.project.cinescope.features.actor.response.ActorResponseDTO;
import com.project.cinescope.features.director.response.DirectorResponseDTO;
import com.project.cinescope.features.movie.Movie;

import java.util.List;

public record MovieResponseDTO(
        Integer id,
        String title,
        Integer duration,
        Integer publicationYear,
        String synopsis,
        String poster,
        List<ActorResponseDTO> actors,
        List<DirectorResponseDTO> directors
) {
    @Deprecated
    public static MovieResponseDTO toResponseDto(Movie movie) {
        return new MovieResponseDTO(
                movie.getId(),
                movie.getTitle(),
                movie.getDuration(),
                movie.getPublicationYear(),
                movie.getSynopsis(),
                movie.getPoster(),
                movie.getActors().stream()
                        .map(ActorResponseDTO::toResponseDto)
                        .toList(),
                movie.getDirectors().stream()
                        .map(DirectorResponseDTO::toResponseDto)
                        .toList()
        );
    }
}
