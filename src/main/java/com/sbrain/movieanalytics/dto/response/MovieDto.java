package com.sbrain.movieanalytics.dto.response;

import lombok.Data;

import java.util.List;

@Data
public class MovieDto {

    private Long tmdbId;

    private String imdbId;

    private String title;

    private String releaseDate;

    private Long budget;

    private Long revenue;

    private Double rating;

    private Integer voteCount;

    private List<Integer> genres;
}
