package com.sbrain.movieanalytics.mapper;

import com.sbrain.movieanalytics.dto.response.MovieDto;
import com.sbrain.movieanalytics.model.Movie;
import com.sbrain.movieanalytics.model.Rating;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", uses = {GenreIdMapper.class})
public interface MovieMapper {

    @Mapping(source = "releaseDate", target = "releaseDate")
    @Mapping(source = "genres", target = "genres")
    @Mapping(target = "rating", ignore = true)
    Movie toEntity(MovieDto dto);

    @AfterMapping
    default void mapRating(MovieDto dto, @MappingTarget Movie movie) {
        if (dto.getRating() != null || dto.getVoteCount() != null) {
            Rating r = new Rating();
            r.setImdb(dto.getRating());
            r.setImdbVoteCount(dto.getVoteCount());
            movie.setRating(r);
        }
    }
}