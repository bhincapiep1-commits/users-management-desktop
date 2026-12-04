package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.menu;

import java.util.Optional;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MenuOption {

  LIST_USERS(1, "List all users"),
  FIND_USER(2, "Find user by ID"),
  CREATE_USER(3, "Create user"),
  UPDATE_USER(4, "Update user"),
  DELETE_USER(5, "Delete user"),
  LOGIN(6, "Login"),
  LIST_MOVIES(7, "List all movies"),
  FIND_MOVIE(8, "Find movie by ID"),
  CREATE_MOVIE(9, "Create movie"),
  UPDATE_MOVIE(10, "Update movie"),
  DELETE_MOVIE(11, "Delete movie"),
  SEARCH_MOVIE_TITLE(12, "Search movies by title"),
  SEARCH_MOVIE_GENRE(13, "Search movies by genre"),
  SEARCH_MOVIE_RATING(14, "Search movies by age rating"),
  SEARCH_MOVIE_COUNTRY(15, "Search movies by country"),
  COUNT_MOVIES_COUNTRY(16, "Count movies by country"),
  EXIT(0, "Exit");

  private final int number;
  private final String description;

  public static Optional<MenuOption> fromNumber(final int number) {
    for (final MenuOption option : values()) {
      if (option.number == number) {
        return Optional.of(option);
      }
    }
    return Optional.empty();
  }
}
