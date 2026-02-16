package calendar.export;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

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
 * Unit tests for the IcalExporter utility.
 */
public class IcalExporterTest {

  @Rule
  public TemporaryFolder tempFolder = new TemporaryFolder();

  private ZoneId testZone;
  private List<CalendarEvent> events;
  private String testCalName = "MyTestCal";

  /**
   * setup.
   */
  @Before
  public void setUp() {
    testZone = ZoneId.of("America/New_York");
    events = new ArrayList<>();

    ZonedDateTime start1 = ZonedDateTime.of(2025, 11, 20, 14, 0, 0, 0, testZone);
    ZonedDateTime end1 = start1.plusHours(2);
    CalendarEvent event1 = new CalendarEvent.CalendarEventBuilder("Full Event", start1)
        .withEnd(end1)
        .withDescription("Event with all fields")
        .withLocation(EventLocation.PHYSICAL)
        .withStatus(EventStatus.PRIVATE)
        .build();

    ZonedDateTime start2 = ZonedDateTime.of(2025, 11, 21, 10, 0, 0, 0, testZone);
    CalendarEvent event2 = new CalendarEvent.CalendarEventBuilder("Minimal Event", start2)
        .withDescription(null)
        .build();

    events.add(event1);
    events.add(event2);
  }

  @Test
  public void testExportToIcal() throws IOException {
    Path file = tempFolder.newFile("test.ical").toPath();
    String filename = file.toString();

    IcalExporter.exportToIcal(events, testCalName, testZone, filename);

    String content = new String(Files.readAllBytes(file));
    String lineSeparator = System.lineSeparator();

    assertTrue(content.startsWith("BEGIN:VCALENDAR" + lineSeparator));
    assertTrue(content.contains("VERSION:2.0" + lineSeparator));
    assertTrue(content.contains("PRODID:-//CalendarApp//EN" + lineSeparator));
    assertTrue(content.contains("X-WR-CALNAME:" + testCalName + lineSeparator));
    assertTrue(content.contains("X-WR-TIMEZONE:" + testZone.getId() + lineSeparator));


    String[] vevents = content.split("BEGIN:VEVENT");
    String fullEventBlock = "";
    String minimalEventBlock = "";


    for (String block : vevents) {
      if (block.contains("SUMMARY:Full Event")) {
        fullEventBlock = block;
      } else if (block.contains("SUMMARY:Minimal Event")) {
        minimalEventBlock = block;
      }
    }

    String e1Start = "DTSTART;TZID=America/New_York:20251120T140000";
    String e1End = "DTEND;TZID=America/New_York:20251120T160000";
    assertTrue(fullEventBlock.contains("SUMMARY:Full Event" + lineSeparator));
    assertTrue(fullEventBlock.contains(e1Start + lineSeparator));
    assertTrue(fullEventBlock.contains(e1End + lineSeparator));
    assertTrue(fullEventBlock.contains("DESCRIPTION:Event with all fields" + lineSeparator));
    assertTrue(fullEventBlock.contains("LOCATION:Physical" + lineSeparator));
    assertTrue(fullEventBlock.contains("CLASS:private" + lineSeparator));
    assertTrue(fullEventBlock.contains("END:VEVENT" + lineSeparator));

    String e2Start = "DTSTART;TZID=America/New_York:20251121T100000";
    String e2End = "DTEND;TZID=America/New_York:20251121T110000";
    assertTrue(minimalEventBlock.contains("SUMMARY:Minimal Event" + lineSeparator));
    assertTrue(minimalEventBlock.contains(e2Start + lineSeparator));
    assertTrue(minimalEventBlock.contains(e2End + lineSeparator));
    assertTrue(minimalEventBlock.contains("LOCATION:Online" + lineSeparator));
    assertTrue(minimalEventBlock.contains("CLASS:public" + lineSeparator));

    assertFalse("Minimal event block should not contain DESCRIPTION tag",
        minimalEventBlock.contains("DESCRIPTION:"));
    assertTrue(content.endsWith("END:VCALENDAR" + lineSeparator));
  }
}