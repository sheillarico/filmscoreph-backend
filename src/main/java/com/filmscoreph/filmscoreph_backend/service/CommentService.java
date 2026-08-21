package com.filmscoreph.filmscoreph_backend.service;

import com.filmscoreph.filmscoreph_backend.model.Comment;
import com.filmscoreph.filmscoreph_backend.repository.CommentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CommentService {

    @Autowired
    private CommentRepository commentRepository;

    public List<Comment> getCommentsForReview(Long reviewId) {
        return commentRepository.findByReviewId(reviewId);
    }

    public Comment createComment(Comment comment) {
        return commentRepository.save(comment);
    }
}