package com.jcaa.usersmanagement.infrastructure.adapter.report;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public final class ExcelReportExporter implements ReportExporter {

  @Override
  public void export(List<Map<String, Object>> data, Path outputPath) throws IOException {
    List<String> headers = data.isEmpty()
        ? List.of("Resultado")
        : new ArrayList<>(data.get(0).keySet());

    try (ZipOutputStream zip = new ZipOutputStream(
        java.nio.file.Files.newOutputStream(outputPath))) {

      addEntry(zip, "[Content_Types].xml",
          "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
          + "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">"
          + "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>"
          + "<Default Extension=\"xml\" ContentType=\"application/xml\"/>"
          + "<Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>"
          + "<Override PartName=\"/xl/worksheets/sheet1.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>"
          + "</Types>");

      addEntry(zip, "_rels/.rels",
          "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
          + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
          + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/>"
          + "</Relationships>");

      addEntry(zip, "xl/workbook.xml",
          "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
          + "<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" "
          + "xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\">"
          + "<sheets><sheet name=\"Report\" sheetId=\"1\" r:id=\"rId1\"/></sheets>"
          + "</workbook>");

      addEntry(zip, "xl/_rels/workbook.xml.rels",
          "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
          + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
          + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet1.xml\"/>"
          + "</Relationships>");

      StringBuilder sheet = new StringBuilder();
      sheet.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>")
          .append("<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">")
          .append("<sheetData>");

      sheet.append("<row r=\"1\">");
      for (int c = 0; c < headers.size(); c++) {
        appendCell(sheet, columnName(c) + "1", headers.get(c));
      }
      sheet.append("</row>");

      for (int r = 0; r < data.size(); r++) {
        sheet.append("<row r=\"").append(r + 2).append("\">");
        Map<String, Object> row = data.get(r);

        for (int c = 0; c < headers.size(); c++) {
          Object value = row.get(headers.get(c));
          appendCell(sheet, columnName(c) + (r + 2),
              value == null ? "" : String.valueOf(value));
        }
        sheet.append("</row>");
      }

      if (data.isEmpty()) {
        sheet.append("<row r=\"2\">");
        appendCell(sheet, "A2", "Sin datos");
        sheet.append("</row>");
      }

      sheet.append("</sheetData></worksheet>");
      addEntry(zip, "xl/worksheets/sheet1.xml", sheet.toString());
    }
  }

  private void appendCell(StringBuilder xml, String reference, String value) {
    xml.append("<c r=\"").append(reference)
        .append("\" t=\"inlineStr\"><is><t xml:space=\"preserve\">")
        .append(escapeXml(value))
        .append("</t></is></c>");
  }

  private String columnName(int index) {
    StringBuilder name = new StringBuilder();
    int value = index + 1;

    while (value > 0) {
      int remainder = (value - 1) % 26;
      name.insert(0, (char) ('A' + remainder));
      value = (value - 1) / 26;
    }

    return name.toString();
  }

  private String escapeXml(String value) {
    return value.replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&apos;");
  }

  private void addEntry(ZipOutputStream zip, String name, String content)
      throws IOException {
    zip.putNextEntry(new ZipEntry(name));
    zip.write(content.getBytes(StandardCharsets.UTF_8));
    zip.closeEntry();
  }

  @Override
  public String getFormat() {
    return "EXCEL";
  }
}