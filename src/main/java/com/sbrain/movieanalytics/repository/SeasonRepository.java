package com.sbrain.movieanalytics.repository;

import com.sbrain.movieanalytics.dto.getters.YearRatingDto;
import com.sbrain.movieanalytics.model.Season;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface SeasonRepository extends JpaRepository<Season, Long> {

    @Query(value = """
    WITH target AS (
        SELECT COALESCE(:year, EXTRACT(YEAR FROM MAX(release_date))::int) AS yr
        FROM seasons
    ),
    curr AS (
        SELECT COUNT(*)::double precision AS total
        FROM seasons s, target t
        WHERE EXTRACT(YEAR FROM s.release_date) = t.yr
    ),
    prev AS (
        SELECT COUNT(*)::double precision AS total
        FROM seasons s, target t
        WHERE EXTRACT(YEAR FROM s.release_date) = t.yr - 1
    )
    SELECT curr.total, (curr.total - COALESCE(prev.total, 0)) AS difference
    FROM curr
    LEFT JOIN prev ON true
""", nativeQuery = true)
    List<Object[]> getSeasonCountByYear(@Param("year") Integer year);

    @Query("""
        SELECT AVG(r.imdb)
        FROM Season s
        JOIN s.rating r
        WHERE r.imdb IS NOT NULL
    """)
    Double getGlobalAverageRating();

    @Query(value = """
    SELECT
        EXTRACT(YEAR FROM s.release_date) AS year,
        AVG(
            (
                (r.imdb_vote_count * r.imdb)
                +
                (:minimumVotes * :globalAverage)
            )
            /
            (r.imdb_vote_count + :minimumVotes)
        ) AS value
    FROM seasons s
    JOIN ratings r ON r.id = s.rating_id
    WHERE EXTRACT(YEAR FROM s.release_date) BETWEEN :startYear AND :endYear
      AND r.imdb IS NOT NULL
      AND r.imdb_vote_count IS NOT NULL
    GROUP BY EXTRACT(YEAR FROM s.release_date)
    ORDER BY year
""", nativeQuery = true)
    List<YearRatingDto> getAverageWeightedRatingByYears(
            @Param("startYear") Integer startYear,
            @Param("endYear") Integer endYear,
            @Param("minimumVotes") Integer minimumVotes,
            @Param("globalAverage") Double globalAverage
    );

    @Query(value = """
        SELECT g.name, COUNT(s.id)
        FROM seasons s
        JOIN tv_series tv ON tv.id = s.tv_series_id
        JOIN tv_series_genres tsg ON tsg.tv_series_id = tv.id
        JOIN genres g ON g.tmdb_id = tsg.genre_id
        WHERE EXTRACT(YEAR FROM s.release_date) = :year
        GROUP BY g.name
    """, nativeQuery = true)
    List<Object[]> getGenreDistribution(@Param("year") Integer year);

    @Query(value = """
        SELECT g.name
        FROM seasons s
        JOIN tv_series tv ON tv.id = s.tv_series_id
        JOIN tv_series_genres tsg ON tsg.tv_series_id = tv.id
        JOIN genres g ON g.tmdb_id = tsg.genre_id
        JOIN ratings r ON r.id = s.rating_id
        WHERE (:year IS NULL OR EXTRACT(YEAR FROM s.release_date) = :year)
          AND r.imdb IS NOT NULL
          AND r.imdb_vote_count IS NOT NULL
        GROUP BY g.name
        ORDER BY AVG(
            (r.imdb_vote_count * r.imdb + :minimumVotes * :globalAverage)
            / (r.imdb_vote_count + :minimumVotes)
        ) DESC
        LIMIT 1
    """, nativeQuery = true)
    List<String> getMostPopularGenreRaw(
            @Param("year") Integer year,
            @Param("minimumVotes") Integer minimumVotes,
            @Param("globalAverage") Double globalAverage
    );

    @Query(value = """
    SELECT
        s.id,
        EXTRACT(YEAR FROM s.release_date) AS year,
        EXTRACT(MONTH FROM s.release_date) AS month,
        r.imdb AS rating,
        g.name
    FROM seasons s
    JOIN ratings r ON r.id = s.rating_id
    JOIN tv_series tv ON tv.id = s.tv_series_id
    JOIN tv_series_genres tsg ON tsg.tv_series_id = tv.id
    JOIN genres g ON g.tmdb_id = tsg.genre_id
    WHERE s.release_date >= COALESCE(:from, DATE '1900-01-01')
      AND s.release_date <= COALESCE(:to, DATE '2999-12-31')
""", nativeQuery = true)
    List<Object[]> fetchRaw(
            @Param("from") LocalDate from,
            @Param("to") LocalDate to
    );

    @Query(value = """
    SELECT sub.season_count, COUNT(*) AS series_count
    FROM (
        SELECT tv.id, COUNT(s.id) AS season_count
        FROM tv_series tv
        JOIN seasons s ON s.tv_series_id = tv.id
        WHERE tv.release_date >= CURRENT_DATE - INTERVAL '10 years'
        GROUP BY tv.id
    ) sub
    GROUP BY sub.season_count
    ORDER BY sub.season_count
""", nativeQuery = true)
    List<Object[]> getSurvivalStats();
}