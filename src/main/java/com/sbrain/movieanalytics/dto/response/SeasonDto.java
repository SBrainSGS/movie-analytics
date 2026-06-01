package com.sbrain.movieanalytics.dto.response;

import com.sbrain.movieanalytics.dto.tmdb.series.TmdbEpisodeDto;
import lombok.Data;

import java.util.List;

@Data
public class SeasonDto {

    private Long tmdb_id;

    private String air_date;

    private Integer season_number;

    private Double vote_average;

    private int vote_count;

    private List<TmdbEpisodeDto> episodes;
}
