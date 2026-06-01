package com.sbrain.movieanalytics.repository;

import com.sbrain.movieanalytics.model.TvSeries;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TvSeriesRepository extends JpaRepository<TvSeries, Long> {
}