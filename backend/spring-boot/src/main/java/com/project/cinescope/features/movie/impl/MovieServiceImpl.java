package com.project.cinescope.features.movie.impl;

import com.project.cinescope.features.movie.Movie;
import com.project.cinescope.features.movie.MovieMapper;
import com.project.cinescope.features.movie.MovieRepository;
import com.project.cinescope.features.movie.MovieService;
import com.project.cinescope.features.movie.request.MovieCreateRequestDTO;
import com.project.cinescope.features.movie.request.MovieUpdateRequestDTO;
import com.project.cinescope.features.movie.response.MovieResponseDTO;
import com.project.cinescope.core.exception.DefaultException;
import com.project.cinescope.core.utils.message.ErrorEnum;
import com.project.cinescope.features.movie.rules.RuleIfMovieAlreadyExistsByName;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.beans.IntrospectionException;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;

@Service
public class MovieServiceImpl implements MovieService {

    private final MovieRepository movieRepository;
    private final MovieMapper movieMapper;
    private final RuleIfMovieAlreadyExistsByName ruleIfMovieAlreadyExistsByName;

    public MovieServiceImpl(MovieRepository movieRepository, MovieMapper movieMapper, RuleIfMovieAlreadyExistsByName ruleIfMovieAlreadyExistsByName) {
        this.movieRepository = movieRepository;
        this.movieMapper = movieMapper;
        this.ruleIfMovieAlreadyExistsByName = ruleIfMovieAlreadyExistsByName;
    }

    @Override
    public List<MovieResponseDTO> getAll() {
        List<Movie> movieList = movieRepository.findAll();
        return movieList.stream()
                .map(movieMapper::toResponse)
                .toList();
    }

    @Override
    public MovieResponseDTO getById(Integer id) {
        Movie movie = findMovieById(id);
        return movieMapper.toResponse(movie);
    }

    @Override
    public MovieResponseDTO post(MovieCreateRequestDTO requestDto) {
        String movieTitle = requestDto.title();

        ruleIfMovieAlreadyExistsByName.apply(movieTitle);

        Movie movie = movieMapper.toEntity(requestDto);
        Movie createdMovie = movieRepository.save(movie);

        return movieMapper.toResponse(createdMovie);
    }

    @Override
    public MovieResponseDTO patch(Integer id, MovieUpdateRequestDTO requestDto) {
        Movie movie = findMovieById(id);

        movieMapper.updateEntity(requestDto, movie);

        Movie updatedMovie = movieRepository.save(movie);
        return movieMapper.toResponse(updatedMovie);
    }

    @Override
    public void delete(Integer id) {
        Movie movie = findMovieById(id);

        movie.setActive(false);
        movieRepository.save(movie);
    }

    private Movie findMovieById(Integer id) {
        return movieRepository.findById(id)
                .orElseThrow(() -> new DefaultException(
                                HttpStatus.NOT_FOUND,
                                ErrorEnum.NOT_FOUND.formatDetailedTemplate("Movie", "id", id)
                        )
                );


    }

}
