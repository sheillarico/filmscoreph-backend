package com.filmscoreph.filmscoreph_backend.controller;

import com.filmscoreph.filmscoreph_backend.model.*;
import com.filmscoreph.filmscoreph_backend.repository.WatchedMovieRepository;
import com.filmscoreph.filmscoreph_backend.service.MovieService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/watched")
public class WatchedMovieController {

    @Autowired
    private WatchedMovieRepository watchedMovieRepository;

    @Autowired
    private MovieService movieService;

    @GetMapping
    public List<Long> getWatchedMovieIds(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        return watchedMovieRepository.findByUserId(user.getId())
                .stream().map(w -> w.getMovie().getId()).collect(Collectors.toList());
    }

    @PostMapping("/{movieId}")
    public Map<String, Boolean> toggleWatched(@PathVariable Long movieId, Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        return watchedMovieRepository.findByUserIdAndMovieId(user.getId(), movieId)
                .map(w -> {
                    watchedMovieRepository.delete(w);
                    return Map.of("watched", false);
                })
                .orElseGet(() -> {
                    WatchedMovie w = new WatchedMovie();
                    w.setUser(user);
                    w.setMovie(movieService.getMovieById(movieId));
                    watchedMovieRepository.save(w);
                    return Map.of("watched", true);
                });
    }
}