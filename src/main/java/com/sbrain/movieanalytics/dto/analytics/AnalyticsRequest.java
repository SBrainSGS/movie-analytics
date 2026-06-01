package com.sbrain.movieanalytics.dto.analytics;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class AnalyticsRequest {

    // filters
    private Integer budgetMin;
    private Integer budgetMax;

    private Integer revenueMin;
    private Integer revenueMax;

    private LocalDate releaseDateFrom;
    private LocalDate releaseDateTo;

    private Integer ratingMin;
    private Integer ratingMax;

    private List<String> genres;

    // axes
    private Metric metric;
    private TimeMode timeMode;
    private SeriesMode seriesMode;
}
