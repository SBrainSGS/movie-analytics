package com.sbrain.movieanalytics.repository;

import com.sbrain.movieanalytics.model.Rating;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RatingRepository extends JpaRepository<Rating, Integer> {
}
