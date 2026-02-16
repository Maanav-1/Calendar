package calendar.export;

import calendar.model.CalendarEvent;
import calendar.model.InterfaceCalendarModel;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/**
 * Interface for exporting calendar data to different file formats.
 */
public interface CalendarExporter {
  /**
   * Exports the given events to a file.
   *
   * @param events   The list of events to export.
   * @param model    The calendar model (provides metadata like name and timezone).
   * @param filename The destination filename.
   * @return The path to the created file.
   * @throws IOException If an I/O error occurs.
   */
  Path export(List<CalendarEvent> events, InterfaceCalendarModel model, String filename)
      throws IOException;
}