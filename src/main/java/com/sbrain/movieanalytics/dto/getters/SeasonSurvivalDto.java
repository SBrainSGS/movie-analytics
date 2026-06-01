package com.sbrain.movieanalytics.dto.getters;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SeasonSurvivalDto {
    private Integer seasonCount;
    private Long seriesCount;
}