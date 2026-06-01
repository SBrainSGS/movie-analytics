package com.sbrain.movieanalytics.dto.response;

import lombok.Data;

import java.util.List;

@Data
public class SeriesDto {
    private Long tmdb_id;

    private String name;

    private String first_air_date;

    private Integer number_of_seasons;

    private Double vote_average;

    private Integer vote_count;

    private List<Integer> genre_ids;

    private List<SeasonDto> seasons;
}
