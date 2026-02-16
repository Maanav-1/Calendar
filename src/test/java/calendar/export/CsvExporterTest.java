package calendar.export;

import static org.junit.Assert.assertEquals;

import calendar.model.CalendarEvent;
import calendar.model.EventLocation;
import calendar.model.EventStatus;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/**
 * Unit tests for the CsvExporter utility.
 */
public class CsvExporterTest {

  @Rule
  public TemporaryFolder tempFolder = new TemporaryFolder();

  private ZoneId testZone;
  private List<CalendarEvent> events;

  /**
   * setup.
   */
  @Before
  public void setUp() {
    testZone = ZoneId.of("America/New_York");
    events = new ArrayList<>();

    ZonedDateTime start1 = ZonedDateTime.of(2025, 12, 25, 9, 0, 0, 0, testZone);
    ZonedDateTime end1 = start1.plusHours(1);
    CalendarEvent event1 = new CalendarEvent.CalendarEventBuilder("Event 1", start1)
        .withEnd(end1)
        .withDescription("A simple event")
        .withLocation(EventLocation.PHYSICAL)
        .withStatus(EventStatus.PRIVATE)
        .build();

    ZonedDateTime start2 = ZonedDateTime.of(2025, 12, 26, 8, 0, 0, 0, testZone);
    CalendarEvent event2 = new CalendarEvent.CalendarEventBuilder("Event 2, All Day", start2)
        .withDescription("Has a comma, and \"quotes\"")
        .withLocation(EventLocation.ONLINE)
        .withStatus(EventStatus.PUBLIC)
        .build();

    events.add(event1);
    events.add(event2);
  }

  @Test
  public void testExportTocsv() throws IOException {
    Path file = tempFolder.newFile("test.csv").toPath();
    String filename = file.toString();

    CsvExporter.exportTocsv(events, filename, testZone);

    List<String> lines = Files.readAllLines(file);

    String lineSeparator = System.lineSeparator();
    String expectedContent =
        "Subject,Start Date,Start Time,End Date,End Time,Description,Location,Private"
            + lineSeparator
            + "Event 1,12/25/2025,09:00,12/25/2025,10:00,A simple event,Physical,True"
            + lineSeparator
            + "\"Event 2, All Day\",12/26/2025,08:00,12/26/2025,17:00,"
            + "\"Has a comma, and \"\"quotes\"\"\",Online,False"
            + lineSeparator;

    String actualContent = new String(Files.readAllBytes(file));

    assertEquals(expectedContent, actualContent);
    assertEquals(3, lines.size());
  }

  @Test
  public void testExportCsvWithEmptyEvents() throws IOException {
    Path file = tempFolder.newFile("empty.csv").toPath();
    String filename = file.toString();

    CsvExporter.exportTocsv(new ArrayList<>(), filename, testZone);

    String lineSeparator = System.lineSeparator();
    String expectedContent =
        "Subject,Start Date,Start Time,End Date,End Time,Description,Location,Private"
            + lineSeparator;

    String actualContent = new String(Files.readAllBytes(file));
    assertEquals(expectedContent, actualContent);
  }
}