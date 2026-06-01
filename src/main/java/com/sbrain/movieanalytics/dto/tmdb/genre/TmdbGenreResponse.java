package com.sbrain.movieanalytics.dto.tmdb.genre;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;

@Data
public class TmdbGenreResponse {

    @JsonProperty("genres")
    private List<TmdbGenreDto> results;
}
