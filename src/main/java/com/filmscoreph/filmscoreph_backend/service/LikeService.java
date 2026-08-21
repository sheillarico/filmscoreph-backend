package com.filmscoreph.filmscoreph_backend.service;

import com.filmscoreph.filmscoreph_backend.model.Like;
import com.filmscoreph.filmscoreph_backend.repository.LikeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class LikeService {

    @Autowired
    private LikeRepository likeRepository;

    public boolean toggleLike(Long userId, Long reviewId) {
        return likeRepository.findByUserIdAndReviewId(userId, reviewId)
                .map(like -> {
                    likeRepository.delete(like); // unlike
                    return false;
                })
                .orElseGet(() -> {
                    Like like = new Like();
                    like.getUser().setId(userId);
                    like.getReview().setId(reviewId);
                    likeRepository.save(like);
                    return true; // liked
                });
    }

    public long getLikeCount(Long reviewId) {
        return likeRepository.countByReviewId(reviewId);
    }
}