package com.sbrain.movieanalytics.controller;

import com.sbrain.movieanalytics.dto.analytics.*;
import com.sbrain.movieanalytics.dto.getters.*;
import com.sbrain.movieanalytics.dto.response.RevenueByMonthResponse;
import com.sbrain.movieanalytics.service.MovieAnalyticsService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/films")
@RequiredArgsConstructor
public class MovieAnalyticsController {

    private final MovieAnalyticsService movieAnalyticsService;

    @GetMapping("/get_count_by_year")
    public List<YearDiffDto> getCountByYear(
            @RequestParam(required = false, name = "year")
            Integer year
    ) {
        return movieAnalyticsService.getMovieCountByYear(year);
    }

    @GetMapping("/get_avg_rating_by_year")
    public List<YearRatingDto> getAvgRatingByYear(
            @RequestParam(name = "start_year")
            Integer startYear,

            @RequestParam(name = "end_year")
            Integer endYear
    ) {

        return movieAnalyticsService.getAverageRatingByYears(
                startYear,
                endYear
        );
    }

    @GetMapping("/get_genre_chart")
    public List<GenreChartDto> getGenreChart(
            @RequestParam(name = "year")
            Integer year
    ) {

        return movieAnalyticsService.getGenreChart(year);
    }

    @GetMapping("/get_most_popular_genre")
    public GenreRatingDto getMostPopularGenre(
            @RequestParam(required = false, name = "year")
            Integer year
    ) {

        return movieAnalyticsService.getMostPopularGenre(year);
    }

    @GetMapping("/get_revenue_by_month")
    public RevenueByMonthResponse getRevenueByMonth(
            @RequestParam int startYear,
            @RequestParam int endYear
    ) {
        return movieAnalyticsService.getRevenueByMonth(startYear, endYear);
    }

    @GetMapping("/get_revenue_by_year")
    public YearRevenueDto getRevenueByYear(@RequestParam int year) {
        return movieAnalyticsService.getRevenueByYear(year);
    }

    @PostMapping("/analytics")
    public List<AnalyticsResponseDto> analytics(@RequestBody AnalyticsRequest request) {
        return movieAnalyticsService.getAnalytics(request);
    }
}