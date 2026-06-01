package com.sbrain.movieanalytics.service;

import com.sbrain.movieanalytics.mapper.GenreMapper;
import com.sbrain.movieanalytics.repository.GenreRepository;
import org.springframework.stereotype.Service;

import java.util.stream.Stream;

@Service
public class GenreImportService {

    private final TmdbService tmdbService;
    private final GenreRepository genreRepository;
    private final GenreMapper genreMapper;

    public GenreImportService(TmdbService tmdbService,
                              GenreRepository genreRepository,
                              GenreMapper genreMapper) {
        this.tmdbService = tmdbService;
        this.genreRepository = genreRepository;
        this.genreMapper = genreMapper;
    }

    public void importGenres() {
        var movieGenres = tmdbService.getMovieGenres();
        var seriesGenres = tmdbService.getSeriesGenres();

        var all = Stream.concat(movieGenres.stream(), seriesGenres.stream())
                .distinct()
                .map(genreMapper::toEntity)
                .toList();

        genreRepository.saveAll(all);
    }
}
