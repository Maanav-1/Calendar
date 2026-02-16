package calendar.export;

/**
 * Factory to create the appropriate CalendarExporter based on file extension.
 */
public class ExporterFactory {

  /**
   * Returns the correct exporter for the given filename.
   *
   * @param filename The name of the file to export to.
   * @return A concrete implementation of CalendarExporter.
   * @throws Exception If the file format is not supported.
   */
  public static CalendarExporter getExporter(String filename) throws Exception {
    if (filename.toLowerCase().endsWith(".csv")) {
      return new CsvExporter();
    } else if (filename.toLowerCase().endsWith(".ical")) {
      return new IcalExporter();
    } else {
      throw new Exception("Invalid file format. Must end in .csv or .ical");
    }
  }
}