package com.jcaa.usersmanagement.infrastructure.adapter.report;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public interface ReportExporter {

  void export(List<Map<String, Object>> data, Path outputPath) throws IOException;

  String getFormat();
}