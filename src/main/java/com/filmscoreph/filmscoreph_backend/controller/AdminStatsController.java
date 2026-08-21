package com.filmscoreph.filmscoreph_backend.controller;

import com.filmscoreph.filmscoreph_backend.model.Movie;
import com.filmscoreph.filmscoreph_backend.model.ProblemReport;
import com.filmscoreph.filmscoreph_backend.repository.MovieRepository;
import com.filmscoreph.filmscoreph_backend.repository.ProblemReportRepository;
import com.filmscoreph.filmscoreph_backend.repository.ReviewRepository;
import com.filmscoreph.filmscoreph_backend.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/stats")
public class AdminStatsController {

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private ProblemReportRepository reportRepository;

    @GetMapping
    public Map<String, Object> getStats() {

        Map<String, Object> stats = new HashMap<>();

        // ==========================================
        // BASIC STATISTICS
        // ==========================================

        stats.put("totalMovies", movieRepository.count());
        stats.put("totalUsers", userRepository.count());
        stats.put("totalReviews", reviewRepository.count());

        long openReports =
                reportRepository.countByStatus(ProblemReport.Status.OPEN);

        long resolvedReports =
                reportRepository.countByStatus(ProblemReport.Status.RESOLVED);

        stats.put("openReports", openReports);
        stats.put("resolvedReports", resolvedReports);

        Long totalViews = movieRepository.getTotalViewCount();

        stats.put(
                "totalViews",
                totalViews != null ? totalViews : 0
        );

        Double avgRating = movieRepository.getOverallAverageRating();

        stats.put(
                "averageRating",
                avgRating != null ? avgRating : 0.0
        );


        // ==========================================
        // MOST POPULAR MOVIE
        // ==========================================

        List<Movie> mostPopular =
                movieRepository
                        .findAllByOrderByViewCountDesc(
                                PageRequest.of(0, 1)
                        )
                        .getContent();

        stats.put(
                "mostPopularMovie",
                mostPopular.isEmpty()
                        ? null
                        : mostPopular.get(0)
        );


        // ==========================================
        // HIGHEST RATED MOVIE
        // ==========================================

        List<Movie> topRated =
                movieRepository
                        .findTopRatedMovies(
                                PageRequest.of(0, 1)
                        )
                        .getContent();

        stats.put(
                "highestRatedMovie",
                topRated.isEmpty()
                        ? null
                        : topRated.get(0)
        );


        // ==========================================
        // REVIEWS BY RATING
        // ==========================================

        List<Map<String, Object>> reviewsByRating =
                new ArrayList<>();

        List<Object[]> ratingResults =
                reviewRepository.getReviewCountByRating();

        // Always return ratings 1-5, even if
        // a particular rating has zero reviews.
        for (int rating = 1; rating <= 5; rating++) {

            long count = 0;

            for (Object[] row : ratingResults) {

                Integer databaseRating =
                        ((Number) row[0]).intValue();

                if (databaseRating == rating) {
                    count = ((Number) row[1]).longValue();
                    break;
                }
            }

            Map<String, Object> item =
                    new HashMap<>();

            item.put("rating", rating);
            item.put("count", count);

            reviewsByRating.add(item);
        }

        stats.put(
                "reviewsByRating",
                reviewsByRating
        );


        // ==========================================
        // TOP MOVIES BY VIEWS
        // ==========================================

        List<Movie> topMovies =
                movieRepository
                        .findAllByOrderByViewCountDesc(
                                PageRequest.of(0, 5)
                        )
                        .getContent();

        List<Map<String, Object>> topMoviesByViews =
                new ArrayList<>();

        for (Movie movie : topMovies) {

            Map<String, Object> item =
                    new HashMap<>();

            item.put("id", movie.getId());
            item.put("title", movie.getTitle());
            item.put(
                    "viewCount",
                    movie.getViewCount() != null
                            ? movie.getViewCount()
                            : 0
            );
            item.put("posterUrl", movie.getPosterUrl());

            topMoviesByViews.add(item);
        }

        stats.put(
                "topMoviesByViews",
                topMoviesByViews
        );


        // ==========================================
        // PROBLEM REPORT SUMMARY
        // ==========================================

        Map<String, Object> reportSummary =
                new HashMap<>();

        reportSummary.put("open", openReports);
        reportSummary.put("resolved", resolvedReports);
        reportSummary.put(
                "total",
                openReports + resolvedReports
        );

        stats.put(
                "reportSummary",
                reportSummary
        );


        // ==========================================
        // PAGE VIEWS OVER TIME
        // ==========================================

        // Historical page-view tracking has not
        // been implemented yet.
        stats.put(
                "viewsOverTime",
                new ArrayList<>()
        );


        // ==========================================
        // RECENT ADMIN ACTIVITY
        // ==========================================

        stats.put(
                "recentActivity",
                new ArrayList<>()
        );


        return stats;
    }
}