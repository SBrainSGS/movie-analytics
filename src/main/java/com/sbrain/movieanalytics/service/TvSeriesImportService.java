package com.sbrain.movieanalytics.service;

import com.sbrain.movieanalytics.dto.response.SeasonDto;
import com.sbrain.movieanalytics.dto.response.SeriesDto;
import com.sbrain.movieanalytics.model.Genre;
import com.sbrain.movieanalytics.model.Rating;
import com.sbrain.movieanalytics.model.Season;
import com.sbrain.movieanalytics.model.TvSeries;
import com.sbrain.movieanalytics.repository.TvSeriesRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class TvSeriesImportService {

    private final TmdbService tmdbService;
    private final TvSeriesRepository tvSeriesRepository;

    public TvSeriesImportService(TmdbService tmdbService,
                                 TvSeriesRepository tvSeriesRepository) {
        this.tmdbService = tmdbService;
        this.tvSeriesRepository = tvSeriesRepository;
    }

    @Transactional
    public void importSeries(int page, int year) {

        var seriesList = tmdbService.getSeries(page, year);

        List<TvSeries> entities = seriesList.stream()
                .map(this::mapSeries)
                .toList();

        tvSeriesRepository.saveAll(entities);
    }

    private TvSeries mapSeries(SeriesDto dto) {

        TvSeries series = new TvSeries();

        series.setTmdbId(dto.getTmdb_id());
        series.setTitle(dto.getName());

        series.setReleaseDate(
                dto.getFirst_air_date() != null
                        ? LocalDate.parse(dto.getFirst_air_date())
                        : null
        );

        // ⭐ Rating
        Rating rating = new Rating();
        rating.setImdb(dto.getVote_average());
        rating.setImdbVoteCount(dto.getVote_count());

        series.setRating(rating);

        // Genres
        if (dto.getGenre_ids() != null) {
            List<Genre> genres = dto.getGenre_ids().stream()
                    .map(id -> {
                        Genre g = new Genre();
                        g.setTmdbId(id.longValue());
                        return g;
                    })
                    .toList();
            series.setGenres(genres);
        }

        // Seasons
        List<Season> seasons = dto.getSeasons().stream()
                .map(seasonDto -> mapSeason(seasonDto, series))
                .toList();

        series.setSeasons(seasons);

        return series;
    }

    private Season mapSeason(SeasonDto dto, TvSeries series) {

        Season season = new Season();

        season.setSeasonNumber(dto.getSeason_number());

        season.setReleaseDate(
                dto.getAir_date() != null
                        ? LocalDate.parse(dto.getAir_date())
                        : null
        );

        season.setTvSeries(series);

        // ⭐ Rating создаём отдельно
        Rating rating = new Rating();
        rating.setImdb(dto.getVote_average());
        rating.setImdbVoteCount(dto.getVote_count());

        season.setRating(rating);

        return season;
    }
}