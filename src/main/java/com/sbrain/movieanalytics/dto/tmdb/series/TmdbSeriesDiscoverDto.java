package com.sbrain.movieanalytics.dto.tmdb.series;

import lombok.Data;
import java.util.List;

@Data
public class TmdbSeriesDiscoverDto {

    private Long id;

    private String name;

    private String first_air_date;

    private Double vote_average;

    private Integer vote_count;

    private List<Integer> genre_ids;
}
