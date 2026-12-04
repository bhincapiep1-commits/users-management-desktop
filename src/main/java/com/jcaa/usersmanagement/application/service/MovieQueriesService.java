package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.in.MovieQueriesUseCase;
import com.jcaa.usersmanagement.application.port.out.MovieQueriesPort;
import com.jcaa.usersmanagement.domain.model.MovieModel;
import java.util.List;
import java.util.Map;

public final class MovieQueriesService implements MovieQueriesUseCase {

  private final MovieQueriesPort movieQueriesPort;

  public MovieQueriesService(final MovieQueriesPort movieQueriesPort) {
    this.movieQueriesPort = movieQueriesPort;
  }

  @Override
  public List<MovieModel> findByTitle(final String title) {
    return movieQueriesPort.findByTitle(title);
  }

  @Override
  public List<MovieModel> findByGenre(final String genre) {
    return movieQueriesPort.findByGenre(genre);
  }

  @Override
  public List<MovieModel> findByAgeRating(final String ageRating) {
    return movieQueriesPort.findByAgeRating(ageRating);
  }

  @Override
  public List<MovieModel> findByCountry(final String country) {
    return movieQueriesPort.findByCountry(country);
  }

  @Override
  public List<Map<String, Object>> countMoviesByCountry() {
    return movieQueriesPort.countMoviesByCountry();
  }
}