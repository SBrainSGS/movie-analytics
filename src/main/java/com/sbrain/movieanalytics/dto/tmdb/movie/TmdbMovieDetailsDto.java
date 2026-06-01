package com.sbrain.movieanalytics.dto.tmdb.movie;

import lombok.Data;

@Data
public class TmdbMovieDetailsDto {

    private String imdb_id;

    private Long budget;

    private Long revenue;
}