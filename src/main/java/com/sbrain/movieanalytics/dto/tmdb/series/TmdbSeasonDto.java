package com.sbrain.movieanalytics.dto.tmdb.series;

import lombok.Data;

import java.util.List;

@Data
public class TmdbSeasonDto {
    private Long id;
    private String air_date;
    private Integer season_number;
    private Double vote_average;
    private List<TmdbEpisodeDto> episodes;
}
