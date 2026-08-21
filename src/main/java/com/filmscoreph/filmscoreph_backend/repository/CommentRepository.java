package com.filmscoreph.filmscoreph_backend.repository;

import com.filmscoreph.filmscoreph_backend.model.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByReviewId(Long reviewId);
}