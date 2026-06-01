package com.sbrain.movieanalytics.dto.getters;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GenreChartDto {

    private String genre;
    private Double percentage;
}