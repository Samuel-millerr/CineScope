package com.project.cinescope.features.movie.request;

import com.project.cinescope.features.movie.Movie;

public record MovieUpdateRequestDTO(
        String title,
        Integer duration,
        Integer publicationYear,
        String synopsis,
        String poster
) {
    @Deprecated
    public static Movie toEntity(MovieUpdateRequestDTO movieRequestDto) {
        Movie movie = new Movie();
        movie.setTitle(movieRequestDto.title());
        movie.setDuration(movieRequestDto.duration());
        movie.setPublicationYear(movieRequestDto.publicationYear());
        movie.setSynopsis(movieRequestDto.synopsis());
        movie.setPoster(movieRequestDto.poster());
        return movie;
    }
}
