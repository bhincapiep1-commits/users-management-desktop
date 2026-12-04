package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import com.jcaa.usersmanagement.application.port.out.EmailSenderPort;
import com.jcaa.usersmanagement.domain.model.EmailDestinationModel;
import com.jcaa.usersmanagement.domain.model.MovieModel;
import com.jcaa.usersmanagement.infrastructure.adapter.report.ReportExportService;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.MovieController;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class MovieQueriesHandler implements OperationHandler {

  public enum QueryType {
    TITLE, GENRE, AGE_RATING, COUNTRY, COUNT_BY_COUNTRY
  }

  private final MovieController movieController;
  private final ConsoleIO console;
  private final ReportExportService reportExportService;
  private final EmailSenderPort emailSender;
  private final QueryType queryType;

  public MovieQueriesHandler(
      final MovieController movieController,
      final ConsoleIO console,
      final ReportExportService reportExportService,
      final EmailSenderPort emailSender,
      final QueryType queryType) {
    this.movieController = movieController;
    this.console = console;
    this.reportExportService = reportExportService;
    this.emailSender = emailSender;
    this.queryType = queryType;
  }

  @Override
  public void handle() {
    final List<Map<String, Object>> results = executeQuery();

    console.println("  Results found: " + results.size());

    if (results.isEmpty()) {
      console.println("  No records found. Nothing to export.");
      return;
    }

    results.forEach(row -> console.println("  " + row));

    final Path exportedFile = exportResults(results);

    if (exportedFile != null) {
      sendReportByEmail(exportedFile, results.size());
    }
  }

  private List<Map<String, Object>> executeQuery() {
    switch (queryType) {
      case TITLE:
        return movieRows(movieController.findMoviesByTitle(
            console.readRequired("  Movie title: ")));
      case GENRE:
        return movieRows(movieController.findMoviesByGenre(
            console.readRequired("  Genre: ")));
      case AGE_RATING:
        return movieRows(movieController.findMoviesByAgeRating(
            console.readRequired("  Age rating (ALL, PLUS_9, PLUS_15, PLUS_18): ")));
      case COUNTRY:
        return movieRows(movieController.findMoviesByCountry(
            console.readRequired("  Country: ")));
      case COUNT_BY_COUNTRY:
        return movieController.countMoviesByCountry();
      default:
        throw new IllegalStateException("Unsupported query type");
    }
  }

  private List<Map<String, Object>> movieRows(final List<MovieModel> movies) {
    final List<Map<String, Object>> rows = new ArrayList<>();

    for (final MovieModel movie : movies) {
      final Map<String, Object> row = new LinkedHashMap<>();
      row.put("id", movie.getId().value());
      row.put("distribution_title", movie.getDistributionTitle());
      row.put("original_title", movie.getOriginalTitle());
      row.put("genre", movie.getGenre());
      row.put("countries", String.join(", ", movie.getCountriesOfOrigin()));
      row.put("production_year", movie.getProductionYear());
      row.put("age_rating", movie.getAgeRating().name());
      rows.add(row);
    }

    return rows;
  }

  private Path exportResults(final List<Map<String, Object>> results) {
    final String format = console.readOptional(
        "  Export format (JSON, EXCEL, PDF) or ENTER to skip: ");

    if (format == null || format.isBlank()) {
      console.println("  Export skipped.");
      return null;
    }

    final String normalized = format.trim().toUpperCase();
    final String extension;

    switch (normalized) {
      case "JSON":
        extension = "json";
        break;
      case "EXCEL":
        extension = "xlsx";
        break;
      case "PDF":
        extension = "pdf";
        break;
      default:
        console.println("  Unsupported format. Use JSON, EXCEL or PDF.");
        return null;
    }

    final String timestamp = LocalDateTime.now()
        .format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));

    final Path outputPath = Path.of(
        "reports", queryType.name().toLowerCase() + "_" + timestamp + "." + extension);

    try {
      reportExportService.export(normalized, results, outputPath);
      console.println("  Report exported successfully: " + outputPath.toAbsolutePath());
      return outputPath;
    } catch (final IOException | RuntimeException exception) {
      console.println("  Export failed: " + exception.getMessage());
      return null;
    }
  }

  private void sendReportByEmail(final Path reportPath, final int recordCount) {
    final String answer = console.readOptional(
        "  Send exported report by email? (S/N): ");

    if (answer == null || !answer.trim().equalsIgnoreCase("S")) {
      console.println("  Email sending skipped. The exported file was preserved.");
      return;
    }

    try {
      final String recipient = console.readRequired("  Recipient email: ");
      final String recipientName = console.readRequired("  Recipient name: ");

      final String format = getFormat(reportPath);
      final String date = LocalDateTime.now()
          .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

      final String subject = "CINE - Report: " + getQueryName();

      final String body =
          "<html><body>"
              + "<h2>CINE - Query Report</h2>"
              + "<p><strong>Query:</strong> " + getQueryName() + "</p>"
              + "<p><strong>Date:</strong> " + date + "</p>"
              + "<p><strong>Format:</strong> " + format + "</p>"
              + "<p><strong>Records:</strong> " + recordCount + "</p>"
              + "<p>The report is attached to this email.</p>"
              + "</body></html>";

      final EmailDestinationModel destination =
          new EmailDestinationModel(recipient, recipientName, subject, body);

      emailSender.sendWithAttachment(destination, reportPath);

      console.println("  Email sent successfully to: " + recipient);
      console.println("  Exported file preserved at: " + reportPath.toAbsolutePath());

    } catch (final RuntimeException exception) {
      console.println("  Email sending failed: " + exception.getMessage());
      console.println("  The exported file is still available at: "
          + reportPath.toAbsolutePath());
    }
  }

  private String getQueryName() {
    switch (queryType) {
      case TITLE:
        return "Search movies by title";
      case GENRE:
        return "Search movies by genre";
      case AGE_RATING:
        return "Search movies by age rating";
      case COUNTRY:
        return "Search movies by country";
      case COUNT_BY_COUNTRY:
        return "Count movies by country";
      default:
        return queryType.name();
    }
  }

  private String getFormat(final Path reportPath) {
    final String fileName = reportPath.getFileName().toString();
    final int extensionIndex = fileName.lastIndexOf('.');
    return extensionIndex >= 0
        ? fileName.substring(extensionIndex + 1).toUpperCase()
        : "UNKNOWN";
  }
}