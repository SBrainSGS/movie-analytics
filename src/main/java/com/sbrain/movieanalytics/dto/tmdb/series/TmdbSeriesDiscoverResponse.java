package com.sbrain.movieanalytics.dto.tmdb.series;

import lombok.Data;
import java.util.List;

@Data
public class TmdbSeriesDiscoverResponse {

    private List<TmdbSeriesDiscoverDto> results;
}
