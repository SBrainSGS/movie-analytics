package com.sbrain.movieanalytics.controller;

import com.sbrain.movieanalytics.dto.response.GenreDto;
import com.sbrain.movieanalytics.dto.response.MovieDto;
import com.sbrain.movieanalytics.dto.response.SeriesDto;
import com.sbrain.movieanalytics.service.TmdbService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tmdb")
public class TmdbController {

    private final TmdbService tmdbService;

    public  TmdbController(TmdbService tmdbService) {
        this.tmdbService = tmdbService;
    }

    @GetMapping("/movies")
    public List<MovieDto> getMovies(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "2025") Integer year
    ) {
        return tmdbService.getMovies(page, year);
    }

    @GetMapping("/movies/genres")
    public List<GenreDto> getMovieGenres() {
        return tmdbService.getMovieGenres();
    }

    @GetMapping("/series/genres")
    public List<GenreDto> getSeriesGenres() {
        return tmdbService.getSeriesGenres();
    }

    @GetMapping("/series")
    public List<SeriesDto>  getSeries(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "2025") Integer year
    ) {
        return tmdbService.getSeries(page, year);
    }
}
