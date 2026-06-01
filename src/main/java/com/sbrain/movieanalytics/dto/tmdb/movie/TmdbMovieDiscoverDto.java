package com.sbrain.movieanalytics.dto.tmdb.movie;

import lombok.Data;
import java.util.List;

@Data
public class TmdbMovieDiscoverDto {

    private Long id;

    private String title;

    private String release_date;

    private Double vote_average;

    private Integer vote_count;

    private List<Integer> genre_ids;
}
