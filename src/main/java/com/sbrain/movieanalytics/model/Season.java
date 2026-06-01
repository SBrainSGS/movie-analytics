package com.sbrain.movieanalytics.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "seasons")
public class Season {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer seasonNumber;

    private LocalDate releaseDate;

    @ManyToOne
    @JoinColumn(name = "tv_series_id")
    private TvSeries tvSeries;

    @OneToOne(cascade = CascadeType.PERSIST)
    @JoinColumn(name = "rating_id")
    private Rating rating;
}
