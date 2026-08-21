package com.filmscoreph.filmscoreph_backend.controller;

import com.filmscoreph.filmscoreph_backend.model.Movie;
import com.filmscoreph.filmscoreph_backend.model.Review;
import com.filmscoreph.filmscoreph_backend.model.User;
import com.filmscoreph.filmscoreph_backend.repository.ReviewRepository;
import com.filmscoreph.filmscoreph_backend.service.AuditLogService;
import com.filmscoreph.filmscoreph_backend.service.MovieService;
import com.filmscoreph.filmscoreph_backend.service.ReviewService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    @Autowired
    private MovieService movieService;

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private AuditLogService auditLogService;

    // =========================================================
    // PUBLIC / USER
    // =========================================================

    @GetMapping("/movie/{movieId}")
    public Page<Review> getReviewsForMovie(
            @PathVariable Long movieId,
            Pageable pageable
    ) {
        return reviewService.getReviewsForMovie(
                movieId,
                pageable
        );
    }

    @PostMapping
    public Review createReview(
            @RequestBody ReviewRequest request,
            Authentication authentication
    ) {

        User currentUser =
                (User) authentication.getPrincipal();

        Movie movie =
                movieService.getMovieById(
                        request.getMovieId()
                );

        Review review =
                new Review();

        review.setUser(currentUser);
        review.setMovie(movie);
        review.setRating(request.getRating());
        review.setReviewText(
                request.getReviewText()
        );
        review.setContainsSpoilers(
                request.getContainsSpoilers()
        );

        return reviewService.createReview(
                review
        );
    }

    @GetMapping("/movie/{movieId}/average")
    public Double getAverageRating(
            @PathVariable Long movieId
    ) {

        Double avg =
                reviewRepository.getAverageRating(
                        movieId
                );

        return avg != null
                ? avg
                : 0.0;
    }

    @GetMapping("/averages")
    public Map<Long, Double>
    getAllAverageRatings() {

        Map<Long, Double> result =
                new HashMap<>();

        for (
                Object[] row :
                reviewRepository
                        .getAllAverageRatings()
        ) {

            result.put(
                    (Long) row[0],
                    (Double) row[1]
            );
        }

        return result;
    }

    @GetMapping("/counts")
    public Map<Long, Long>
    getAllReviewCounts() {

        Map<Long, Long> result =
                new HashMap<>();

        for (
                Object[] row :
                reviewRepository
                        .getAllReviewCounts()
        ) {

            result.put(
                    (Long) row[0],
                    (Long) row[1]
            );
        }

        return result;
    }

    // =========================================================
    // ADMIN - VIEW ALL
    // =========================================================

    @GetMapping
    public Page<Review> getAllReviews(
            Pageable pageable
    ) {
        return reviewService.getAllReviews(
                pageable
        );
    }

    // =========================================================
    // ADMIN - DELETE
    // =========================================================

    @DeleteMapping("/{id}")
    public void deleteReview(
            @PathVariable Long id,
            Authentication authentication
    ) {

        User admin =
                (User) authentication.getPrincipal();

        Review review =
                reviewRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Review not found"
                                )
                        );

        Long reviewId =
                review.getId();

        String reviewerName =
                review.getUser() != null
                        ? review.getUser().getName()
                        : "Unknown user";

        String movieTitle =
                review.getMovie() != null
                        ? review.getMovie().getTitle()
                        : "Unknown movie";

        reviewService.deleteReview(id);

        auditLogService.record(
                admin,
                "DELETE_REVIEW",
                "REVIEW",
                reviewId,
                "Deleted review by \"" +
                        reviewerName +
                        "\" for movie \"" +
                        movieTitle +
                        "\"."
        );
    }

    // =========================================================
    // REQUEST DTO
    // =========================================================

    public static class ReviewRequest {

        private Long movieId;
        private Integer rating;
        private String reviewText;
        private Boolean containsSpoilers;

        public Long getMovieId() {
            return movieId;
        }

        public void setMovieId(
                Long movieId
        ) {
            this.movieId = movieId;
        }

        public Integer getRating() {
            return rating;
        }

        public void setRating(
                Integer rating
        ) {
            this.rating = rating;
        }

        public String getReviewText() {
            return reviewText;
        }

        public void setReviewText(
                String reviewText
        ) {
            this.reviewText =
                    reviewText;
        }

        public Boolean getContainsSpoilers() {
            return containsSpoilers;
        }

        public void setContainsSpoilers(
                Boolean containsSpoilers
        ) {
            this.containsSpoilers =
                    containsSpoilers;
        }
    }
}