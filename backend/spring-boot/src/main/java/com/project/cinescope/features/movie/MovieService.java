package com.project.cinescope.features.movie;

import com.project.cinescope.features.movie.request.MovieCreateRequestDTO;
import com.project.cinescope.features.movie.request.MovieUpdateRequestDTO;
import com.project.cinescope.features.movie.response.MovieResponseDTO;

import java.beans.IntrospectionException;
import java.lang.reflect.InvocationTargetException;
import java.util.List;

public interface MovieService {
    List<MovieResponseDTO> getAll();

    MovieResponseDTO getById(Integer id);

    MovieResponseDTO post(MovieCreateRequestDTO requestDto);

    MovieResponseDTO patch(Integer id, MovieUpdateRequestDTO requestDto) throws IllegalAccessException, IntrospectionException, InvocationTargetException;

    void delete(Integer id);
}
