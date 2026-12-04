package com.jcaa.usersmanagement.application.port.in;

import com.jcaa.usersmanagement.domain.model.MovieModel;
import java.util.List;
import java.util.Map;

public interface MovieQueriesUseCase {

  List<MovieModel> findByTitle(String title);

  List<MovieModel> findByGenre(String genre);

  List<MovieModel> findByAgeRating(String ageRating);

  List<MovieModel> findByCountry(String country);

  List<Map<String, Object>> countMoviesByCountry();
}