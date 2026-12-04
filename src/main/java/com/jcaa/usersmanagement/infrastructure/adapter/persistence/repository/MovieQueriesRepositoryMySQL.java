package com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository;

import com.jcaa.usersmanagement.application.port.out.MovieQueriesPort;
import com.jcaa.usersmanagement.domain.model.MovieModel;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.mapper.MoviePersistenceMapper;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class MovieQueriesRepositoryMySQL implements MovieQueriesPort {

  private static final String SQL_BY_TITLE =
      "SELECT * FROM movies WHERE distribution_title LIKE ? "
          + "OR original_title LIKE ? ORDER BY distribution_title";

  private static final String SQL_BY_GENRE =
      "SELECT * FROM movies WHERE genre LIKE ? ORDER BY distribution_title";

  private static final String SQL_BY_AGE_RATING =
      "SELECT * FROM movies WHERE age_rating = ? ORDER BY distribution_title";

  private static final String SQL_BY_COUNTRY =
      "SELECT DISTINCT m.* FROM movies m "
          + "INNER JOIN movie_countries mc ON m.id = mc.movie_id "
          + "WHERE mc.country LIKE ? ORDER BY m.distribution_title";

  private static final String SQL_COUNT_BY_COUNTRY =
      "SELECT country, COUNT(DISTINCT movie_id) AS total_movies "
          + "FROM movie_countries GROUP BY country ORDER BY country";

  private static final String SQL_SELECT_COUNTRIES =
      "SELECT movie_id, country FROM movie_countries ORDER BY movie_id, country";

  private final Connection connection;

  public MovieQueriesRepositoryMySQL(final Connection connection) {
    this.connection = connection;
  }

  @Override
  public List<MovieModel> findByTitle(final String title) {
    return findMovies(SQL_BY_TITLE, "%" + title.trim() + "%", true);
  }

  @Override
  public List<MovieModel> findByGenre(final String genre) {
    return findMovies(SQL_BY_GENRE, "%" + genre.trim() + "%", false);
  }

  @Override
  public List<MovieModel> findByAgeRating(final String ageRating) {
    return findMovies(
        SQL_BY_AGE_RATING,
        ageRating.trim().toUpperCase(Locale.ROOT),
        false);
  }

  @Override
  public List<MovieModel> findByCountry(final String country) {
    return findMovies(SQL_BY_COUNTRY, "%" + country.trim() + "%", false);
  }

  @Override
  public List<Map<String, Object>> countMoviesByCountry() {
    final List<Map<String, Object>> results = new ArrayList<>();

    try (PreparedStatement statement = connection.prepareStatement(SQL_COUNT_BY_COUNTRY);
        ResultSet resultSet = statement.executeQuery()) {

      while (resultSet.next()) {
        final Map<String, Object> row = new HashMap<>();
        row.put("country", resultSet.getString("country"));
        row.put("total_movies", resultSet.getInt("total_movies"));
        results.add(row);
      }

      return results;
    } catch (final SQLException exception) {
      throw new IllegalStateException(
          "Could not count movies by country: " + exception.getMessage(), exception);
    }
  }

  private List<MovieModel> findMovies(
      final String sql, final String value, final boolean twoParameters) {

    try {
      final Map<String, List<String>> countriesByMovie = getAllCountries();

      try (PreparedStatement statement = connection.prepareStatement(sql)) {
        statement.setString(1, value);

        if (twoParameters) {
          statement.setString(2, value);
        }

        try (ResultSet resultSet = statement.executeQuery()) {
          return MoviePersistenceMapper.fromResultSetToModelList(
              resultSet, countriesByMovie);
        }
      }
    } catch (final SQLException exception) {
      throw new IllegalStateException(
          "Could not execute movie query: " + exception.getMessage(), exception);
    }
  }

  private Map<String, List<String>> getAllCountries() throws SQLException {
    final Map<String, List<String>> countriesByMovie = new HashMap<>();

    try (PreparedStatement statement = connection.prepareStatement(SQL_SELECT_COUNTRIES);
        ResultSet resultSet = statement.executeQuery()) {

      while (resultSet.next()) {
        countriesByMovie
            .computeIfAbsent(resultSet.getString("movie_id"), key -> new ArrayList<>())
            .add(resultSet.getString("country"));
      }
    }

    return countriesByMovie;
  }
}