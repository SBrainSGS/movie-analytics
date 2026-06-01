package com.sbrain.movieanalytics.model;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "ratings")
public class Rating {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Double kinopoisk;

    private Double imdb;

    private Integer kinopoiskVoteCount;

    private Integer imdbVoteCount;
}
