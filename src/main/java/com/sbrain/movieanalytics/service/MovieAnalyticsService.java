package com.sbrain.movieanalytics.service;

import com.sbrain.movieanalytics.dto.analytics.*;
import com.sbrain.movieanalytics.dto.getters.*;
import com.sbrain.movieanalytics.dto.response.RevenueByMonthResponse;
import com.sbrain.movieanalytics.repository.MovieRepository;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import java.util.*;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MovieAnalyticsService {

    private final MovieRepository movieRepository;

    private static final Integer MINIMUM_VOTES = 1000;

    public List<YearDiffDto> getMovieCountByYear(Integer year) {

        return movieRepository.getMovieCountByYear(year)
                .stream()
                .map(r -> new YearDiffDto(
                        ((Number) r[0]).doubleValue(),
                        ((Number) r[1]).doubleValue()
                ))
                .toList();
    }

    public List<YearRatingDto> getAverageRatingByYears(
            Integer startYear,
            Integer endYear
    ) {

        Double globalAverage = movieRepository.getGlobalAverageRating();

        return movieRepository.getAverageWeightedRatingByYears(
                startYear,
                endYear,
                MINIMUM_VOTES,
                globalAverage
        );
    }

    public List<GenreChartDto> getGenreChart(Integer year) {

        List<Object[]> raw = movieRepository.getGenreDistribution(year);

        long total = raw.stream()
                .mapToLong(r -> ((Long) r[1]))
                .sum();

        List<GenreChartDto> result = new ArrayList<>();

        for (Object[] row : raw) {

            String genre = (String) row[0];
            Long count = (Long) row[1];

            double percent = ((double) count / total) * 100.0;

            result.add(new GenreChartDto(
                    genre,
                    Math.round(percent * 100.0) / 100.0
            ));
        }

        return result;
    }

    public GenreRatingDto getMostPopularGenre(Integer year) {

        Double globalAverage = movieRepository.getGlobalAverageRating();

        return movieRepository.getMostPopularGenre(
                        year,
                        MINIMUM_VOTES,
                        globalAverage
                )
                .stream()
                .findFirst()
                .orElse(null);
    }

    public RevenueByMonthResponse getRevenueByMonth(int startYear, int endYear) {

        List<Object[]> rows = movieRepository.getRevenueByMonthRaw(startYear, endYear);

        Map<Integer, Map<Integer, Double>> grouped = new HashMap<>();

        for (Object[] r : rows) {

            Integer year = ((Number) r[0]).intValue();
            Integer month = ((Number) r[1]).intValue();
            Double revenue = r[2] == null ? 0.0 : ((Number) r[2]).doubleValue();

            grouped
                    .computeIfAbsent(year, y -> new HashMap<>())
                    .put(month, revenue);
        }

        List<YearlyRevenueDto> result = new ArrayList<>();

        for (int year = startYear; year <= endYear; year++) {

            Map<Integer, Double> months = grouped.getOrDefault(year, new HashMap<>());

            Map<String, Double> normalized = new LinkedHashMap<>();

            normalized.put("january", months.getOrDefault(1, 0.0));
            normalized.put("february", months.getOrDefault(2, 0.0));
            normalized.put("march", months.getOrDefault(3, 0.0));
            normalized.put("april", months.getOrDefault(4, 0.0));
            normalized.put("may", months.getOrDefault(5, 0.0));
            normalized.put("june", months.getOrDefault(6, 0.0));
            normalized.put("july", months.getOrDefault(7, 0.0));
            normalized.put("august", months.getOrDefault(8, 0.0));
            normalized.put("september", months.getOrDefault(9, 0.0));
            normalized.put("october", months.getOrDefault(10, 0.0));
            normalized.put("november", months.getOrDefault(11, 0.0));
            normalized.put("december", months.getOrDefault(12, 0.0));

            result.add(new YearlyRevenueDto(year, normalized));
        }

        return new RevenueByMonthResponse(result);
    }


    public YearRevenueDto getRevenueByYear(int year) {

        List<Object[]> rows = movieRepository.getRevenueByYears(year, year - 1);

        Double current = null;
        Double previous = null;

        for (Object[] r : rows) {
            int y = ((Number) r[0]).intValue();
            Double value = r[1] == null ? 0.0 : ((Number) r[1]).doubleValue();

            if (y == year) current = value;
            if (y == year - 1) previous = value;
        }

        current = current == null ? 0.0 : current;
        previous = previous == null ? 0.0 : previous;

        double diff = previous == 0.0
                ? 100.0
                : ((current - previous) / previous) * 100.0;

        return new YearRevenueDto(current, diff);
    }

    public List<AnalyticsResponseDto> getAnalytics(AnalyticsRequest req) {

        List<Row> data = movieRepository.fetchRaw(req.getReleaseDateFrom(),
                        req.getReleaseDateTo())
                .stream()
                .map(this::mapRow)
                .filter(r -> applyFilters(r, req))
                .toList();

        Map<String, Map<String, Double>> grouped =
                data.stream().collect(Collectors.groupingBy(
                        r -> resolveSeriesKey(r, req),
                        Collectors.groupingBy(
                                r -> resolveX(r, req),
                                Collectors.averagingDouble(r -> extractMetric(r, req.getMetric()))
                        )
                ));

        return grouped.entrySet().stream()
                .map(entry -> {

                    List<PointDto> series = entry.getValue().entrySet().stream()
                            .sorted(Map.Entry.comparingByKey())
                            .map(e -> new PointDto(e.getKey(), e.getValue()))
                            .toList();

                    if (req.getTimeMode() == TimeMode.MONTH) {
                        series = fillMissingMonths(
                                series,
                                req.getReleaseDateFrom(),
                                req.getReleaseDateTo()
                        );
                    }

                    return new AnalyticsResponseDto(
                            entry.getKey(),
                            series
                    );
                })
                .toList();
    }
    private String resolveSeriesKey(Row r, AnalyticsRequest req) {

        return switch (req.getSeriesMode()) {

            case GENRE -> r.genre;

            case YEAR -> String.valueOf(r.year);

            case GLOBAL -> "ALL";

            case BUDGET -> resolveBudgetGroup(r.budget);

            case REVENUE -> resolveRevenueGroup(r.revenue);
        };
    }

    private String resolveBudgetGroup(double budget) {

        if (budget < 10_000_000)
            return "Low Budget";

        if (budget < 100_000_000)
            return "Medium Budget";

        return "High Budget";
    }

    private String resolveRevenueGroup(double revenue) {

        if (revenue < 50_000_000)
            return "Low Revenue";

        if (revenue < 300_000_000)
            return "Medium Revenue";

        return "High Revenue";
    }

    // -------- X AXIS --------
    private String resolveX(Row r, AnalyticsRequest req) {

        if (req.getTimeMode() == TimeMode.YEAR) {
            return String.valueOf(r.year);
        }

        return String.format("%d-%02d", r.year, r.month);
    }

    // -------- METRIC --------
    private double extractMetric(Row r, Metric metric) {
        return switch (metric) {
            case RATING -> r.rating;
            case BUDGET -> r.budget;
            case REVENUE -> r.revenue;
        };
    }

    private List<PointDto> fillMissingMonths(
            List<PointDto> input,
            LocalDate from,
            LocalDate to
    ) {

        Map<String, Double> map = new HashMap<>();

        for (PointDto p : input) {
            map.put(p.getX(), p.getY());
        }

        List<PointDto> result = new ArrayList<>();

        LocalDate current = from.withDayOfMonth(1);

        while (!current.isAfter(to)) {

            String key = String.format(
                    "%d-%02d",
                    current.getYear(),
                    current.getMonthValue()
            );

            result.add(new PointDto(
                    key,
                    map.getOrDefault(key, 0.0)
            ));

            current = current.plusMonths(1);
        }

        return result;
    }

    // -------- FILTERS --------
    private boolean applyFilters(Row r, AnalyticsRequest f) {

        if (f.getBudgetMin() != null && f.getBudgetMin() > 0 && r.budget < f.getBudgetMin()) return false;
        if (f.getBudgetMax() != null && f.getBudgetMax() > 0 && r.budget > f.getBudgetMax()) return false;

        if (f.getRevenueMin() != null && f.getRevenueMin() > 0 && r.revenue < f.getRevenueMin()) return false;
        if (f.getRevenueMax() != null && f.getRevenueMax() > 0 && r.revenue > f.getRevenueMax()) return false;

        if (f.getRatingMin() != null && r.rating < f.getRatingMin()) return false;
        if (f.getRatingMax() != null && r.rating > f.getRatingMax()) return false;

        if (f.getGenres() != null && !f.getGenres().isEmpty()) {
            if (!f.getGenres().contains(r.genre)) return false;
        }

        return true;
    }

    // -------- MAPPER --------
    private Row mapRow(Object[] r) {
        Row row = new Row();
        row.year = ((Number) r[1]).intValue();
        row.month = r[2] != null ? ((Number) r[2]).intValue() : null;
        row.budget = r[3] != null ? ((Number) r[3]).doubleValue() : 0.0;
        row.revenue = r[4] != null ? ((Number) r[4]).doubleValue() : 0.0;
        row.rating = r[5] != null ? ((Number) r[5]).doubleValue() : 0.0;
        row.genre = (String) r[6];
        return row;
    }

    @Data
    private static class Row {
        int year;
        Integer month;
        double budget;
        double revenue;
        double rating;
        String genre;
    }
}