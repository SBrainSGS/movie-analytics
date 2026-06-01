package com.sbrain.movieanalytics.service;

import com.sbrain.movieanalytics.dto.response.GenreDto;
import com.sbrain.movieanalytics.dto.response.MovieDto;
import com.sbrain.movieanalytics.dto.response.SeasonDto;
import com.sbrain.movieanalytics.dto.response.SeriesDto;
import com.sbrain.movieanalytics.dto.tmdb.genre.TmdbGenreDto;
import com.sbrain.movieanalytics.dto.tmdb.movie.TmdbMovieDiscoverDto;
import com.sbrain.movieanalytics.dto.tmdb.series.TmdbEpisodeDto;
import com.sbrain.movieanalytics.dto.tmdb.series.TmdbSeasonDto;
import com.sbrain.movieanalytics.dto.tmdb.series.TmdbSeriesDiscoverDto;
import com.sbrain.movieanalytics.integration.tmdb.TmdbClient;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class TmdbService {

    private final TmdbClient tmdbClient;

    public TmdbService(TmdbClient tmdbClient) {
        this.tmdbClient = tmdbClient;
    }

    public List<MovieDto> getMovies(int page, int year) {
        var movies = tmdbClient.getMoviesByYear(page, year);

        return movies.getResults().stream()
                .map(this::mapMovieWithDetails)
                .toList();
    }

    private MovieDto mapMovieWithDetails(TmdbMovieDiscoverDto movie) {
        MovieDto movieDto = new MovieDto();

        movieDto.setTmdbId(movie.getId());
        movieDto.setTitle(movie.getTitle());
        movieDto.setReleaseDate(movie.getRelease_date());
        movieDto.setVoteCount(movie.getVote_count());
        movieDto.setRating(movie.getVote_average());
        movieDto.setGenres(movie.getGenre_ids());

        var details = tmdbClient.getMovieDetailsById(movie.getId());

        movieDto.setBudget(details.getBudget());
        movieDto.setRevenue(details.getRevenue());
        movieDto.setImdbId(details.getImdb_id());
        return movieDto;
    }

    public List<GenreDto> getMovieGenres() {
        var genres = tmdbClient.getMovieGenres();

        return genres.getResults().stream()
                .map(this::mapGenres)
                .toList();
    }

    public List<GenreDto> getSeriesGenres() {
        var genres = tmdbClient.getSeriesGenres();

        return genres.getResults().stream()
                .map(this::mapGenres)
                .toList();
    }

    private GenreDto mapGenres(TmdbGenreDto genres) {
        GenreDto genreDto = new GenreDto();

        genreDto.setName(genres.getName());
        genreDto.setId(genres.getId());

        return genreDto;
    }

    public List<SeriesDto> getSeries(int page, int year) {
        var series = tmdbClient.getSeriesByYear(page, year);

        return series.getResults().stream()
                .map(this::mapSeriesWithDetailsAndSeasons)
                .toList();
    }

    private SeriesDto mapSeriesWithDetailsAndSeasons(TmdbSeriesDiscoverDto series) {
        SeriesDto seriesDto = new SeriesDto();

        seriesDto.setTmdb_id(series.getId());
        seriesDto.setName(series.getName());
        seriesDto.setFirst_air_date(series.getFirst_air_date());
        seriesDto.setGenre_ids(series.getGenre_ids());
        seriesDto.setVote_average(series.getVote_average());
        seriesDto.setVote_count(series.getVote_count());

        var details = tmdbClient.getSeriesDetailsById(series.getId());

        seriesDto.setNumber_of_seasons(details.getNumber_of_seasons());
        List<SeasonDto> seasons = new ArrayList<>();
        for(var i = 1; i <= details.getNumber_of_seasons(); i++) {
            TmdbSeasonDto season = tmdbClient.getSeriesSeasonById(series.getId(), i);
            SeasonDto seasonDto = mapSeason(season);

            seasons.add(seasonDto);
        }

        seriesDto.setSeasons(seasons);

        return seriesDto;
    }

    private SeasonDto mapSeason(TmdbSeasonDto season) {
        SeasonDto dto = new SeasonDto();
        dto.setSeason_number(season.getSeason_number());
        dto.setEpisodes(season.getEpisodes());
        dto.setAir_date(season.getAir_date());
        dto.setTmdb_id(season.getId());
        dto.setVote_average(season.getVote_average());
        int voteCount = season.getEpisodes().stream()
                .mapToInt(TmdbEpisodeDto::getVote_count)
                .sum();
        dto.setVote_count(voteCount);
        return dto;
    }
}
