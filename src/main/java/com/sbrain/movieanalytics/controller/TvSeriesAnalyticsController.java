package com.sbrain.movieanalytics.controller;

import com.sbrain.movieanalytics.dto.analytics.AnalyticsRequest;
import com.sbrain.movieanalytics.dto.analytics.AnalyticsResponseDto;
import com.sbrain.movieanalytics.dto.getters.*;
import com.sbrain.movieanalytics.dto.getters.SeasonSurvivalDto;
import com.sbrain.movieanalytics.service.TvSeriesAnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tv_series")
@RequiredArgsConstructor
public class TvSeriesAnalyticsController {

    private final TvSeriesAnalyticsService tvSeriesAnalyticsService;

    @GetMapping("/get_count_by_year")
    public List<YearDiffDto> getCountByYear(
            @RequestParam(required = false) Integer year
    ) {
        return tvSeriesAnalyticsService.getSeasonCountByYear(year);
    }

    @GetMapping("/get_avg_rating_by_year")
    public List<YearRatingDto> getAvgRatingByYear(
            @RequestParam(name = "start_year") Integer startYear,
            @RequestParam(name = "end_year") Integer endYear
    ) {
        return tvSeriesAnalyticsService.getAverageRatingByYears(startYear, endYear);
    }

    @GetMapping("/get_genre_chart")
    public List<GenreChartDto> getGenreChart(
            @RequestParam Integer year
    ) {
        return tvSeriesAnalyticsService.getGenreChart(year);
    }

    @GetMapping("/get_most_popular_genre")
    public GenreRatingDto getMostPopularGenre(
            @RequestParam(required = false) Integer year
    ) {
        return tvSeriesAnalyticsService.getMostPopularGenre(year);
    }

    @GetMapping("/survival")
    public List<SeasonSurvivalDto> getSurvivalStats() {
        return tvSeriesAnalyticsService.getSurvivalStats();
    }

    @PostMapping("/analytics")
    public List<AnalyticsResponseDto> analytics(@RequestBody AnalyticsRequest request) {
        return tvSeriesAnalyticsService.getAnalytics(request);
    }
}