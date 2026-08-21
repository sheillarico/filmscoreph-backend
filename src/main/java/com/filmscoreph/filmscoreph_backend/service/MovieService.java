package com.filmscoreph.filmscoreph_backend.service;

import com.filmscoreph.filmscoreph_backend.model.Movie;
import com.filmscoreph.filmscoreph_backend.repository.MovieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class MovieService {

    @Autowired
    private MovieRepository movieRepository;

    // =========================================================
    // GET ALL
    // =========================================================

    public Page<Movie> getAllMovies(
            Pageable pageable
    ) {
        return movieRepository.findAll(pageable);
    }

    // =========================================================
    // SEARCH
    // =========================================================

    public Page<Movie> searchByTitle(
            String title,
            Pageable pageable
    ) {
        return movieRepository.findByTitleContainingIgnoreCase(
                title,
                pageable
        );
    }

    // =========================================================
    // GET BY ID
    // =========================================================

    public Movie getMovieById(Long id) {
        return movieRepository
                .findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Movie not found"
                        )
                );
    }

    // =========================================================
    // CREATE
    // =========================================================

    public Movie createMovie(Movie movie) {

        if (movie.getViewCount() == null) {
            movie.setViewCount(0L);
        }

        if (movie.getCreatedAt() == null) {
            movie.setCreatedAt(
                    java.time.LocalDateTime.now()
            );
        }

        return movieRepository.save(movie);
    }

    // =========================================================
    // UPDATE
    // =========================================================

    public Movie updateMovie(
            Long id,
            Movie updatedMovie
    ) {

        Movie movie = getMovieById(id);

        movie.setTitle(
                updatedMovie.getTitle()
        );

        movie.setDescription(
                updatedMovie.getDescription()
        );

        movie.setReleaseYear(
                updatedMovie.getReleaseYear()
        );

        movie.setType(
                updatedMovie.getType()
        );

        movie.setPosterUrl(
                updatedMovie.getPosterUrl()
        );

        movie.setTrailerUrl(
                updatedMovie.getTrailerUrl()
        );

        movie.setWatchLink(
                updatedMovie.getWatchLink()
        );

        movie.setDirector(
                updatedMovie.getDirector()
        );

        movie.setDurationMinutes(
                updatedMovie.getDurationMinutes()
        );

        movie.setLanguage(
                updatedMovie.getLanguage()
        );

        movie.setGenres(
                updatedMovie.getGenres()
        );

        return movieRepository.save(movie);
    }

    // =========================================================
    // DELETE
    // =========================================================

    public void deleteMovie(Long id) {

        getMovieById(id);

        movieRepository.deleteById(id);
    }

    // =========================================================
    // NEW
    // =========================================================

    public Page<Movie> getNewMovies(
            Pageable pageable
    ) {
        return movieRepository.findAllByOrderByCreatedAtDesc(
                pageable
        );
    }

    // =========================================================
    // TOP RATED
    // =========================================================

    public Page<Movie> getTopRatedMovies(
            Pageable pageable
    ) {
        return movieRepository.findTopRatedMovies(
                pageable
        );
    }

    // =========================================================
    // BY GENRE
    // =========================================================

    public Page<Movie> getMoviesByGenre(
            Long genreId,
            Pageable pageable
    ) {
        return movieRepository.findByGenreId(
                genreId,
                pageable
        );
    }

    // =========================================================
    // BY LANGUAGE
    // =========================================================

    public Page<Movie> getMoviesByLanguage(
            String language,
            Pageable pageable
    ) {
        return movieRepository.findByLanguageIgnoreCase(
                language,
                pageable
        );
    }

    // =========================================================
    // BY TYPE
    // =========================================================

    public Page<Movie> getMoviesByType(
            Movie.Type type,
            Pageable pageable
    ) {
        return movieRepository.findByType(
                type,
                pageable
        );
    }

    // =========================================================
    // POPULAR
    // =========================================================

    public Page<Movie> getPopularMovies(
            Pageable pageable
    ) {
        return movieRepository.findAllByOrderByViewCountDesc(
                pageable
        );
    }

    // =========================================================
    // VIEWS
    // =========================================================

    public void incrementViewCount(Long id) {

        Movie movie = getMovieById(id);

        Long current =
                movie.getViewCount() != null
                        ? movie.getViewCount()
                        : 0L;

        movie.setViewCount(
                current + 1
        );

        movieRepository.save(movie);
    }
}