-- =========================================================
-- FilmScore PH Seed Data
-- =========================================================
-- Safe demo data for local development.
-- No real user accounts or credentials are included.
-- =========================================================

USE filmscoreph;

SET FOREIGN_KEY_CHECKS = 0;

-- =========================================================
-- CLEAR EXISTING DATA
-- =========================================================

DELETE FROM watched_movies;
DELETE FROM movie_genres;
DELETE FROM likes;
DELETE FROM comments;
DELETE FROM problem_reports;
DELETE FROM reviews;
DELETE FROM audit_logs;
DELETE FROM movies;
DELETE FROM genres;
DELETE FROM users;

SET FOREIGN_KEY_CHECKS = 1;

-- =========================================================
-- USERS
-- =========================================================

INSERT INTO users (
    id,
    avatar_url,
    created_at,
    email,
    name,
    provider,
    provider_id,
    role,
    theme_preference,
    blocked,
    last_login_at
) VALUES
      (
          1,
          NULL,
          '2026-08-01 10:00:00.000000',
          'admin@example.com',
          'Demo Admin',
          'GOOGLE',
          'demo-admin-provider-id',
          'ADMIN',
          'dark',
          b'0',
          NULL
      ),
      (
          2,
          NULL,
          '2026-08-01 10:05:00.000000',
          'user@example.com',
          'Demo User',
          'GOOGLE',
          'demo-user-provider-id',
          'USER',
          'dark',
          b'0',
          NULL
      );

-- =========================================================
-- GENRES
-- =========================================================

INSERT INTO genres (
    id,
    name
) VALUES
      (1, 'Drama'),
      (2, 'Action'),
      (3, 'Comedy'),
      (4, 'Horror'),
      (5, 'Romance'),
      (8, 'Crime'),
      (9, 'Family'),
      (10, 'Fantasy'),
      (11, 'History'),
      (12, 'Mystery'),
      (13, 'Science Fiction'),
      (14, 'Thriller'),
      (15, 'War');

-- =========================================================
-- MOVIES
-- =========================================================

INSERT INTO movies (
    id,
    created_at,
    description,
    director,
    duration_minutes,
    language,
    poster_url,
    release_year,
    title,
    type,
    trailer_url,
    watch_link,
    view_count
) VALUES
      (
          1,
          '2026-08-01 12:00:00.000000',
          'A historical drama about General Antonio Luna and his fight for Philippine independence.',
          'Jerrold Tarog',
          118,
          'Tagalog',
          'https://example.com/posters/heneral-luna.jpg',
          2015,
          'Heneral Luna',
          'MOVIE',
          'https://www.youtube.com/watch?v=WIc1VuKhjAI',
          NULL,
          10
      ),
      (
          2,
          '2026-08-01 12:00:00.000000',
          'A touching family drama about kindness, compassion, and selflessness.',
          'Maryo J. de los Reyes',
          122,
          'Tagalog',
          'https://example.com/posters/magnifico.jpg',
          2003,
          'Magnifico',
          'MOVIE',
          'https://www.youtube.com/watch?v=7f5ZLT1c9K8',
          NULL,
          8
      ),
      (
          3,
          '2026-08-01 12:00:00.000000',
          'A young woman claims to have witnessed a miraculous apparition in a drought-stricken village.',
          'Ishmael Bernal',
          124,
          'Tagalog',
          'https://example.com/posters/himala.jpg',
          1982,
          'Himala',
          'MOVIE',
          'https://www.youtube.com/watch?v=5UjKtENR5xU',
          NULL,
          7
      ),
      (
          4,
          '2026-08-01 12:00:00.000000',
          'An elite anti-drug squad becomes trapped during a dangerous operation.',
          'Erik Matti',
          128,
          'Tagalog',
          'https://example.com/posters/buybust.jpg',
          2018,
          'BuyBust',
          'MOVIE',
          'https://www.youtube.com/watch?v=MKemy6nL5Eo',
          NULL,
          12
      ),
      (
          5,
          '2026-08-01 12:00:00.000000',
          'A tense crime thriller involving corruption, contract killers, and an investigation into mysterious murders.',
          'Erik Matti',
          119,
          'Tagalog',
          'https://example.com/posters/on-the-job.jpg',
          2013,
          'On the Job',
          'MOVIE',
          'https://www.youtube.com/watch?v=e03-vp0Rf6w',
          NULL,
          6
      ),
      (
          6,
          '2026-08-01 12:00:00.000000',
          'A former assassin is forced to confront her violent past when old enemies return.',
          'Pedring Lopez',
          90,
          'Tagalog',
          'https://example.com/posters/maria.jpg',
          2019,
          'Maria',
          'MOVIE',
          'https://www.youtube.com/watch?v=tYMVYCf3dy4',
          NULL,
          4
      ),
      (
          7,
          '2026-08-01 12:00:00.000000',
          'Four sisters reunite after their younger brother makes a life-changing announcement.',
          'Cathy Garcia-Sampana',
          125,
          'Tagalog',
          'https://example.com/posters/four-sisters.jpg',
          2013,
          'Four Sisters and a Wedding',
          'MOVIE',
          'https://www.youtube.com/watch?v=frKM41BlZY8',
          NULL,
          15
      ),
      (
          8,
          '2026-08-01 12:00:00.000000',
          'A supernatural horror story involving a mysterious antique mirror.',
          'Chito S. Roño',
          108,
          'Tagalog',
          'https://example.com/posters/feng-shui.jpg',
          2004,
          'Feng Shui',
          'MOVIE',
          'https://www.youtube.com/watch?v=2EPeUWrZnAQ',
          NULL,
          5
      );

-- =========================================================
-- MOVIE GENRES
-- =========================================================

INSERT INTO movie_genres (
    movie_id,
    genre_id
) VALUES
      (1, 1),
      (1, 11),
      (1, 15),

      (2, 1),
      (2, 9),

      (3, 1),
      (3, 12),

      (4, 2),
      (4, 8),
      (4, 14),

      (5, 1),
      (5, 2),
      (5, 8),
      (5, 14),

      (6, 1),
      (6, 2),
      (6, 8),

      (7, 1),
      (7, 3),
      (7, 9),

      (8, 4),
      (8, 12),
      (8, 14);

-- =========================================================
-- REVIEWS
-- =========================================================

INSERT INTO reviews (
    id,
    contains_spoilers,
    created_at,
    rating,
    review_text,
    movie_id,
    user_id
) VALUES
      (
          1,
          b'0',
          '2026-08-02 14:00:00.000000',
          5,
          'Excellent Filipino film with a powerful story.',
          1,
          2
      ),
      (
          2,
          b'0',
          '2026-08-03 15:30:00.000000',
          4,
          'Very touching and memorable.',
          2,
          2
      ),
      (
          3,
          b'0',
          '2026-08-04 18:00:00.000000',
          5,
          'A classic Filipino movie.',
          3,
          2
      );

-- =========================================================
-- COMMENTS
-- =========================================================

INSERT INTO comments (
    id,
    comment_text,
    created_at,
    review_id,
    user_id
) VALUES
    (
        1,
        'I agree. This is one of my favorites.',
        '2026-08-05 10:00:00.000000',
        1,
        1
    );

-- =========================================================
-- LIKES
-- =========================================================

INSERT INTO likes (
    id,
    created_at,
    review_id,
    user_id
) VALUES
      (
          1,
          '2026-08-05 10:30:00.000000',
          1,
          1
      ),
      (
          2,
          '2026-08-05 11:00:00.000000',
          2,
          1
      );

-- =========================================================
-- WATCHED MOVIES
-- =========================================================

INSERT INTO watched_movies (
    id,
    created_at,
    movie_id,
    user_id
) VALUES
      (
          1,
          '2026-08-05 12:00:00.000000',
          1,
          2
      ),
      (
          2,
          '2026-08-05 13:00:00.000000',
          2,
          2
      );

-- =========================================================
-- PROBLEM REPORTS
-- =========================================================

INSERT INTO problem_reports (
    id,
    created_at,
    message,
    status,
    user_id
) VALUES
    (
        1,
        '2026-08-06 09:00:00.000000',
        'Demo problem report.',
        'OPEN',
        2
    );

-- =========================================================
-- AUDIT LOGS
-- =========================================================

INSERT INTO audit_logs (
    id,
    action,
    created_at,
    description,
    target_id,
    target_type,
    admin_id
) VALUES
      (
          1,
          'CREATE_MOVIE',
          '2026-08-01 10:00:00.000000',
          'Created movie "Heneral Luna".',
          1,
          'MOVIE',
          1
      ),
      (
          2,
          'CREATE_MOVIE',
          '2026-08-01 10:05:00.000000',
          'Created movie "Magnifico".',
          2,
          'MOVIE',
          1
      );

-- =========================================================
-- RESET AUTO_INCREMENT VALUES
-- =========================================================

ALTER TABLE users
    AUTO_INCREMENT = 3;

ALTER TABLE genres
    AUTO_INCREMENT = 16;

ALTER TABLE movies
    AUTO_INCREMENT = 9;

ALTER TABLE reviews
    AUTO_INCREMENT = 4;

ALTER TABLE comments
    AUTO_INCREMENT = 2;

ALTER TABLE likes
    AUTO_INCREMENT = 3;

ALTER TABLE watched_movies
    AUTO_INCREMENT = 3;

ALTER TABLE problem_reports
    AUTO_INCREMENT = 2;

ALTER TABLE audit_logs
    AUTO_INCREMENT = 3;