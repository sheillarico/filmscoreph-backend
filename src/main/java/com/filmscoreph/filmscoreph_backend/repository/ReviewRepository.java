package com.filmscoreph.filmscoreph_backend.repository;

import com.filmscoreph.filmscoreph_backend.model.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository
        extends JpaRepository<Review, Long> {

    // ==========================
    // MOVIE REVIEWS
    // ==========================

    Page<Review> findByMovieId(
            Long movieId,
            Pageable pageable
    );

    // ==========================
    // USER + MOVIE REVIEW
    // ==========================

    Optional<Review> findByUserIdAndMovieId(
            Long userId,
            Long movieId
    );

    // ==========================
    // USER REVIEW COUNT
    // ==========================

    long countByUserId(Long userId);

    @Query("""
        SELECT r.user.id, COUNT(r)
        FROM Review r
        GROUP BY r.user.id
    """)
    List<Object[]> getAllReviewCountsByUser();

    // ==========================
    // MOVIE AVERAGE RATING
    // ==========================

    @Query("""
        SELECT AVG(r.rating)
        FROM Review r
        WHERE r.movie.id = :movieId
    """)
    Double getAverageRating(
            @Param("movieId") Long movieId
    );

    // ==========================
    // ALL MOVIE AVERAGE RATINGS
    // ==========================

    @Query("""
        SELECT r.movie.id, AVG(r.rating)
        FROM Review r
        GROUP BY r.movie.id
    """)
    List<Object[]> getAllAverageRatings();

    // ==========================
    // ALL MOVIE REVIEW COUNTS
    // ==========================

    @Query("""
        SELECT r.movie.id, COUNT(r)
        FROM Review r
        GROUP BY r.movie.id
    """)
    List<Object[]> getAllReviewCounts();

    // ==========================
    // REVIEWS GROUPED BY RATING
    // ==========================

    @Query("""
        SELECT r.rating, COUNT(r)
        FROM Review r
        GROUP BY r.rating
        ORDER BY r.rating
    """)
    List<Object[]> getReviewCountByRating();
}