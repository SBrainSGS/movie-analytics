package com.sbrain.movieanalytics.dto.tmdb.movie;

import lombok.Data;
import java.util.List;

@Data
public class TmdbMovieDiscoverResponse {

    private Integer page;

    private List<TmdbMovieDiscoverDto> results;

    private Integer total_pages;

    private Integer total_results;
}
