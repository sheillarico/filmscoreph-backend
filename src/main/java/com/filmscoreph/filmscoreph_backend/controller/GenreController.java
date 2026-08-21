package com.filmscoreph.filmscoreph_backend.controller;

import com.filmscoreph.filmscoreph_backend.model.Genre;
import com.filmscoreph.filmscoreph_backend.repository.GenreRepository;
import com.filmscoreph.filmscoreph_backend.service.AuditLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/genres")
public class GenreController {

    @Autowired
    private GenreRepository genreRepository;

    @Autowired
    private AuditLogService auditLogService;

    // =========================================================
    // PUBLIC: GET ALL
    // =========================================================

    @GetMapping
    public List<Genre> getAllGenres() {
        return genreRepository.findAll();
    }

    // =========================================================
    // ADMIN: CREATE
    // =========================================================

    @PostMapping
    public Genre createGenre(
            @RequestBody Genre genre
    ) {

        Genre savedGenre =
                genreRepository.save(genre);

        auditLogService.log(
                "CREATE_GENRE",
                "GENRE",
                savedGenre.getId(),
                "Created genre \"" +
                        savedGenre.getName() +
                        "\"."
        );

        return savedGenre;
    }

    // =========================================================
    // ADMIN: UPDATE
    // =========================================================

    @PutMapping("/{id}")
    public Genre updateGenre(
            @PathVariable Long id,
            @RequestBody Genre updatedGenre
    ) {

        Genre genre =
                genreRepository
                        .findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Genre not found"
                                )
                        );

        String oldName = genre.getName();
        String newName = updatedGenre.getName();

        genre.setName(newName);

        Genre savedGenre =
                genreRepository.save(genre);

        String description;

        if (
                oldName == null
                        ? newName != null
                        : !oldName.equals(newName)
        ) {

            description =
                    "Updated genre \"" +
                            oldName +
                            "\" to \"" +
                            newName +
                            "\".";

        } else {

            description =
                    "Updated genre \"" +
                            oldName +
                            "\".";
        }

        auditLogService.log(
                "UPDATE_GENRE",
                "GENRE",
                savedGenre.getId(),
                description
        );

        return savedGenre;
    }

    // =========================================================
    // ADMIN: DELETE
    // =========================================================

    @DeleteMapping("/{id}")
    public void deleteGenre(
            @PathVariable Long id
    ) {

        Genre genre =
                genreRepository
                        .findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Genre not found"
                                )
                        );

        String genreName =
                genre.getName();

        genreRepository.deleteById(id);

        auditLogService.log(
                "DELETE_GENRE",
                "GENRE",
                id,
                "Deleted genre \"" +
                        genreName +
                        "\"."
        );
    }
}