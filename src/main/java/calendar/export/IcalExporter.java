package calendar.export;

import calendar.model.CalendarEvent;
import calendar.model.InterfaceCalendarModel;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * A utility class to export calendar events to the iCal (.ical) format.
 */
public class IcalExporter implements CalendarExporter {

  private static final DateTimeFormatter ICAL_DATE_TIME_FORMAT =
      DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss");
  private static final String LINE_SEPARATOR = System.lineSeparator();

  @Override
  public Path export(List<CalendarEvent> events, InterfaceCalendarModel model, String filename)
      throws IOException {
    return exportToIcal(events, model.getName(), model.getTimeZone(), filename);
  }

  /**
   * Exports a list of events to an iCal file.
   * Kept static for backward compatibility with tests.
   */
  public static Path exportToIcal(List<CalendarEvent> events, String calendarName,
                                  ZoneId timeZone, String filename) throws IOException {
    Path filePath = Paths.get(filename).toAbsolutePath();

    try (BufferedWriter writer = Files.newBufferedWriter(filePath)) {
      writer.write("BEGIN:VCALENDAR");
      writer.newLine();
      writer.write("VERSION:2.0");
      writer.newLine();
      writer.write("PRODID:-//CalendarApp//EN");
      writer.newLine();
      writer.write("X-WR-CALNAME:" + calendarName);
      writer.newLine();
      writer.write("X-WR-TIMEZONE:" + timeZone.getId());
      writer.newLine();

      for (CalendarEvent event : events) {
        writer.write(formatEventAsIcal(event, timeZone));
        writer.newLine();
      }

      writer.write("END:VCALENDAR");
      writer.newLine();
    }
    return filePath;
  }

  private static String formatEventAsIcal(CalendarEvent event, ZoneId timeZone) {
    StringBuilder sb = new StringBuilder();

    sb.append("BEGIN:VEVENT").append(LINE_SEPARATOR);
    sb.append("UID:").append(event.getId()).append(LINE_SEPARATOR);
    sb.append("SUMMARY:").append(event.getSubject()).append(LINE_SEPARATOR);

    String dtStart = event.getStart().withZoneSameInstant(timeZone).format(ICAL_DATE_TIME_FORMAT);
    String dtEnd = event.getEnd().withZoneSameInstant(timeZone).format(ICAL_DATE_TIME_FORMAT);
    sb.append("DTSTART;TZID=").append(timeZone.getId()).append(":").append(dtStart)
        .append(LINE_SEPARATOR);
    sb.append("DTEND;TZID=").append(timeZone.getId()).append(":").append(dtEnd)
        .append(LINE_SEPARATOR);

    String description = event.getDescription();
    if (description != null && !description.isEmpty()) {
      sb.append("DESCRIPTION:").append(description).append(LINE_SEPARATOR);
    }
    sb.append("LOCATION:").append(event.getLocation()).append(LINE_SEPARATOR);
    sb.append("CLASS:").append(event.getStatus()).append(LINE_SEPARATOR);
    sb.append("END:VEVENT");
    return sb.toString();
  }
}