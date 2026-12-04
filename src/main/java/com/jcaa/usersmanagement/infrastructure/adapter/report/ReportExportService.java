package com.jcaa.usersmanagement.infrastructure.adapter.report;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class ReportExportService {

  private final Map<String, ReportExporter> exporters;

  public ReportExportService() {
    this.exporters = Map.of(
        "JSON", new JsonReportExporter(),
        "EXCEL", new ExcelReportExporter(),
        "PDF", new PdfReportExporter());
  }

  public void export(
      final String format,
      final List<Map<String, Object>> data,
      final Path outputPath) throws IOException {

    if (format == null || format.isBlank()) {
      throw new IllegalArgumentException("Export format cannot be empty");
    }

    final String normalizedFormat = format.trim().toUpperCase(Locale.ROOT);
    final ReportExporter exporter = exporters.get(normalizedFormat);

    if (exporter == null) {
      throw new IllegalArgumentException(
          "Unsupported format: " + format
              + ". Supported formats: JSON, EXCEL, PDF");
    }

    final Path parent = outputPath.toAbsolutePath().getParent();

    if (parent != null) {
      Files.createDirectories(parent);
    }

    exporter.export(data, outputPath);
  }

  public List<String> getSupportedFormats() {
    return List.copyOf(exporters.keySet());
  }
}