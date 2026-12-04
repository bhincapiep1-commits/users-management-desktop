-- =============================================
-- Datos de prueba para las consultas CEA
-- INSERT IGNORE evita modificar registros existentes
-- =============================================

USE crud_usuarios;

INSERT IGNORE INTO movies (
    id, distribution_title, original_title, genre,
    original_language, spanish_subtitles, production_year,
    official_website, duration_minutes, age_rating,
    release_date_santiago, summary
) VALUES
(
    'cea-test-0001',
    'The Matrix',
    'The Matrix',
    'Science Fiction',
    'English',
    TRUE,
    1999,
    'https://www.warnerbros.com/',
    136,
    'PLUS_15',
    '1999-03-31',
    'Película de ciencia ficción para pruebas de consultas.'
),
(
    'cea-test-0002',
    'Toy Story',
    'Toy Story',
    'Animation',
    'English',
    TRUE,
    1995,
    'https://www.pixar.com/',
    81,
    'ALL',
    '1995-11-22',
    'Película de animación para pruebas de consultas.'
),
(
    'cea-test-0003',
    'Parasite',
    'Gisaengchung',
    'Drama',
    'Korean',
    TRUE,
    2019,
    'https://www.neonrated.com/',
    132,
    'PLUS_15',
    '2019-05-30',
    'Película de drama para pruebas de consultas.'
),
(
    'cea-test-0004',
    'Spirited Away',
    'Sen to Chihiro no Kamikakushi',
    'Animation',
    'Japanese',
    TRUE,
    2001,
    'https://www.ghibli.jp/',
    125,
    'PLUS_9',
    '2001-07-20',
    'Película de animación japonesa para pruebas de consultas.'
),
(
    'cea-test-0005',
    'A Fantastic Woman',
    'Una mujer fantastica',
    'Drama',
    'Spanish',
    TRUE,
    2017,
    'https://www.sonyclassics.com/',
    104,
    'PLUS_15',
    '2017-04-06',
    'Película chilena de drama para pruebas de consultas.'
);

INSERT IGNORE INTO movie_countries (movie_id, country) VALUES
('cea-test-0001', 'United States'),
('cea-test-0002', 'United States'),
('cea-test-0003', 'South Korea'),
('cea-test-0004', 'Japan'),
('cea-test-0005', 'Chile');