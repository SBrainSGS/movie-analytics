package com.sbrain.movieanalytics.mapper;

import com.sbrain.movieanalytics.model.Genre;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GenreIdMapper {

    public Genre fromId(Integer id) {
        if (id == null) return null;

        Genre genre = new Genre();
        genre.setTmdbId(id.longValue());
        return genre;
    }

    public List<Genre> fromIds(List<Integer> ids) {
        if (ids == null) return List.of();

        return ids.stream()
                .map(this::fromId)
                .toList();
    }
}