package com.filmscoreph.filmscoreph_backend.repository;

import com.filmscoreph.filmscoreph_backend.model.Movie;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MovieRepository extends JpaRepository<Movie, Long> {

    Page<Movie> findByTitleContainingIgnoreCase(String title, Pageable pageable);

    Page<Movie> findByType(Movie.Type type, Pageable pageable);
    Page<Movie> findByReleaseYear(Integer releaseYear, Pageable pageable);
    Page<Movie> findByLanguageIgnoreCase(String language, Pageable pageable);
    Page<Movie> findAllByOrderByViewCountDesc(Pageable pageable);

    @Query("""
        SELECT m FROM Movie m
        LEFT JOIN Review r ON r.movie = m
        GROUP BY m
        ORDER BY m.createdAt DESC, COALESCE(AVG(r.rating), 0) DESC
        """)
    Page<Movie> findAllByOrderByCreatedAtDesc(Pageable pageable);

    @Query("SELECT m FROM Movie m JOIN Review r ON r.movie = m GROUP BY m ORDER BY AVG(r.rating) DESC")
    Page<Movie> findTopRatedMovies(Pageable pageable);

    @Query("SELECT m FROM Movie m JOIN m.genres g WHERE g.id = :genreId")
    Page<Movie> findByGenreId(@Param("genreId") Long genreId, Pageable pageable);

    @Query("SELECT AVG(r.rating) FROM Review r")
    Double getOverallAverageRating();

    @Query("SELECT SUM(m.viewCount) FROM Movie m")
    Long getTotalViewCount();
}