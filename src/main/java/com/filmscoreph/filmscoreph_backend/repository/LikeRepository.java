package com.filmscoreph.filmscoreph_backend.repository;

import com.filmscoreph.filmscoreph_backend.model.Like;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface LikeRepository extends JpaRepository<Like, Long> {
    Optional<Like> findByUserIdAndReviewId(Long userId, Long reviewId);
    long countByReviewId(Long reviewId);
}