package com.filmscoreph.filmscoreph_backend.repository;

import com.filmscoreph.filmscoreph_backend.model.Genre;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface GenreRepository extends JpaRepository<Genre, Long> {
    Optional<Genre> findByName(String name);
}