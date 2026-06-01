package com.sbrain.movieanalytics.mapper;

import com.sbrain.movieanalytics.model.Rating;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface RatingMapper {
    default Rating map(Double rating, Integer voteCount) {
        if (rating == null && voteCount == null) return null;

        Rating r = new Rating();

        r.setImdb(rating);

        r.setImdbVoteCount(voteCount);

        return r;
    }
}
