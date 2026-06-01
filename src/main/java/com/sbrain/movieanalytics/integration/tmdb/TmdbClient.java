package com.sbrain.movieanalytics.integration.tmdb;

import com.sbrain.movieanalytics.dto.tmdb.genre.TmdbGenreResponse;
import com.sbrain.movieanalytics.dto.tmdb.movie.TmdbMovieDetailsDto;
import com.sbrain.movieanalytics.dto.tmdb.movie.TmdbMovieDiscoverResponse;
import com.sbrain.movieanalytics.dto.tmdb.series.TmdbSeasonDto;
import com.sbrain.movieanalytics.dto.tmdb.series.TmdbSeriesDetailsDto;
import com.sbrain.movieanalytics.dto.tmdb.series.TmdbSeriesDiscoverResponse;
import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class TmdbClient {

    private final RestClient restClient;

    Dotenv dotenv =  Dotenv.load();
    private final String apiKey = dotenv.get("TMDB_API_KEY");

    public TmdbClient(RestClient restClient) {
        this.restClient = restClient;
    }

    private RestClient.RequestHeadersSpec<?> addAuthorizationHeader(RestClient.RequestHeadersSpec<?> requestHeadersSpec) {
        return requestHeadersSpec.header("Authorization", "Bearer " + apiKey)
                .header("Accept", "application/json");
    }

    public TmdbMovieDiscoverResponse getMoviesByYear(int page, int year) {
        return addAuthorizationHeader(
                restClient.get()
                        .uri(uriBuilder -> uriBuilder
                                .path("/discover/movie")
                                .queryParam("page", page)
                                .queryParam("primary_release_year", year)
                                .build()
                        )
        ).retrieve()
                .body(TmdbMovieDiscoverResponse.class);
    }

    public TmdbGenreResponse getMovieGenres() {
        return addAuthorizationHeader(
                restClient.get()
                        .uri(uriBuilder -> uriBuilder
                                .path("/genre/movie/list")
                                .build()
                        )
        ).retrieve()
                .body(TmdbGenreResponse.class);
    }

    public TmdbGenreResponse getSeriesGenres() {
        return addAuthorizationHeader(
                restClient.get()
                        .uri(uriBuilder -> uriBuilder
                                .path("/genre/tv/list")
                                .build()
                        )
        ).retrieve()
                .body(TmdbGenreResponse.class);
    }

    public TmdbMovieDetailsDto getMovieDetailsById(Long movieId) {
        return addAuthorizationHeader(
                restClient.get()
                        .uri(uriBuilder -> uriBuilder
                                .path("/movie/{id}")
                                .build(movieId)
                        )
        ).retrieve()
                        .body(TmdbMovieDetailsDto.class);
    }

    public TmdbSeriesDiscoverResponse getSeriesByYear(int page, int year) {
        return addAuthorizationHeader(
                restClient.get()
                        .uri(uriBuilder -> uriBuilder
                                .path("/discover/tv")
                                .queryParam("first_air_date_year", year)
                                .queryParam("page", page)
                                .build()
                        )
        ).retrieve()
                .body(TmdbSeriesDiscoverResponse.class);
    }

    public TmdbSeriesDetailsDto getSeriesDetailsById(Long series_id) {
        return addAuthorizationHeader(
                restClient.get()
                        .uri(uriBuilder -> uriBuilder
                                .path("/tv/{series_id}")
                                .build(series_id)
                        )
        ).retrieve()
                        .body(TmdbSeriesDetailsDto.class);
    }

    public TmdbSeasonDto getSeriesSeasonById(Long series_id, Integer season_number) {
        return addAuthorizationHeader(
                restClient.get()
                        .uri(uriBuilder -> uriBuilder
                                .path("/tv/{series_id}/season/{season_number}")
                                .build(series_id, season_number)
                        )
        ).retrieve()
                .body(TmdbSeasonDto.class);
    }
}
