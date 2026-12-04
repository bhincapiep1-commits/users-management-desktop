package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli;

import com.jcaa.usersmanagement.application.port.out.EmailSenderPort;
import com.jcaa.usersmanagement.infrastructure.adapter.report.ReportExportService;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.CreateMovieHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.CreateUserHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.DeleteMovieHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.DeleteUserHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.FindMovieByIdHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.FindUserByIdHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.ListMoviesHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.ListUsersHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.LoginHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.MovieQueriesHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.OperationHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.UpdateMovieHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.UpdateUserHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.MovieResponsePrinter;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.UserResponsePrinter;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.menu.MenuOption;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.MovieController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.UserController;
import jakarta.validation.ConstraintViolationException;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class UserManagementCli {

  private static final String BANNER =
      """
      ==========================================
       Users and Movies Management System
      ==========================================""";

  private static final String MENU_BORDER = "  ==========================================";

  private final UserController userController;
  private final MovieController movieController;
  private final ConsoleIO console;
  private final ReportExportService reportExportService;
  private final EmailSenderPort emailSender;

  public void start() {
    console.println(BANNER);

    final UserResponsePrinter userPrinter = new UserResponsePrinter(console);
    final MovieResponsePrinter moviePrinter = new MovieResponsePrinter(console);

    runLoop(buildHandlers(userPrinter, moviePrinter));
  }

  private void runLoop(final Map<MenuOption, OperationHandler> handlers) {
    boolean running = true;

    while (running) {
      printMenu();

      final int choice = console.readInt("\n  Option: ");
      final Optional<MenuOption> option = MenuOption.fromNumber(choice);

      if (option.isEmpty()) {
        console.println("  Invalid option. Please try again.");
      } else if (option.get() == MenuOption.EXIT) {
        console.println("\n  Goodbye!\n");
        running = false;
      } else {
        executeHandler(handlers, option.get());
      }
    }
  }

  private void executeHandler(
      final Map<MenuOption, OperationHandler> handlers, final MenuOption option) {
    try {
      final OperationHandler handler = handlers.get(option);

      if (handler == null) {
        console.println("  This menu option is not available.");
        return;
      }

      handler.handle();

    } catch (final ConstraintViolationException exception) {
      console.println("  Validation errors:");
      exception.getConstraintViolations()
          .forEach(violation -> console.println("    - " + violation.getMessage()));
    } catch (final RuntimeException exception) {
      console.println("  Unexpected error: " + exception.getMessage());
    }
  }

  private Map<MenuOption, OperationHandler> buildHandlers(
      final UserResponsePrinter userPrinter,
      final MovieResponsePrinter moviePrinter) {

    return Map.ofEntries(
        Map.entry(MenuOption.LIST_USERS,
            new ListUsersHandler(userController, userPrinter)),
        Map.entry(MenuOption.FIND_USER,
            new FindUserByIdHandler(userController, console, userPrinter)),
        Map.entry(MenuOption.CREATE_USER,
            new CreateUserHandler(userController, console, userPrinter)),
        Map.entry(MenuOption.UPDATE_USER,
            new UpdateUserHandler(userController, console, userPrinter)),
        Map.entry(MenuOption.DELETE_USER,
            new DeleteUserHandler(userController, console)),
        Map.entry(MenuOption.LOGIN,
            new LoginHandler(userController, console, userPrinter)),
        Map.entry(MenuOption.LIST_MOVIES,
            new ListMoviesHandler(movieController, moviePrinter)),
        Map.entry(MenuOption.FIND_MOVIE,
            new FindMovieByIdHandler(movieController, console, moviePrinter)),
        Map.entry(MenuOption.CREATE_MOVIE,
            new CreateMovieHandler(movieController, console, moviePrinter)),
        Map.entry(MenuOption.UPDATE_MOVIE,
            new UpdateMovieHandler(movieController, console, moviePrinter)),
        Map.entry(MenuOption.DELETE_MOVIE,
            new DeleteMovieHandler(movieController, console)),

        Map.entry(MenuOption.SEARCH_MOVIE_TITLE,
            new MovieQueriesHandler(movieController, console, reportExportService,
                emailSender, MovieQueriesHandler.QueryType.TITLE)),
        Map.entry(MenuOption.SEARCH_MOVIE_GENRE,
            new MovieQueriesHandler(movieController, console, reportExportService,
                emailSender, MovieQueriesHandler.QueryType.GENRE)),
        Map.entry(MenuOption.SEARCH_MOVIE_RATING,
            new MovieQueriesHandler(movieController, console, reportExportService,
                emailSender, MovieQueriesHandler.QueryType.AGE_RATING)),
        Map.entry(MenuOption.SEARCH_MOVIE_COUNTRY,
            new MovieQueriesHandler(movieController, console, reportExportService,
                emailSender, MovieQueriesHandler.QueryType.COUNTRY)),
        Map.entry(MenuOption.COUNT_MOVIES_COUNTRY,
            new MovieQueriesHandler(movieController, console, reportExportService,
                emailSender, MovieQueriesHandler.QueryType.COUNT_BY_COUNTRY)));
  }

  private void printMenu() {
    console.println();
    console.println(MENU_BORDER);
    console.println("    Main Menu");
    console.println(MENU_BORDER);

    for (final MenuOption option : MenuOption.values()) {
      console.printf("    [%d] %s%n", option.getNumber(), option.getDescription());
    }

    console.println(MENU_BORDER);
  }
}