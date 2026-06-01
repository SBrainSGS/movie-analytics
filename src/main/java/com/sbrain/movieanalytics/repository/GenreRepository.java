package com.sbrain.movieanalytics.repository;

import com.sbrain.movieanalytics.model.Genre;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GenreRepository extends JpaRepository<Genre, Integer>{
}
