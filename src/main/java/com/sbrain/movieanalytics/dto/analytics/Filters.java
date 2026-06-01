package com.sbrain.movieanalytics.dto.analytics;

import lombok.Data;

import java.util.List;
import java.util.Date;

@Data
public class Filters {
    private MinMaxFilter<Integer> budget;
    private MinMaxFilter<Integer> revenue;
    private MinMaxFilter<Date> releaseDate;
    private MinMaxFilter<Integer> rating;
    private List<String> genres;
}