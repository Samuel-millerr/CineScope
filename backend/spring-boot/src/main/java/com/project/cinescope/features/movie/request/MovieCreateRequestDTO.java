package com.project.cinescope.features.movie.request;

import com.project.cinescope.features.movie.Movie;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MovieCreateRequestDTO(
        @NotBlank(message = "Movie title cannot be blank") String title,
        @NotNull(message = "Movie duration cannot be null") Integer duration,
        @NotNull(message = "Movie publication year cannot be null") Integer publicationYear,
        String synopsis,
        String poster
) {
    @Deprecated
    public static Movie toEntity(MovieCreateRequestDTO movieRequestDto) {
        Movie movie = new Movie();
        movie.setTitle(movieRequestDto.title());
        movie.setDuration(movieRequestDto.duration());
        movie.setPublicationYear(movieRequestDto.publicationYear());
        movie.setSynopsis(movieRequestDto.synopsis());
        movie.setPoster(movieRequestDto.poster());
        return movie;
    }
}