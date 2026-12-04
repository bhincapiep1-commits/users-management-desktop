package com.jcaa.usersmanagement.infrastructure.adapter.report;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public final class JsonReportExporter implements ReportExporter {

  @Override
  public void export(List<Map<String, Object>> data, Path outputPath) throws IOException {
    StringBuilder json = new StringBuilder("[\n");

    for (int i = 0; i < data.size(); i++) {
      Map<String, Object> row = data.get(i);
      json.append("  {\n");

      int column = 0;
      for (Map.Entry<String, Object> entry : row.entrySet()) {
        json.append("    \"")
            .append(escape(entry.getKey()))
            .append("\": ");

        Object value = entry.getValue();

        if (value == null) {
          json.append("null");
        } else if (value instanceof Number || value instanceof Boolean) {
          json.append(value);
        } else {
          json.append("\"").append(escape(String.valueOf(value))).append("\"");
        }

        if (++column < row.size()) {
          json.append(",");
        }
        json.append("\n");
      }

      json.append("  }");
      if (i < data.size() - 1) {
        json.append(",");
      }
      json.append("\n");
    }

    json.append("]\n");
    Files.writeString(outputPath, json.toString(), StandardCharsets.UTF_8);
  }

  private String escape(String value) {
    return value.replace("\\", "\\\\")
        .replace("\"", "\\\"")
        .replace("\b", "\\b")
        .replace("\f", "\\f")
        .replace("\n", "\\n")
        .replace("\r", "\\r")
        .replace("\t", "\\t");
  }

  @Override
  public String getFormat() {
    return "JSON";
  }
}