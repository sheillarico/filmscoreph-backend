package com.filmscoreph.filmscoreph_backend.controller;

import com.filmscoreph.filmscoreph_backend.model.Genre;
import com.filmscoreph.filmscoreph_backend.model.Movie;
import com.filmscoreph.filmscoreph_backend.service.AuditLogService;
import com.filmscoreph.filmscoreph_backend.service.MovieService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/movies")
public class MovieController {

    @Autowired
    private MovieService movieService;

    @Autowired
    private AuditLogService auditLogService;

    // =========================================================
    // PUBLIC
    // =========================================================

    @GetMapping
    public Page<Movie> getAllMovies(
            Pageable pageable
    ) {
        return movieService.getAllMovies(pageable);
    }

    @GetMapping("/search")
    public Page<Movie> searchMovies(
            @RequestParam String title,
            Pageable pageable
    ) {
        return movieService.searchByTitle(
                title,
                pageable
        );
    }

    @GetMapping("/{id}")
    public Movie getMovie(
            @PathVariable Long id
    ) {
        return movieService.getMovieById(id);
    }

    @GetMapping("/new")
    public Page<Movie> getNewMovies(
            Pageable pageable
    ) {
        return movieService.getNewMovies(pageable);
    }

    @GetMapping("/top-rated")
    public Page<Movie> getTopRatedMovies(
            Pageable pageable
    ) {
        return movieService.getTopRatedMovies(pageable);
    }

    @GetMapping("/genre/{genreId}")
    public Page<Movie> getMoviesByGenre(
            @PathVariable Long genreId,
            Pageable pageable
    ) {
        return movieService.getMoviesByGenre(
                genreId,
                pageable
        );
    }

    @GetMapping("/language/{language}")
    public Page<Movie> getMoviesByLanguage(
            @PathVariable String language,
            Pageable pageable
    ) {
        return movieService.getMoviesByLanguage(
                language,
                pageable
        );
    }

    @GetMapping("/type/{type}")
    public Page<Movie> getMoviesByType(
            @PathVariable Movie.Type type,
            Pageable pageable
    ) {
        return movieService.getMoviesByType(
                type,
                pageable
        );
    }

    @GetMapping("/popular")
    public Page<Movie> getPopularMovies(
            Pageable pageable
    ) {
        return movieService.getPopularMovies(pageable);
    }

    @PostMapping("/{id}/view")
    public void incrementView(
            @PathVariable Long id
    ) {
        movieService.incrementViewCount(id);
    }

    // =========================================================
    // ADMIN - CREATE
    // =========================================================

    @PostMapping
    public Movie createMovie(
            @RequestBody Movie movie
    ) {

        Movie savedMovie =
                movieService.createMovie(movie);

        auditLogService.log(
                "CREATE_MOVIE",
                "MOVIE",
                savedMovie.getId(),
                "Created movie \"" +
                        savedMovie.getTitle() +
                        "\"."
        );

        return savedMovie;
    }

    // =========================================================
    // ADMIN - UPDATE
    // =========================================================

    @PutMapping("/{id}")
    public Movie updateMovie(
            @PathVariable Long id,
            @RequestBody Movie updatedMovie
    ) {

        // -----------------------------------------------------
        // GET ORIGINAL MOVIE
        // -----------------------------------------------------

        Movie existingMovie =
                movieService.getMovieById(id);

        String oldTitle =
                existingMovie.getTitle();

        List<String> changes =
                new ArrayList<>();

        // =====================================================
        // TITLE
        // =====================================================

        if (!Objects.equals(
                existingMovie.getTitle(),
                updatedMovie.getTitle()
        )) {

            changes.add(
                    "Updated movie \"" +
                            oldTitle +
                            "\" title to \"" +
                            safeValue(
                                    updatedMovie.getTitle()
                            ) +
                            "\"."
            );
        }

        // =====================================================
        // DESCRIPTION
        // =====================================================

        if (!Objects.equals(
                existingMovie.getDescription(),
                updatedMovie.getDescription()
        )) {

            changes.add(
                    "Updated movie \"" +
                            oldTitle +
                            "\" description to \"" +
                            safeValue(
                                    updatedMovie.getDescription()
                            ) +
                            "\"."
            );
        }

        // =====================================================
        // RELEASE YEAR
        // =====================================================

        if (!Objects.equals(
                existingMovie.getReleaseYear(),
                updatedMovie.getReleaseYear()
        )) {

            changes.add(
                    "Updated movie \"" +
                            oldTitle +
                            "\" release year to \"" +
                            safeValue(
                                    updatedMovie.getReleaseYear()
                            ) +
                            "\"."
            );
        }

        // =====================================================
        // TYPE
        // =====================================================

        if (!Objects.equals(
                existingMovie.getType(),
                updatedMovie.getType()
        )) {

            changes.add(
                    "Updated movie \"" +
                            oldTitle +
                            "\" type to \"" +
                            safeValue(
                                    updatedMovie.getType()
                            ) +
                            "\"."
            );
        }

        // =====================================================
        // POSTER
        // =====================================================

        if (!Objects.equals(
                existingMovie.getPosterUrl(),
                updatedMovie.getPosterUrl()
        )) {

            changes.add(
                    "Updated movie \"" +
                            oldTitle +
                            "\" poster to \"" +
                            safeValue(
                                    updatedMovie.getPosterUrl()
                            ) +
                            "\"."
            );
        }

        // =====================================================
        // TRAILER
        // =====================================================

        if (!Objects.equals(
                existingMovie.getTrailerUrl(),
                updatedMovie.getTrailerUrl()
        )) {

            changes.add(
                    "Updated movie \"" +
                            oldTitle +
                            "\" trailer to \"" +
                            safeValue(
                                    updatedMovie.getTrailerUrl()
                            ) +
                            "\"."
            );
        }

        // =====================================================
        // WATCH LINK
        // =====================================================

        if (!Objects.equals(
                existingMovie.getWatchLink(),
                updatedMovie.getWatchLink()
        )) {

            changes.add(
                    "Updated movie \"" +
                            oldTitle +
                            "\" watch link to \"" +
                            safeValue(
                                    updatedMovie.getWatchLink()
                            ) +
                            "\"."
            );
        }

        // =====================================================
        // DIRECTOR
        // =====================================================

        if (!Objects.equals(
                existingMovie.getDirector(),
                updatedMovie.getDirector()
        )) {

            changes.add(
                    "Updated movie \"" +
                            oldTitle +
                            "\" director to \"" +
                            safeValue(
                                    updatedMovie.getDirector()
                            ) +
                            "\"."
            );
        }

        // =====================================================
        // DURATION
        // =====================================================

        if (!Objects.equals(
                existingMovie.getDurationMinutes(),
                updatedMovie.getDurationMinutes()
        )) {

            changes.add(
                    "Updated movie \"" +
                            oldTitle +
                            "\" duration to \"" +
                            formatDuration(
                                    updatedMovie.getDurationMinutes()
                            ) +
                            "\"."
            );
        }

        // =====================================================
        // LANGUAGE
        // =====================================================

        if (!Objects.equals(
                existingMovie.getLanguage(),
                updatedMovie.getLanguage()
        )) {

            changes.add(
                    "Updated movie \"" +
                            oldTitle +
                            "\" language to \"" +
                            safeValue(
                                    updatedMovie.getLanguage()
                            ) +
                            "\"."
            );
        }

        // =====================================================
        // GENRES
        // =====================================================

        List<String> oldGenres =
                getGenreNames(
                        existingMovie.getGenres()
                );

        List<String> newGenres =
                getGenreNames(
                        updatedMovie.getGenres()
                );

        if (!oldGenres.equals(newGenres)) {

            String oldGenreText =
                    oldGenres.isEmpty()
                            ? "none"
                            : String.join(
                            ", ",
                            oldGenres
                    );

            String newGenreText =
                    newGenres.isEmpty()
                            ? "none"
                            : String.join(
                            ", ",
                            newGenres
                    );

            changes.add(
                    "Updated movie \"" +
                            oldTitle +
                            "\" genre \"" +
                            oldGenreText +
                            "\" to \"" +
                            newGenreText +
                            "\"."
            );
        }

        // =====================================================
        // UPDATE MOVIE IN DATABASE
        // =====================================================

        Movie savedMovie =
                movieService.updateMovie(
                        id,
                        updatedMovie
                );

        // =====================================================
        // AUDIT DESCRIPTION
        // =====================================================

        String description;

        if (changes.isEmpty()) {

            description =
                    "Updated movie \"" +
                            oldTitle +
                            "\".";

        } else {

            description =
                    String.join(
                            " ",
                            changes
                    );
        }

        // =====================================================
        // SAVE AUDIT LOG
        // =====================================================

        auditLogService.log(
                "UPDATE_MOVIE",
                "MOVIE",
                savedMovie.getId(),
                description
        );

        return savedMovie;
    }

    // =========================================================
    // ADMIN - DELETE
    // =========================================================

    @DeleteMapping("/{id}")
    public void deleteMovie(
            @PathVariable Long id
    ) {

        Movie movie =
                movieService.getMovieById(id);

        String deletedTitle =
                movie.getTitle();

        Long deletedId =
                movie.getId();

        movieService.deleteMovie(id);

        auditLogService.log(
                "DELETE_MOVIE",
                "MOVIE",
                deletedId,
                "Deleted movie \"" +
                        deletedTitle +
                        "\"."
        );
    }

    // =========================================================
    // HELPERS
    // =========================================================

    private String safeValue(
            Object value
    ) {

        if (value == null) {
            return "";
        }

        String text =
                String.valueOf(value).trim();

        return text.isEmpty()
                ? ""
                : text;
    }

    // =========================================================
    // DURATION
    // =========================================================

    private String formatDuration(
            Integer duration
    ) {

        if (duration == null) {
            return "";
        }

        return duration + " minutes";
    }

    // =========================================================
    // GENRE NAMES
    // =========================================================

    private List<String> getGenreNames(
            Set<Genre> genres
    ) {

        if (
                genres == null ||
                        genres.isEmpty()
        ) {
            return Collections.emptyList();
        }

        return genres.stream()
                .filter(Objects::nonNull)
                .map(Genre::getName)
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(name -> !name.isEmpty())
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .collect(Collectors.toList());
    }
}