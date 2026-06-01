package com.sbrain.movieanalytics.service;

import com.sbrain.movieanalytics.mapper.MovieMapper;
import com.sbrain.movieanalytics.repository.MovieRepository;
import org.springframework.stereotype.Service;

@Service
public class MovieImportService {

    private final TmdbService tmdbService;
    private final MovieRepository movieRepository;
    private final MovieMapper movieMapper;

    public MovieImportService(TmdbService tmdbService,
                              MovieRepository movieRepository,
                              MovieMapper movieMapper) {
        this.tmdbService = tmdbService;
        this.movieRepository = movieRepository;
        this.movieMapper = movieMapper;
    }

    public void importMovies(int page, int year) {
        var movies = tmdbService.getMovies(page, year);
        var entities = movies.stream()
                .map(movieMapper::toEntity)
                .toList();

        movieRepository.saveAll(entities);
    }
}