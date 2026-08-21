-- =========================================================
-- FilmScore PH Database Schema
-- =========================================================
-- Database: filmscoreph
-- Engine: MariaDB / MySQL
-- =========================================================

CREATE DATABASE IF NOT EXISTS filmscoreph
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_general_ci;

USE filmscoreph;

SET FOREIGN_KEY_CHECKS = 0;

-- =========================================================
-- DROP EXISTING TABLES
-- =========================================================

DROP TABLE IF EXISTS watched_movies;
DROP TABLE IF EXISTS movie_genres;
DROP TABLE IF EXISTS likes;
DROP TABLE IF EXISTS comments;
DROP TABLE IF EXISTS problem_reports;
DROP TABLE IF EXISTS reviews;
DROP TABLE IF EXISTS audit_logs;
DROP TABLE IF EXISTS movies;
DROP TABLE IF EXISTS genres;
DROP TABLE IF EXISTS users;

SET FOREIGN_KEY_CHECKS = 1;

-- =========================================================
-- USERS
-- =========================================================

CREATE TABLE users (
                       id BIGINT NOT NULL AUTO_INCREMENT,
                       avatar_url VARCHAR(255) DEFAULT NULL,
                       created_at DATETIME(6) NOT NULL,
                       email VARCHAR(255) NOT NULL,
                       name VARCHAR(255) NOT NULL,
                       provider VARCHAR(255) NOT NULL,
                       provider_id VARCHAR(255) NOT NULL,
                       role ENUM('ADMIN', 'USER') NOT NULL,
                       theme_preference VARCHAR(255) DEFAULT NULL,
                       blocked BIT(1) NOT NULL,
                       last_login_at DATETIME(6) DEFAULT NULL,

                       PRIMARY KEY (id),
                       UNIQUE KEY UK_users_email (email)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_general_ci;

-- =========================================================
-- GENRES
-- =========================================================

CREATE TABLE genres (
                        id BIGINT NOT NULL AUTO_INCREMENT,
                        name VARCHAR(255) NOT NULL,

                        PRIMARY KEY (id),
                        UNIQUE KEY UK_genres_name (name)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_general_ci;

-- =========================================================
-- MOVIES
-- =========================================================

CREATE TABLE movies (
                        id BIGINT NOT NULL AUTO_INCREMENT,
                        created_at DATETIME(6) NOT NULL,
                        description TEXT DEFAULT NULL,
                        director VARCHAR(255) DEFAULT NULL,
                        duration_minutes INT DEFAULT NULL,
                        language VARCHAR(255) DEFAULT NULL,
                        poster_url VARCHAR(255) DEFAULT NULL,
                        release_year INT DEFAULT NULL,
                        title VARCHAR(255) NOT NULL,
                        type ENUM('DOCUMENTARY', 'MOVIE', 'SERIES') NOT NULL,
                        trailer_url VARCHAR(255) DEFAULT NULL,
                        watch_link VARCHAR(255) DEFAULT NULL,
                        view_count BIGINT DEFAULT NULL,

                        PRIMARY KEY (id)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_general_ci;

-- =========================================================
-- REVIEWS
-- =========================================================

CREATE TABLE reviews (
                         id BIGINT NOT NULL AUTO_INCREMENT,
                         contains_spoilers BIT(1) DEFAULT NULL,
                         created_at DATETIME(6) NOT NULL,
                         rating INT NOT NULL,
                         review_text TEXT DEFAULT NULL,
                         movie_id BIGINT NOT NULL,
                         user_id BIGINT NOT NULL,

                         PRIMARY KEY (id),

                         UNIQUE KEY UK_reviews_user_movie (
                             user_id,
                             movie_id
                             ),

                         KEY IDX_reviews_movie (
        movie_id
    ),

                         CONSTRAINT FK_reviews_movie
                             FOREIGN KEY (movie_id)
                                 REFERENCES movies (id),

                         CONSTRAINT FK_reviews_user
                             FOREIGN KEY (user_id)
                                 REFERENCES users (id)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_general_ci;

-- =========================================================
-- COMMENTS
-- =========================================================

CREATE TABLE comments (
                          id BIGINT NOT NULL AUTO_INCREMENT,
                          comment_text TEXT NOT NULL,
                          created_at DATETIME(6) NOT NULL,
                          review_id BIGINT NOT NULL,
                          user_id BIGINT NOT NULL,

                          PRIMARY KEY (id),

                          KEY IDX_comments_review (
        review_id
    ),

                          KEY IDX_comments_user (
        user_id
    ),

                          CONSTRAINT FK_comments_review
                              FOREIGN KEY (review_id)
                                  REFERENCES reviews (id),

                          CONSTRAINT FK_comments_user
                              FOREIGN KEY (user_id)
                                  REFERENCES users (id)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_general_ci;

-- =========================================================
-- LIKES
-- =========================================================

CREATE TABLE likes (
                       id BIGINT NOT NULL AUTO_INCREMENT,
                       created_at DATETIME(6) NOT NULL,
                       review_id BIGINT NOT NULL,
                       user_id BIGINT NOT NULL,

                       PRIMARY KEY (id),

                       UNIQUE KEY UK_likes_user_review (
                           user_id,
                           review_id
                           ),

                       KEY IDX_likes_review (
        review_id
    ),

                       CONSTRAINT FK_likes_review
                           FOREIGN KEY (review_id)
                               REFERENCES reviews (id),

                       CONSTRAINT FK_likes_user
                           FOREIGN KEY (user_id)
                               REFERENCES users (id)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_general_ci;

-- =========================================================
-- MOVIE GENRES
-- =========================================================

CREATE TABLE movie_genres (
                              movie_id BIGINT NOT NULL,
                              genre_id BIGINT NOT NULL,

                              PRIMARY KEY (
                                           movie_id,
                                           genre_id
                                  ),

                              KEY IDX_movie_genres_genre (
        genre_id
    ),

                              CONSTRAINT FK_movie_genres_movie
                                  FOREIGN KEY (movie_id)
                                      REFERENCES movies (id),

                              CONSTRAINT FK_movie_genres_genre
                                  FOREIGN KEY (genre_id)
                                      REFERENCES genres (id)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_general_ci;

-- =========================================================
-- WATCHED MOVIES
-- =========================================================

CREATE TABLE watched_movies (
                                id BIGINT NOT NULL AUTO_INCREMENT,
                                created_at DATETIME(6) NOT NULL,
                                movie_id BIGINT NOT NULL,
                                user_id BIGINT NOT NULL,

                                PRIMARY KEY (id),

                                UNIQUE KEY UK_watched_movies_user_movie (
                                    user_id,
                                    movie_id
                                    ),

                                KEY IDX_watched_movies_movie (
        movie_id
    ),

                                CONSTRAINT FK_watched_movies_movie
                                    FOREIGN KEY (movie_id)
                                        REFERENCES movies (id),

                                CONSTRAINT FK_watched_movies_user
                                    FOREIGN KEY (user_id)
                                        REFERENCES users (id)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_general_ci;

-- =========================================================
-- PROBLEM REPORTS
-- =========================================================

CREATE TABLE problem_reports (
                                 id BIGINT NOT NULL AUTO_INCREMENT,
                                 created_at DATETIME(6) NOT NULL,
                                 message TEXT NOT NULL,
                                 status ENUM('OPEN', 'RESOLVED') NOT NULL,
                                 user_id BIGINT NOT NULL,

                                 PRIMARY KEY (id),

                                 KEY IDX_problem_reports_user (
        user_id
    ),

                                 CONSTRAINT FK_problem_reports_user
                                     FOREIGN KEY (user_id)
                                         REFERENCES users (id)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_general_ci;

-- =========================================================
-- AUDIT LOGS
-- =========================================================

CREATE TABLE audit_logs (
                            id BIGINT NOT NULL AUTO_INCREMENT,
                            action VARCHAR(255) NOT NULL,
                            created_at DATETIME(6) NOT NULL,
                            description TEXT DEFAULT NULL,
                            target_id BIGINT DEFAULT NULL,
                            target_type VARCHAR(255) NOT NULL,
                            admin_id BIGINT DEFAULT NULL,

                            PRIMARY KEY (id),

                            KEY IDX_audit_logs_admin (
        admin_id
    ),

                            CONSTRAINT FK_audit_logs_admin
                                FOREIGN KEY (admin_id)
                                    REFERENCES users (id)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_general_ci;