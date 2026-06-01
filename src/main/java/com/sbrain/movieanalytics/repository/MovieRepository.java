package com.sbrain.movieanalytics.repository;

import com.sbrain.movieanalytics.dto.getters.*;
import com.sbrain.movieanalytics.model.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface MovieRepository extends JpaRepository<Movie, Integer> {

    @Query(value = """
    WITH yearly AS (
        SELECT
            EXTRACT(YEAR FROM m.release_date)::int AS year,
            COUNT(*)::double precision AS total
        FROM movies m
        GROUP BY EXTRACT(YEAR FROM m.release_date)
    ),
    latest AS (
        SELECT * FROM yearly ORDER BY year DESC LIMIT 1
    ),
    prev AS (
        SELECT * FROM yearly ORDER BY year DESC OFFSET 1 LIMIT 1
    )
    SELECT
        l.total,
        (l.total - COALESCE(p.total, 0)) AS difference
    FROM latest l
    LEFT JOIN prev p ON true
""", nativeQuery = true)
    List<Object[]> getMovieCountByYear(@Param("year") Integer year);

    @Query("""
        SELECT AVG(r.imdb)
        FROM Movie m
        JOIN m.rating r
        WHERE r.imdb IS NOT NULL
    """)
    Double getGlobalAverageRating();

    @Query(value = """
    SELECT
        EXTRACT(YEAR FROM m.release_date) AS year,
        AVG(
            (
                (r.imdb_vote_count * r.imdb)
                +
                (:minimumVotes * :globalAverage)
            )
            /
            (r.imdb_vote_count + :minimumVotes)
        ) AS value
    FROM movies m
    JOIN ratings r ON r.id = m.rating_id
    WHERE EXTRACT(YEAR FROM m.release_date) BETWEEN :startYear AND :endYear
      AND r.imdb IS NOT NULL
      AND r.imdb_vote_count IS NOT NULL
    GROUP BY year
    ORDER BY year
""", nativeQuery = true)
    List<YearRatingDto> getAverageWeightedRatingByYears(
            @Param("startYear") Integer startYear,
            @Param("endYear") Integer endYear,
            @Param("minimumVotes") Integer minimumVotes,
            @Param("globalAverage") Double globalAverage
    );

    @Query("""
        SELECT g.name, COUNT(m)
        FROM Movie m
        JOIN m.genres g
        WHERE YEAR(m.releaseDate) = :year
        GROUP BY g.name
    """)
    List<Object[]> getGenreDistribution(@Param("year") Integer year);

    @Query("""
        SELECT new com.sbrain.movieanalytics.dto.getters.GenreRatingDto(
            g.name
        )
        FROM Movie m
        JOIN m.rating r
        JOIN m.genres g
        WHERE (:year IS NULL OR YEAR(m.releaseDate) = :year)
          AND r.imdb IS NOT NULL
          AND r.imdbVoteCount IS NOT NULL
        GROUP BY g.name
        ORDER BY AVG(
            (
                (r.imdbVoteCount * r.imdb)
                +
                (:minimumVotes * :globalAverage)
            )
            /
            (r.imdbVoteCount + :minimumVotes)
        ) ASC
    """)
    List<GenreRatingDto> getMostPopularGenre(
            @Param("year") Integer year,
            @Param("minimumVotes") Integer minimumVotes,
            @Param("globalAverage") Double globalAverage
    );

    @Query(value = """
    SELECT
        EXTRACT(YEAR FROM m.release_date) AS year,
        EXTRACT(MONTH FROM m.release_date) AS month,
        SUM(m.revenue) AS revenue
    FROM movies m
    JOIN ratings r ON r.id = m.rating_id
    WHERE EXTRACT(YEAR FROM m.release_date)
          BETWEEN :startYear AND :endYear
    GROUP BY
        EXTRACT(YEAR FROM m.release_date),
        EXTRACT(MONTH FROM m.release_date)
    ORDER BY year, month
""", nativeQuery = true)
    List<Object[]> getRevenueByMonthRaw(
            @Param("startYear") int startYear,
            @Param("endYear") int endYear
    );

    @Query(value = """
        SELECT
            EXTRACT(YEAR FROM m.release_date) AS year,
            SUM(m.revenue) AS revenue
        FROM movies m
        JOIN ratings r ON r.id = m.rating_id
        WHERE EXTRACT(YEAR FROM m.release_date) IN (:year, :prevYear)
        GROUP BY EXTRACT(YEAR FROM m.release_date)
        ORDER BY year
    """, nativeQuery = true)
    List<Object[]> getRevenueByYears(@Param("year") int year,
                                     @Param("prevYear") int prevYear);

    @Query(value = """
    SELECT
        m.id,
        EXTRACT(YEAR FROM m.release_date) AS year,
        EXTRACT(MONTH FROM m.release_date) AS month,
        m.budget,
        m.revenue,
        r.imdb AS rating,
        g.name
    FROM movies m
    JOIN ratings r ON r.id = m.rating_id
    JOIN movie_genres mg ON mg.movie_id = m.id
    JOIN genres g ON g.tmdb_id = mg.genre_id
     WHERE m.release_date >= COALESCE(:from, DATE '1900-01-01')
       AND m.release_date <= COALESCE(:to, DATE '2999-12-31')
""", nativeQuery = true)
    List<Object[]> fetchRaw(
            @Param("from") LocalDate from,
            @Param("to") LocalDate to
    );
}
