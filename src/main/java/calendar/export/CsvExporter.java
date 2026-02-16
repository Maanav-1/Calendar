package calendar.export;

import calendar.model.CalendarEvent;
import calendar.model.EventLocation;
import calendar.model.EventStatus;
import calendar.model.InterfaceCalendarModel;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * A utility class dedicated to exporting calendar data to CSV.
 */
public class CsvExporter implements CalendarExporter {

  private static final DateTimeFormatter CSV_DATE_FORMAT =
      DateTimeFormatter.ofPattern("MM/dd/yyyy");
  private static final DateTimeFormatter CSV_TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

  private static final String CSV_HEADER =
      "Subject,Start Date,Start Time,End Date,End Time,Description,Location,Private";

  @Override
  public Path export(List<CalendarEvent> events, InterfaceCalendarModel model, String filename)
      throws IOException {

    return exportTocsv(events, filename, model.getTimeZone());
  }

  /**
   * Exports a list of events to a CSV file.
   * Kept static for backward compatibility with tests.
   */
  public static Path exportTocsv(List<CalendarEvent> events, String filename, ZoneId zoneId)
      throws IOException {
    Path filePath = Paths.get(filename).toAbsolutePath();

    try (BufferedWriter writer = Files.newBufferedWriter(filePath)) {
      writer.write(CSV_HEADER);
      writer.newLine();

      for (CalendarEvent event : events) {
        writer.write(formatEventAsCsv(event, zoneId));
        writer.newLine();
      }
    }
    return filePath;
  }

  private static String formatEventAsCsv(CalendarEvent event, ZoneId zoneId) {
    ZonedDateTime startInZone = event.getStart().withZoneSameInstant(zoneId);
    ZonedDateTime endInZone = event.getEnd().withZoneSameInstant(zoneId);

    String startDate = startInZone.format(CSV_DATE_FORMAT);
    String startTime = startInZone.format(CSV_TIME_FORMAT);
    String endDate = endInZone.format(CSV_DATE_FORMAT);
    String endTime = endInZone.format(CSV_TIME_FORMAT);

    String isPrivate = (event.getStatus() == EventStatus.PRIVATE) ? "True" : "False";
    String locationStr = (event.getLocation() == EventLocation.PHYSICAL) ? "Physical" : "Online";

    return String.join(",",
        escapeCsvField(event.getSubject()),
        escapeCsvField(startDate),
        escapeCsvField(startTime),
        escapeCsvField(endDate),
        escapeCsvField(endTime),
        escapeCsvField(event.getDescription()),
        escapeCsvField(locationStr),
        escapeCsvField(isPrivate)
    );
  }

  private static String escapeCsvField(String field) {
    if (field == null || field.isEmpty()) {
      return "";
    }
    String processed = field;
    if (processed.contains("\"") || processed.contains(",") || processed.contains("\n")) {
      processed = processed.replace("\"", "\"\"");
      processed = "\"" + processed + "\"";
    }
    return processed;
  }
}