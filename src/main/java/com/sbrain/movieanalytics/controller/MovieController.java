package com.sbrain.movieanalytics.controller;

import com.sbrain.movieanalytics.service.GenreImportService;
import com.sbrain.movieanalytics.service.MovieImportService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/movies")
public class MovieController {

    private final MovieImportService movieImportService;
    private final GenreImportService genreImportService;

    public MovieController(MovieImportService movieImportService, GenreImportService genreImportService) {
        this.movieImportService = movieImportService;
        this.genreImportService = genreImportService;
    }

    @PostMapping("/import")
    public void importMovies(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "2025") Integer year
    ) {
        movieImportService.importMovies(page, year);
    }

    @PostMapping("/genres/import")
    public void importGenres() {
        genreImportService.importGenres();
    }
}
