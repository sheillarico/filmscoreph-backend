package com.filmscoreph.filmscoreph_backend.service;

import com.filmscoreph.filmscoreph_backend.model.Review;
import com.filmscoreph.filmscoreph_backend.repository.ReviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;

    // Public: reviews for a specific movie
    public Page<Review> getReviewsForMovie(
            Long movieId,
            Pageable pageable
    ) {
        return reviewRepository.findByMovieId(movieId, pageable);
    }

    // Users: create review
    public Review createReview(Review review) {
        reviewRepository.findByUserIdAndMovieId(
                review.getUser().getId(),
                review.getMovie().getId()
        ).ifPresent(r -> {
            throw new RuntimeException(
                    "You already reviewed this movie"
            );
        });

        return reviewRepository.save(review);
    }

    // Admin: get all reviews
    public Page<Review> getAllReviews(Pageable pageable) {
        return reviewRepository.findAll(pageable);
    }

    // Admin: delete review
    public void deleteReview(Long id) {
        if (!reviewRepository.existsById(id)) {
            throw new RuntimeException("Review not found");
        }

        reviewRepository.deleteById(id);
    }
}