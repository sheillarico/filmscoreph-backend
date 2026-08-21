package com.filmscoreph.filmscoreph_backend.repository;

import com.filmscoreph.filmscoreph_backend.model.WatchedMovie;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface WatchedMovieRepository extends JpaRepository<WatchedMovie, Long> {
    Optional<WatchedMovie> findByUserIdAndMovieId(Long userId, Long movieId);
    List<WatchedMovie> findByUserId(Long userId);
}