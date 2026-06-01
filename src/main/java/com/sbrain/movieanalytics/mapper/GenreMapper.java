package com.sbrain.movieanalytics.mapper;

import com.sbrain.movieanalytics.dto.response.GenreDto;
import com.sbrain.movieanalytics.model.Genre;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface GenreMapper {
    @Mapping(target = "tmdbId", source = "id")
    Genre toEntity(GenreDto dto);

    @Mapping(source = "tmdbId", target = "id")
    GenreDto toDto(Genre genre);
}
