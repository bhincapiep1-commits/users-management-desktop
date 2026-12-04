package com.jcaa.usersmanagement.infrastructure.adapter.report;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class PdfReportExporter implements ReportExporter {

  @Override
  public void export(List<Map<String, Object>> data, Path outputPath) throws IOException {
    List<String> lines = new ArrayList<>();
    lines.add("CINE - QUERY REPORT");
    lines.add(" ");

    if (data.isEmpty()) {
      lines.add("No hay registros para mostrar.");
    } else {
      lines.add(String.join(" | ", data.get(0).keySet()));
      lines.add("------------------------------------------------------------");

      for (Map<String, Object> row : data) {
        List<String> values = new ArrayList<>();
        for (Object value : row.values()) {
          values.add(value == null ? "" : String.valueOf(value));
        }
        lines.add(String.join(" | ", values));
      }
    }

    StringBuilder stream = new StringBuilder();
    stream.append("BT\n/F1 10 Tf\n50 790 Td\n");

    int count = 0;
    for (String line : lines) {
      if (count++ >= 55) {
        break;
      }
      stream.append("(").append(pdfEscape(toPdfText(line))).append(") Tj\n");
      stream.append("0 -13 Td\n");
    }

    stream.append("ET");

    String content = stream.toString();

    List<String> objects = List.of(
        "<< /Type /Catalog /Pages 2 0 R >>",
        "<< /Type /Pages /Kids [3 0 R] /Count 1 >>",
        "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] "
            + "/Resources << /Font << /F1 4 0 R >> >> /Contents 5 0 R >>",
        "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>",
        "<< /Length " + content.getBytes(StandardCharsets.ISO_8859_1).length
            + " >>\nstream\n" + content + "\nendstream"
    );

    StringBuilder pdf = new StringBuilder("%PDF-1.4\n");
    List<Integer> offsets = new ArrayList<>();
    offsets.add(0);

    for (int i = 0; i < objects.size(); i++) {
      offsets.add(pdf.toString().getBytes(StandardCharsets.ISO_8859_1).length);
      pdf.append(i + 1).append(" 0 obj\n")
          .append(objects.get(i)).append("\nendobj\n");
    }

    int xrefOffset = pdf.toString().getBytes(StandardCharsets.ISO_8859_1).length;

    pdf.append("xref\n0 ").append(objects.size() + 1).append("\n");
    pdf.append("0000000000 65535 f \n");

    for (int i = 1; i < offsets.size(); i++) {
      pdf.append(String.format("%010d 00000 n \n", offsets.get(i)));
    }

    pdf.append("trailer\n<< /Size ").append(objects.size() + 1)
        .append(" /Root 1 0 R >>\n")
        .append("startxref\n").append(xrefOffset).append("\n%%EOF");

    Files.write(outputPath, pdf.toString().getBytes(StandardCharsets.ISO_8859_1));
  }

  private String toPdfText(String value) {
    StringBuilder result = new StringBuilder();
    for (char character : value.toCharArray()) {
      result.append(character >= 32 && character <= 126 ? character : '?');
    }
    return result.toString();
  }

  private String pdfEscape(String value) {
    return value.replace("\\", "\\\\")
        .replace("(", "\\(")
        .replace(")", "\\)");
  }

  @Override
  public String getFormat() {
    return "PDF";
  }
}