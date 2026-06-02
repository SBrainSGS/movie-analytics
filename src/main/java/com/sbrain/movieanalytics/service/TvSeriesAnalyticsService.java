package com.sbrain.movieanalytics.service;

import com.sbrain.movieanalytics.dto.analytics.*;
import com.sbrain.movieanalytics.dto.getters.*;
import com.sbrain.movieanalytics.dto.getters.SeasonSurvivalDto;
import com.sbrain.movieanalytics.repository.SeasonRepository;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TvSeriesAnalyticsService {

    private final SeasonRepository seasonRepository;

    private static final Integer MINIMUM_VOTES = 1000;

    public List<YearDiffDto> getSeasonCountByYear(Integer year) {
        return seasonRepository.getSeasonCountByYear(year)
                .stream()
                .map(r -> new YearDiffDto(
                        ((Number) r[0]).doubleValue(),
                        ((Number) r[1]).doubleValue()
                ))
                .toList();
    }

    public List<YearRatingDto> getAverageRatingByYears(Integer startYear, Integer endYear) {
        Double globalAverage = seasonRepository.getGlobalAverageRating();
        return seasonRepository.getAverageWeightedRatingByYears(
                startYear,
                endYear,
                MINIMUM_VOTES,
                globalAverage
        );
    }

    public List<GenreChartDto> getGenreChart(Integer year) {
        List<Object[]> raw = seasonRepository.getGenreDistribution(year);

        long total = raw.stream()
                .mapToLong(r -> ((Long) r[1]))
                .sum();

        List<GenreChartDto> result = new ArrayList<>();
        for (Object[] row : raw) {
            String genre = (String) row[0];
            Long count = (Long) row[1];
            double percent = ((double) count / total) * 100.0;
            result.add(new GenreChartDto(genre, Math.round(percent * 100.0) / 100.0));
        }
        return result;
    }

    public GenreRatingDto getMostPopularGenre(Integer year) {
        Double globalAverage = seasonRepository.getGlobalAverageRating();
        return seasonRepository.getMostPopularGenreRaw(year, MINIMUM_VOTES, globalAverage)
                .stream()
                .findFirst()
                .map(GenreRatingDto::new)
                .orElse(null);
    }

    public List<SeasonSurvivalDto> getSurvivalStats() {
        return seasonRepository.getSurvivalStats()
                .stream()
                .map(r -> new SeasonSurvivalDto(
                        ((Number) r[0]).intValue(),
                        ((Number) r[1]).longValue()
                ))
                .toList();
    }

    public List<AnalyticsResponseDto> getAnalytics(AnalyticsRequest req) {
        List<Row> data = seasonRepository.fetchRaw(req.getReleaseDateFrom(), req.getReleaseDateTo())
                .stream()
                .map(this::mapRow)
                .filter(r -> applyFilters(r, req))
                .toList();

        Map<String, Map<String, Double>> grouped = data.stream().collect(Collectors.groupingBy(
                r -> resolveSeriesKey(r, req),
                Collectors.groupingBy(
                        r -> resolveX(r, req),
                        Collectors.averagingDouble(r -> r.rating)
                )
        ));

        return grouped.entrySet().stream()
                .map(entry -> {
                    List<PointDto> series = entry.getValue().entrySet().stream()
                            .sorted(Map.Entry.comparingByKey())
                            .map(e -> new PointDto(e.getKey(), e.getValue()))
                            .toList();

                    if (req.getTimeMode() == TimeMode.MONTH) {
                        series = fillMissingMonths(series, req.getReleaseDateFrom(), req.getReleaseDateTo());
                    }

                    return new AnalyticsResponseDto(entry.getKey(), series);
                })
                .toList();
    }

    private String resolveSeriesKey(Row r, AnalyticsRequest req) {
        return switch (req.getSeriesMode()) {
            case GENRE -> r.genre;
            case YEAR -> String.valueOf(r.year);
            case GLOBAL -> "ALL";
            default -> throw new IllegalArgumentException("Unsupported series mode for TV series: " + req.getSeriesMode());
        };
    }

    private String resolveX(Row r, AnalyticsRequest req) {
        if (req.getTimeMode() == TimeMode.YEAR) {
            return String.valueOf(r.year);
        }
        return String.format("%d-%02d", r.year, r.month);
    }

    private List<PointDto> fillMissingMonths(List<PointDto> input, LocalDate from, LocalDate to) {
        Map<String, Double> map = new HashMap<>();
        for (PointDto p : input) {
            map.put(p.getX(), p.getY());
        }

        List<PointDto> result = new ArrayList<>();
        LocalDate current = from.withDayOfMonth(1);
        while (!current.isAfter(to)) {
            String key = String.format("%d-%02d", current.getYear(), current.getMonthValue());
            result.add(new PointDto(key, map.getOrDefault(key, 0.0)));
            current = current.plusMonths(1);
        }
        return result;
    }

    private boolean applyFilters(Row r, AnalyticsRequest f) {
        if (f.getRatingMin() != null && f.getRatingMin() > 0 && r.rating < f.getRatingMin()) return false;
        if (f.getRatingMax() != null && f.getRatingMax() > 0 && r.rating > f.getRatingMax()) return false;
        if (f.getGenres() != null && !f.getGenres().isEmpty()) {
            if (!f.getGenres().contains(r.genre)) return false;
        }
        return true;
    }

    private Row mapRow(Object[] r) {
        Row row = new Row();
        row.year = ((Number) r[1]).intValue();
        row.month = r[2] != null ? ((Number) r[2]).intValue() : null;
        row.rating = r[3] != null ? ((Number) r[3]).doubleValue() : 0.0;
        row.genre = (String) r[4];
        return row;
    }

    @Data
    private static class Row {
        int year;
        Integer month;
        double rating;
        String genre;
    }
}