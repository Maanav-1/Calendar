package calendar;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import calendar.controller.CalendarController;
import calendar.controller.InputSource;
import calendar.model.CalendarException;
import calendar.model.CalendarManager;
import calendar.model.CalendarModel;
import calendar.model.InterfaceCalendarManager;
import calendar.model.InterfaceCalendarModel;
import calendar.view.InterfaceCalendarView;
import calendar.view.MockCalendarView;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * Integration test suite for the Calendar application.
 */
public class CalendarIntegrationTest {
  private final String testExportFileName = "my_cal.csv";
  private final String testExportIcalFileName = "my_cal.ical";
  private final ZoneId defaultZone = ZoneId.of("America/New_York");
  private InterfaceCalendarManager calendarManager;
  private InterfaceCalendarModel realModel;
  private InterfaceCalendarView mockView;
  private StringBuilder log;
  private CalendarController controller;

  /**
   * Sets up a fresh model, mock view, and clears any test file before each test.
   */
  @Before
  public void setUp() throws Exception {
    realModel = new CalendarModel("TestCalendar", defaultZone);
    calendarManager = new CalendarManager();
    calendarManager.createCalendar("TestCalendar", defaultZone);
    calendarManager.setActiveCalendar("TestCalendar");
    log = new StringBuilder();
    mockView = new MockCalendarView(log);
    cleanupTestFile();
  }

  /**
   * Cleans up the test file after each test.
   */
  @After
  public void tearDown() {
    cleanupTestFile();
  }

  private void cleanupTestFile() {
    try {
      Files.deleteIfExists(Paths.get(testExportFileName));

    } catch (IOException e) {
      System.err.println("Warning: Could not clean up test file: " + testExportFileName);
    }
    try {
      Files.deleteIfExists(Paths.get(testExportIcalFileName));

    } catch (IOException e) {
      System.err.println("Warning: Could not clean up test file: " + testExportIcalFileName);
    }
  }

  private void runScript(List<String> commands) {
    InputSource mockInput = new TestInputSource(commands);
    controller = new CalendarController(calendarManager, mockView, mockInput);
    controller.run();
  }

  @Test
  public void testCreateAndShowIntegration() {
    List<String> userCommands = Arrays.asList(
        "create event \"All-day meeting\" on 2025-11-20",
        "create event \"Lunch\" from 2025-11-20T12:00 to 2025-11-20T13:00",
        "show status on 2025-11-20T08:00",
        "show status on 2025-11-20T10:00",
        "show status on 2025-11-20T12:30",
        "show status on 2025-11-20T16:59",
        "show status on 2025-11-20T07:59",
        "show status on 2025-11-20T11:30",
        "show status on 2025-11-20T17:00",
        "show status on 2025-11-20T20:00",
        "exit"
    );
    runScript(userCommands);
    String expectedLog =
        "MESSAGE: Event created successfully.\n"
            + "MESSAGE: Event created successfully.\n"
            + "STATUS: Busy\n"
            + "STATUS: Busy\n"
            + "STATUS: Busy\n"
            + "STATUS: Busy\n"
            + "STATUS: Available\n"
            + "STATUS: Busy\n"
            + "STATUS: Available\n"
            + "STATUS: Available\n";
    assertEquals(expectedLog, log.toString());
  }

  @Test
  public void testCreateAndPrintIntegration() {
    List<String> userCommands = Arrays.asList(
        "create event \"Meeting\" on 2025-11-21",
        "create event \"Dentist\" from 2025-11-21T09:00 to 2025-11-21T10:00",
        "print events on 2025-11-21",
        "print events from 2025-11-21T08:30 to 2025-11-21T09:30",
        "print events on 2025-01-01",
        "exit"
    );
    runScript(userCommands);

    String expectedLog =
        "MESSAGE: Event created successfully.\n"
            + "MESSAGE: Event created successfully.\n"

            + "EVENTS: Meeting starting on 2025-11-21 at 08:00, "
            + "ending on 2025-11-21 at 17:00 at Online\n"
            + "EVENTS: Dentist starting on 2025-11-21 at 09:00, "
            + "ending on 2025-11-21 at 10:00 at Online\n"

            + "EVENTS: Meeting starting on 2025-11-21 at 08:00, "
            + "ending on 2025-11-21 at 17:00 at Online\n"
            + "EVENTS: Dentist starting on 2025-11-21 at 09:00, "
            + "ending on 2025-11-21 at 10:00 at Online\n"

            + "MESSAGE: No events found.\n";
    assertEquals(expectedLog, log.toString());
  }

  @Test
  public void testCreateEditAndVerifyIntegration() {
    List<String> userCommands = Arrays.asList(
        "create event \"Original Event\" from 2025-12-01T10:00 to 2025-12-01T11:00",

        "edit event location \"Original Event\" "
            + "from 2025-12-01T10:00 to 2025-12-01T11:00 with \"Physical\"",

        "edit event description \"Original Event\" "
            + "from 2025-12-01T10:00 to 2025-12-01T11:00 with \"My Test Desc\"",
        "print events on 2025-12-01",
        "exit"
    );
    runScript(userCommands);

    String expectedLog =
        "MESSAGE: Event created successfully.\n"
            + "MESSAGE: Event edited successfully.\n"
            + "MESSAGE: Event edited successfully.\n"

            + "EVENTS: Original Event starting on 2025-12-01 at 10:00, "
            + "ending on 2025-12-01 at 11:00 at Physical Description: \"My Test Desc\"\n";
    assertEquals(expectedLog, log.toString());
  }

  @Test
  public void testCreateEditSeriesAndVerifyIntegration() {
    List<String> userCommands = Arrays.asList(
        "create event \"Recurring Talk\" from 2025-11-03T14:00 to 2025-11-03T15:00 "
            + "repeats M until 2025-11-18",

        "edit events subject \"Recurring Talk\" "
            + "from 2025-11-10T14:00 with \"New Subject\"",
        "edit events description \"New Subject\" "
            + "from 2025-11-10T14:00 with \"Updated Desc\"",
        "print events on 2025-11-03",
        "print events on 2025-11-10",
        "print events on 2025-11-17",
        "exit"
    );
    runScript(userCommands);

    String expectedLog =
        "MESSAGE: Event created successfully.\n"
            + "MESSAGE: Event edited successfully.\n"
            + "MESSAGE: Event edited successfully.\n"

            + "EVENTS: Recurring Talk starting on 2025-11-03 at 14:00, "
            + "ending on 2025-11-03 at 15:00 at Online\n"

            + "EVENTS: New Subject starting on 2025-11-10 at 14:00, "
            + "ending on 2025-11-10 at 15:00 at Online Description: \"Updated Desc\"\n"

            + "EVENTS: New Subject starting on 2025-11-17 at 14:00, "
            + "ending on 2025-11-17 at 15:00 at Online Description: \"Updated Desc\"\n";
    assertEquals(expectedLog, log.toString());
  }

  @Test
  public void testExportCommandIntegration() throws IOException {
    List<String> userCommands = Arrays.asList(
        "create event \"Export Me\" on 2025-12-25",
        "export cal " + testExportFileName,
        "exit"
    );
    runScript(userCommands);

    assertTrue("Log should confirm export",
        log.toString().contains("EXPORT: ")
            && log.toString().contains(testExportFileName));

    File file = new File(testExportFileName);
    assertTrue("Export file was not created", file.exists());
    String fileContent = new String(Files.readAllBytes(Paths.get(testExportFileName)));
    String expectedCsvHeader = "Subject,Start Date,Start Time,End Date,End Time,"
        + "Description,Location,Private";

    String expectedCsvData = "Export Me,12/25/2025,08:00,12/25/2025,17:00,,Online,False";
    assertTrue("CSV Header is incorrect", fileContent.contains(expectedCsvHeader));
    assertTrue("CSV Data is incorrect", fileContent.contains(expectedCsvData));
  }

  @Test
  public void testFileInputSourceNoExitError() throws IOException {
    File tempFile = File.createTempFile("test_no_exit", ".txt");
    tempFile.deleteOnExit();
    try (FileWriter writer = new FileWriter(tempFile)) {
      writer.write("create event \"Test\" on 2025-01-01\n");
    }
    InputSource fileInput = new calendar.controller.FileInputSource(
        tempFile.getAbsolutePath());
    controller = new CalendarController(calendarManager, mockView, fileInput);
    controller.run();
    String expectedLog =
        "MESSAGE: Event created successfully.\n"
            + "ERROR: Input file ended without an 'exit' command.\n";
    assertEquals(expectedLog, log.toString());
  }

  @Test
  public void testControllerErrorHandling() {
    List<String> userCommands = Arrays.asList(
        "fly to the moon",

        "create event \"Bad Create\" on 2025-10-30T10:00",
        "create event \"Incomplete\"",

        "show status on 2025",
        "show status",
        "show status at 2025-01-01T10:00",
        "show user on 2025-01-01T10:00",

        "print events from 2025-10-01",

        "edit event \"subject\" \"Event\"",

        "export",
        "export cal",
        "export calendar file.csv",
        "export cal file.csv extra",

        "create event \"Duplicate\" on 2025-12-31",
        "create event \"Duplicate\" on 2025-12-31",
        "exit"
    );
    runScript(userCommands);

    String expectedLog =
        "ERROR: Unknown command: fly to the moon\n"
            + "ERROR: Invalid date format: '2025-10-30T10:00'. Expected format: YYYY-MM-DD\n"
            + "ERROR: Invalid 'create' command structure. Command is too short.\n"
            + "ERROR: Invalid date/time format: '2025'. Expected format: YYYY-MM-DDTHH:MM\n"
            + "ERROR: Usage: show status on YYYY-MM-DDTHH:MM\n"
            + "ERROR: Usage: show status on YYYY-MM-DDTHH:MM\n"
            + "ERROR: Usage: show status on YYYY-MM-DDTHH:MM\n"
            + "ERROR: Usage: print events from YYYY-MM-DDTHH:MM to YYYY-MM-DDTHH:MM\n"
            +
            "ERROR: Invalid 'edit event' command. Usage: edit event <prop> <subj> "
            + "from <start> to <end> with <val>\n"
            + "ERROR: Usage: export cal <fileName.csv|fileName.ical>\n"
            + "ERROR: Usage: export cal <fileName.csv|fileName.ical>\n"
            + "ERROR: Unknown command: export calendar file.csv\n"
            + "ERROR: Usage: export cal <fileName.csv|fileName.ical>\n"
            + "MESSAGE: Event created successfully.\n"
            + "ERROR: Event conflict: An event with subject 'Duplicate' "
            + "from 2025-12-31T08:00-05:00[America/New_York] "
            + "to 2025-12-31T17:00-05:00[America/New_York] already exists.\n";
    assertEquals(expectedLog, log.toString());
  }

  @Test
  public void testCreateCommandSuccessBranches() {
    List<String> userCommands = Arrays.asList(
        "create event \"Weekly Standup\" on 2025-10-27 repeats M for 3 times",
        "create event \"Project X\" on 2025-10-28 repeats T until 2025-11-05",
        "create event \"Team Sync\" from 2025-10-29T10:00 to 2025-10-29T11:00 "
            + "repeats W for 2 times",
        "exit"
    );
    runScript(userCommands);
    String expectedLog =
        "MESSAGE: Event created successfully.\n"
            + "MESSAGE: Event created successfully.\n"
            + "MESSAGE: Event created successfully.\n";
    assertEquals(expectedLog, log.toString());
    try {
      assertEquals(7, calendarManager.getActiveCalendar().getAllEvents().size());
    } catch (CalendarException e) {
      fail();
    }
  }

  @Test
  public void testCreateCommandErrorHandling() {
    List<String> userCommands = Arrays.asList(
        "create event \"Test\" at 2025-01-01",
        "create event \"Test\" on",
        "create event \"Test\" on 2025-01-01 foo",
        "create event \"Test\" on 2025-01-01 repeats",
        "create event \"Test\" on 2025-01-01 repeats M for 5",
        "create event \"Test\" on 2025-01-01 repeats M until 2025-01-01 foo",
        "create event \"Test\" on 2025-01-01 repeats M during 5 times",
        "create event \"Test\" from 2025-01-01T10:00",
        "create event \"Test\" from 2025-01-01T10:00 until 2025-01-01T11:00",
        "create event \"Test\" from 2025-01-01T10:00 to 2025-01-01T11:00 foo",
        "create event \"Test\" from 2025-01-01T10:00 to 2025-01-01T11:00 repeats",
        "create event \"Test\" from 2025-01-01T10:00 to 2025-01-01T11:00 "
            + "repeats M for 5",
        "create event \"Test\" from 2025-01-01T10:00 to 2025-01-01T11:00 "
            + "repeats M until 2025-01-01 foo",
        "create event \"Test\" from 2025-01-01T10:00 to 2025-10-01T11:00 "
            + "repeats M during 5 times",
        "exit"
    );
    runScript(userCommands);
    String expectedLog =
        "ERROR: Invalid 'create' command. Must be '... on <date>' or '... from <start>'.\n"
            + "ERROR: Invalid 'create' command structure. Command is too short.\n"
            + "ERROR: Invalid command structure. Expected 'repeats'.\n"
            + "ERROR: Invalid 'repeats' command. Command is too short.\n"
            + "ERROR: Invalid command. Usage: ... repeats <weekdays> for <N> times\n"
            + "ERROR: Invalid command. Usage: ... repeats <weekdays> until <dateString>\n"
            + "ERROR: Invalid repeat type: during. Must be 'for' or 'until'.\n"
            + "ERROR: Invalid 'create from' command. Usage: ... from <start> to <end>\n"
            + "ERROR: Invalid command. Expected 'to' keyword after start time.\n"
            + "ERROR: Invalid command structure. Expected 'repeats'.\n"
            + "ERROR: Invalid 'repeats' command. Command is too short.\n"
            + "ERROR: Invalid command. Usage: ... repeats <weekdays> for <N> times\n"
            + "ERROR: Invalid command. Usage: ... repeats <weekdays> until <dateString>\n"
            + "ERROR: Invalid repeat type: during. Must be 'for' or 'until'.\n";
    assertEquals(expectedLog, log.toString());
  }

  @Test
  public void testEditCommandErrorHandling() {
    List<String> userCommands = Arrays.asList(
        "create event \"Find Me\" from 2025-01-01T10:00 to 2025-01-01T11:00",
        "edit",
        "edit foo",
        "edit event location \"Find Me\" from 2025-01-01T10:00",
        "edit event location \"Find Me\" from 2025-01-01T10:00 to 2025-01-01T11:00 "
            + "foo \"val\"",
        "edit events subject \"Find Me\" from 2025-01-01T10:00",
        "edit events subject \"Find Me\" from 2025-01-01T10:00 foo \"val\"",
        "edit series subject \"Find Me\" from 2025-01-01T10:00",
        "edit series subject \"Find Me\" from 2025-01-01T10:00 foo \"val\"",
        "edit event location \"No Event\" from 2025-01-01T10:00 "
            + "to 2025-01-01T11:00 with \"val\"",
        "edit events subject \"No Event\" from 2025-01-01T10:00 with \"val\"",
        "edit event badprop \"Find Me\" from 2025-01-01T10:00 "
            + "to 2025-01-01T11:00 with \"val\"",
        "exit"
    );
    runScript(userCommands);

    String expectedLog =
        "MESSAGE: Event created successfully.\n"
            + "ERROR: Invalid 'edit' command. Must be 'event', 'events', or 'series'.\n"
            + "ERROR: Invalid edit type. Must be 'event', 'events', or 'series'.\n"
            + "ERROR: Invalid 'edit event' command. Usage: edit event <prop> <subj> "
            + "from <start> to <end> with <val>\n"
            + "ERROR: Expected 'with'\n"
            + "ERROR: Invalid 'edit events' command. Usage: edit events <prop> <subj> "
            + "from <start> with <val>\n"
            + "ERROR: Expected 'with'\n"
            + "ERROR: Invalid 'edit series' command. Usage: edit series <prop> <subj> "
            + "from <start> with <val>\n"
            + "ERROR: Expected 'with'\n"

            + "ERROR: Could not find a unique event to edit. "
            + "Error: No event found with specified subject, start, and end.\n"

            + "ERROR: Could not find a unique event to edit. "
            + "Error: No event found with specified subject and start time.\n"

            + "ERROR: Unknown property to edit: 'badprop'\n";
    assertEquals(expectedLog, log.toString());
  }

  @Test
  public void testPrintCommandErrorHandling() {
    List<String> userCommands = Arrays.asList(
        "print",
        "print foo",
        "print events at 2025-01-01",
        "print events on 2025-01-01 2025-01-02",
        "print events from 2025-01-01T10:00 to",
        "exit"
    );
    runScript(userCommands);
    String expectedLog =
        "ERROR: Invalid 'print' command.\n"
            + "ERROR: Invalid 'print' command.\n"
            + "ERROR: Invalid 'print' command. Must be 'on' or 'from'.\n"
            + "ERROR: Usage: print events on YYYY-MM-DD\n"
            + "ERROR: Usage: print events from YYYY-MM-DDTHH:MM "
            + "to YYYY-MM-DDTHH:MM\n";
    assertEquals(expectedLog, log.toString());
  }

  @Test
  public void testCalendarManagerAndTimezoneIntegration() {
    List<String> userCommands = Arrays.asList(
        "create calendar --name ForeignCal --timezone Europe/Paris",

        "create event \"EST Meeting\" from 2025-11-10T10:00 to 2025-11-10T11:00",

        "use calendar --name ForeignCal",

        "create event \"Paris Lunch\" from 2025-11-10T13:00 to 2025-11-10T14:00",

        "print events on 2025-11-10",

        "edit calendar --name ForeignCal --property name FrenchCal",
        "edit calendar --name FrenchCal --property timezone Asia/Kolkata",

        "create event \"Kolkata Check\" from 2025-11-10T18:00 to 2025-11-10T19:00",
        "print events on 2025-11-10",

        "create calendar --name TestCalendar --timezone Europe/London",

        "edit calendar --name FrenchCal --property timezone Bad/Zone",
        "exit"
    );
    runScript(userCommands);

    String expectedLog =
        "MESSAGE: Calendar 'ForeignCal' created successfully.\n"
            + "MESSAGE: Event created successfully.\n"
            + "MESSAGE: Now using calendar 'ForeignCal'.\n"
            + "MESSAGE: Event created successfully.\n"
            + "EVENTS: Paris Lunch starting on 2025-11-10 at 13:00,"
            + " ending on 2025-11-10 at 14:00 at Online\n"
            + "MESSAGE: Calendar 'ForeignCal' renamed to 'FrenchCal'.\n"
            + "MESSAGE: Calendar 'FrenchCal' timezone set to 'Asia/Kolkata'.\n"
            + "MESSAGE: Event created successfully.\n"
            + "EVENTS: Paris Lunch starting on 2025-11-10 at 17:30, "
            + "ending on 2025-11-10 at 18:30 at Online\n"
            + "EVENTS: Kolkata Check starting on 2025-11-10 at 18:00, "
            + "ending on 2025-11-10 at 19:00 at Online\n"
            + "ERROR: A calendar with the name 'TestCalendar' already exists.\n"
            + "ERROR: Invalid or unsupported timezone: Bad/Zone\n";

    assertEquals(expectedLog, log.toString());
  }

  @Test
  public void testCopyCommandsIntegration() {
    List<String> userCommands = Arrays.asList(
        "create calendar --name PSTCal --timezone America/Los_Angeles",
        "use calendar --name TestCalendar",

        "create event \"Source Event\" from 2025-12-01T10:00 to 2025-12-01T11:00",
        "create event \"All Day\" on 2025-12-02",
        "create event \"Series 1\" from 2025-12-03T09:00 to 2025-12-03T10:00 repeats W for 3 times",

        "copy event \"Source Event\" on 2025-12-01T10:00 --target PSTCal to 2025-12-02T10:00",

        "copy events on 2025-12-02 --target PSTCal to 2025-12-02",

        "copy events between 2025-12-10 and 2025-12-18 --target TestCalendar to 2026-01-01",

        "use calendar --name PSTCal",
        "print events on 2025-12-02",

        "use calendar --name TestCalendar",
        "print events on 2026-01-01",
        "print events on 2026-01-08",

        "exit"
    );
    runScript(userCommands);

    String expectedLog =
        "MESSAGE: Calendar 'PSTCal' created successfully.\n"
            + "MESSAGE: Now using calendar 'TestCalendar'.\n"
            + "MESSAGE: Event created successfully.\n"
            + "MESSAGE: Event created successfully.\n"
            + "MESSAGE: Event created successfully.\n"
            + "MESSAGE: Event copied successfully.\n"
            + "MESSAGE: Events copied successfully.\n"
            + "MESSAGE: Events copied successfully.\n"
            + "MESSAGE: Now using calendar 'PSTCal'.\n"
            + "EVENTS: All Day starting on 2025-12-02 at 05:00, "
            + "ending on 2025-12-02 at 14:00 at Online\n"
            + "EVENTS: Source Event starting on 2025-12-02 at 10:00, "
            + "ending on 2025-12-02 at 11:00 at Online\n"
            + "MESSAGE: Now using calendar 'TestCalendar'.\n"
            + "MESSAGE: No events found.\n"
            + "MESSAGE: No events found.\n";

    assertEquals(expectedLog, log.toString());
  }

  @Test
  public void testCopyCommandErrorHandling() {
    List<String> userCommands = Arrays.asList(
        "create calendar --name OtherCal --timezone Europe/London",
        "create event \"Existing Event\" from 2025-01-01T10:00 to 2025-01-01T11:00",
        "copy calendar Name --target OtherCal to 2026-01-01",
        "copy events next 2025-01-01 --target OtherCal to 2026-01-01",
        "copy event \"Existing Event\" from 2025-01-01T10:00 --target OtherCal to 2026-01-01T10:00",
        "copy events on 2025-01-01 --target OtherCal",
        "copy events between 2025-01-01 or 2025-01-05 --target OtherCal to 2026-01-01",
        "copy event \"Existing Event\" on 2025-01-01T10:00 --target MissingCal to 2026-01-01T10:00",
        "exit"
    );
    runScript(userCommands);

    String expectedLog =
        "MESSAGE: Calendar 'OtherCal' created successfully.\n"
            + "MESSAGE: Event created successfully.\n"
            + "ERROR: Unknown command: copy calendar Name --target OtherCal to 2026-01-01\n"
            + "ERROR: Invalid copy command. Must be 'copy events on' or 'copy events between'\n"
            + "ERROR: Usage: copy event <eventName> on <start> --target <calName> to <newStart>\n"
            + "ERROR: Usage: copy events on <date> --target <calName> to <newDate>\n"
            +
            "ERROR: Usage: copy events between <date> and <date> --target <calName> to <newDate>\n"
            + "ERROR: Calendar 'MissingCal' not found.\n";

    assertEquals(expectedLog, log.toString());
  }

  @Test
  public void testCopyEventMissingDestinationTime() {
    List<String> userCommands = Arrays.asList(
        "create calendar --name TargetCal --timezone Europe/London",
        "create event \"Sample Event\" from 2025-01-01T10:00 to 2025-01-01T11:00",
        "copy event \"Sample Event\" on 2025-01-01T10:00 --target TargetCal to",

        "exit"
    );
    runScript(userCommands);

    String expectedLog =
        "MESSAGE: Calendar 'TargetCal' created successfully.\n"
            + "MESSAGE: Event created successfully.\n"
            + "ERROR: Usage: copy event <eventName> on <start> --target <calName> to <newStart>\n";

    assertEquals(expectedLog, log.toString());
  }

  @Test
  public void testCopyEventUsageErrors() {
    List<String> userCommands = Arrays.asList(
        "create calendar --name OtherCal --timezone Europe/London",
        "create event \"Targeted Event\" from 2025-01-01T10:00 to 2025-01-01T11:00",
        "copy event \"Targeted Event\" on 2025-01-01T10:00 --target OtherCal to",
        "copy event \"Targeted Event\" FROM 2025-01-01T10:00 --target OtherCal to 2026-01-01T10:00",
        "copy event \"Targeted Event\" on 2025-01-01T10:00 "
            + "--DESTINATION OtherCal to 2026-01-01T10:00",
        "copy event \"Targeted Event\" on 2025-01-01T10:00 --target OtherCal AT 2026-01-01T10:00",

        "exit"
    );
    runScript(userCommands);

    String expectedUsage =
        "ERROR: Usage: copy event <eventName> on <start> --target <calName> to <newStart>\n";

    String expectedLog =
        "MESSAGE: Calendar 'OtherCal' created successfully.\n"
            + "MESSAGE: Event created successfully.\n"
            + expectedUsage
            + expectedUsage
            + expectedUsage
            + expectedUsage;

    assertEquals(expectedLog, log.toString());
  }

  @Test
  public void testCopyEventsBetweenUsageErrors() {
    List<String> userCommands = Arrays.asList(
        "create calendar --name Office --timezone America/New_York",
        "create calendar --name College --timezone Europe/London",
        "create calendar --name Leisure --timezone Asia/Kolkata",
        "create event \"Meeting Series\" from 2025-01-01T10:00 to 2025-01-01T11:00 "
            + "repeats M for 5 times",
        "copy events between 2025-01-01 and 2025-01-05 --target College to",
        "copy events between 2025-01-01 or 2025-01-05 --target Office to 2026-01-01",
        "copy events between 2025-01-01 and 2025-01-05 --dest Leisure to 2026-01-01",
        "copy events between 2025-01-01 and 2025-01-05 --target Office starting 2026-01-01",

        "exit"
    );
    runScript(userCommands);

    String expectedUsage = "ERROR: Usage: copy events between <date> and <date> --target "
        + "<calName> to <newDate>\n";

    String expectedLog =
        "MESSAGE: Calendar 'Office' created successfully.\n"
            + "MESSAGE: Calendar 'College' created successfully.\n"
            + "MESSAGE: Calendar 'Leisure' created successfully.\n"
            + "MESSAGE: Event created successfully.\n"

            + expectedUsage
            + expectedUsage
            + expectedUsage
            + expectedUsage;

    assertEquals(expectedLog, log.toString());
  }

  @Test
  public void testPrintCommandErrorLessArguments() {
    List<String> userCommands = Arrays.asList(
        "print events",
        "exit"
    );
    runScript(userCommands);
    String expectedLog =
        "ERROR: Invalid 'print' command.\n";

    assertEquals(expectedLog, log.toString());
  }

  @Test
  public void testInvalidPrintCommandSubcommand() {
    List<String> userCommands = Arrays.asList(
        "print receipt on 2025-01-01",
        "exit"
    );
    runScript(userCommands);
    String expectedLog =
        "ERROR: Invalid 'print' command.\n";

    assertEquals(expectedLog, log.toString());
  }

  @Test
  public void testCreateCalendarValid() {
    List<String> userCommands = Arrays.asList(
        "create calendar --name NewOfficeCal --timezone Europe/London",
        "exit"
    );
    runScript(userCommands);

    String expectedLog =
        "MESSAGE: Calendar 'NewOfficeCal' created successfully.\n";

    assertEquals(expectedLog, log.toString());
  }

  @Test
  public void testCreateCalendarInvalidMissing() {
    List<String> userCommands = Arrays.asList(
        "create calendar --timezone Europe/Paris",
        "create calendar --name MissingZoneCal",
        "exit"
    );
    runScript(userCommands);
    String expectedUsageError =
        "ERROR: Usage: create calendar --name <calName> --timezone area/location\n";
    String expectedLog = expectedUsageError + expectedUsageError;

    assertEquals(expectedLog, log.toString());
  }

  @Test
  public void testCreateCalendarInvalidTz() {
    List<String> userCommands = Arrays.asList(
        "create calendar --name BadZoneCal --timezone DUbai",
        "exit"
    );
    runScript(userCommands);

    String expectedLog =
        "ERROR: Invalid or unsupported timezone: DUbai\n";

    assertEquals(expectedLog, log.toString());
  }

  @Test
  public void testRunStandardFlowAndExit() {
    List<String> userCommands = Arrays.asList(
        "create event \"Test 1\" on 2025-01-01",
        "",
        "   ",
        "create event \"Test 2\" on 2025-01-02",
        "exit"
    );
    runScript(userCommands);

    String expectedLog =
        "MESSAGE: Event created successfully.\n"
            + "MESSAGE: Event created successfully.\n";

    assertEquals(expectedLog, log.toString());
  }

  @Test
  public void testRunCommandErrorHandling() {
    List<String> userCommands = Arrays.asList(
        "create event \"Test\" on 2025-11-01",
        "jog in park",
        "exit"
    );
    runScript(userCommands);

    String expectedLog =
        "MESSAGE: Event created successfully.\n"
            + "ERROR: Unknown command: jog in park\n";

    assertEquals(expectedLog, log.toString());
  }

  @Test
  public void testExportCommandIcalIntegration() throws IOException {
    cleanupTestFile();

    List<String> userCommands = Arrays.asList(
        "create event \"iCal Test\" from 2025-12-25T09:00 to 2025-12-25T10:00",
        "export cal " + testExportIcalFileName,
        "exit"
    );
    runScript(userCommands);

    assertTrue("Log should confirm iCal export",
        log.toString().contains("EXPORT: ")
            && log.toString().contains(testExportIcalFileName));

    File file = new File(testExportIcalFileName);
    assertTrue("iCal export file was not created", file.exists());
    String fileContent = new String(Files.readAllBytes(Paths.get(testExportIcalFileName)));

    assertTrue("iCal file must start with VCALENDAR tag", fileContent.contains("BEGIN:VCALENDAR"));
    assertTrue("iCal file must contain PRODID", fileContent.contains("PRODID:-//CalendarApp//EN"));
    assertTrue("iCal file must contain Calendar Name",
        fileContent.contains("X-WR-CALNAME:TestCalendar"));
    assertTrue("iCal file must contain TimeZone ID",
        fileContent.contains("X-WR-TIMEZONE:America/New_York"));

    assertTrue("iCal file must contain VEVENT start", fileContent.contains("BEGIN:VEVENT"));
    assertTrue("iCal file must contain VEVENT summary", fileContent.contains("SUMMARY:iCal Test"));

    assertTrue("iCal file must contain start time with TZID in correct format",
        fileContent.contains("DTSTART;TZID=America/New_York:20251225T090000"));
    assertTrue("iCal file must contain end time with TZID in correct format",
        fileContent.contains("DTEND;TZID=America/New_York:20251225T100000"));

    assertTrue("iCal file must end with VCALENDAR tag", fileContent.contains("END:VCALENDAR"));

    cleanupTestFile();
  }

  @Test
  public void testCreateCommandExceptions() {
    List<String> userCommands = Arrays.asList(
        "create",
        "create event",
        "create meeting \"Sub\" from 10:00 to 11:00",
        "create event \"Sub\" at 10:00",

        "create event \"Sub\" on",
        "create event \"Sub\" on 2025-01-01 and M for 5 times",
        "create event \"Sub\" on 2025-01-01 repeats M for",
        "create event \"Sub\" on 2025-01-01 repeats M for 5",
        "create event \"Sub\" on 2025-01-01 repeats M for 5 days",
        "create event \"Sub\" on 2025-01-01 repeats M until 2026-01-01 extra",
        "create event \"Sub\" on 2025-01-01 repeats M through 2026-01-01",

        "create event \"Sub\" from 2025-01-01T10:00",
        "create event \"Sub\" from 2025-01-01T10:00 until 2025-01-01T11:00",
        "create event \"Sub\" from 2025-01-01T10:00 to 2025-01-01T11:00 repeats",
        "create event \"Sub\" from 2025-01-01T10:00 to 2025-01-01T11:00 and M for 5 times",
        "create event \"Sub\" from 2025-01-01T10:00 to 2025-01-01T11:00 repeats M for 5",
        "create event \"Sub\" from 2025-01-01T10:00 to 2025-01-01T11:00 repeats "
            + "M until 2026-01-01 extra",

        "exit"
    );
    runScript(userCommands);

    String expectedLog =
        "ERROR: Invalid 'create' command structure. Command is too short.\n"
            + "ERROR: Invalid 'create' command structure. Command is too short.\n"
            + "ERROR: Invalid 'create' command structure. Command is too short.\n"
            + "ERROR: Invalid 'create' command. Must be '... on <date>' or '... from <start>'.\n"
            + "ERROR: Invalid 'create' command structure. Command is too short.\n"
            + "ERROR: Invalid command structure. Expected 'repeats'.\n"
            + "ERROR: Invalid 'repeats' command. Command is too short.\n"
            + "ERROR: Invalid command. Usage: ... repeats <weekdays> for <N> times\n"
            + "ERROR: Invalid command. Usage: ... repeats <weekdays> for <N> times\n"
            + "ERROR: Invalid command. Usage: ... repeats <weekdays> until <dateString>\n"
            + "ERROR: Invalid repeat type: through. Must be 'for' or 'until'.\n"
            + "ERROR: Invalid 'create from' command. Usage: ... from <start> to <end>\n"
            + "ERROR: Invalid command. Expected 'to' keyword after start time.\n"
            + "ERROR: Invalid 'repeats' command. Command is too short.\n"
            + "ERROR: Invalid command structure. Expected 'repeats'.\n"
            + "ERROR: Invalid command. Usage: ... repeats <weekdays> for <N> times\n"
            + "ERROR: Invalid command. Usage: ... repeats <weekdays> until <dateString>\n";

    assertEquals(expectedLog, log.toString());
  }

  @Test
  public void testPrintCommandExceptionsAndFormatting() {
    List<String> userCommands = Arrays.asList(
        "create event \"Meeting\" from 2025-11-15T10:00 to 2025-11-15T11:00",
        "create event \"Lunch\" from 2025-11-16T12:00 to 2025-11-16T13:00",
        "print events on",
        "print events on 2025-01-01 extra",
        "print events from 2025-01-01T10:00",
        "print events from 2025-01-01T10:00 through 2025-01-02T10:00",
        "print events on 2025-11-15",
        "print events on 2025-11-16",
        "exit"
    );
    runScript(userCommands);

    String expectedLog =
        "MESSAGE: Event created successfully.\n"
            + "MESSAGE: Event created successfully.\n"
            + "ERROR: Invalid 'print' command.\n"
            + "ERROR: Usage: print events on YYYY-MM-DD\n"
            + "ERROR: Usage: print events from YYYY-MM-DDTHH:MM to YYYY-MM-DDTHH:MM\n"
            + "ERROR: Usage: print events from YYYY-MM-DDTHH:MM to YYYY-MM-DDTHH:MM\n"
            +
            "EVENTS: Meeting starting on 2025-11-15 at 10:00, "
            +
            "ending on 2025-11-15 at 11:00 at Online\n"
            +
            "EVENTS: Lunch starting on 2025-11-16 at 12:00, "
            +
            "ending on 2025-11-16 at 13:00 at Online\n";

    assertEquals(expectedLog, log.toString());
  }

  @Test
  public void testIcalFormatLineSeparators() throws IOException {
    cleanupTestFile();
    List<String> userCommands = Arrays.asList(
        "create event \"iCal Newline Test\" from 2026-01-01T10:00 to 2026-01-01T11:00",
        "export cal " + testExportIcalFileName,
        "exit"
    );
    runScript(userCommands);

    File file = new File(testExportIcalFileName);
    assertTrue("iCal export file was not created", file.exists());
    String fileContent = new String(Files.readAllBytes(Paths.get(testExportIcalFileName)));

    String lineSeparator = System.lineSeparator();
    assertTrue("VCALENDAR tag must be followed by a newline separator",
        fileContent.contains("BEGIN:VCALENDAR" + lineSeparator));
    assertFalse("iCal tags must not be concatenated (BEGIN:VCALENDAR and VERSION:2.0)",
        fileContent.contains("BEGIN:VCALENDARVERSION:2.0"));
    cleanupTestFile();
  }

  @Test
  public void testIcalFormatIntegrity() throws IOException {
    cleanupTestFile();
    List<String> userCommands = Arrays.asList(
        "create event \"Version Check\" from 2026-01-01T10:00 to 2026-01-01T11:00",
        "export cal " + testExportIcalFileName,
        "exit"
    );
    runScript(userCommands);

    File file = new File(testExportIcalFileName);
    assertTrue(file.exists());
    String fileContent = new String(Files.readAllBytes(Paths.get(testExportIcalFileName)));
    assertTrue(fileContent.contains("VERSION:2.0"));
    assertFalse(fileContent.contains("VERSION:2.0PRODID:"));
    assertFalse(fileContent.contains("PRODID:-//CalendarApp//ENX-WR-CALNAME:"));
    assertFalse(fileContent.contains("X-WR-CALNAMEX-WR-TIMEZONE:"));
    assertFalse(fileContent.contains("X-WR-TIMEZONE:" + "BEGIN:VEVENT"));
    String eventOutput = "END:VEVENT";
    assertFalse(fileContent.contains(eventOutput + "END:VCALENDAR"));
    String lineSeparator = System.lineSeparator();
    assertTrue(fileContent.endsWith("END:VCALENDAR" + lineSeparator));

    cleanupTestFile();
  }

  @Test
  public void testCsvFormatLineSeparators() throws IOException {
    cleanupTestFile();

    List<String> userCommands = Arrays.asList(
        "create event \"CSV Test 1\" from 2026-02-10T09:00 to 2026-02-10T10:00",
        "create event \"CSV Test 2\" from 2026-02-11T12:00 to 2026-02-11T13:00",
        "export cal " + testExportFileName,
        "exit"
    );
    runScript(userCommands);

    File file = new File(testExportFileName);
    assertTrue("CSV export file was not created", file.exists());
    String fileContent = new String(Files.readAllBytes(Paths.get(testExportFileName)));
    String csvHeaderEnd = "Location,Private";
    String firstRowStart = "\"CSV Test 1\"";
    assertFalse("CSV header and first row must not be concatenated",
        fileContent.contains(csvHeaderEnd + firstRowStart));
    String[] lines = fileContent.split(System.lineSeparator());
    long actualRowCount = Arrays.stream(lines).filter(l -> !l.trim().isEmpty()).count();

    assertEquals(3, actualRowCount);

    cleanupTestFile();
  }

  private static class TestInputSource implements InputSource {
    private final List<String> commands;
    private int index = 0;

    public TestInputSource(List<String> commands) {
      this.commands = commands;
    }

    @Override
    public boolean hasNextLine() {
      return index < commands.size();
    }

    @Override
    public String readLine() throws IOException {
      if (index < commands.size()) {
        return commands.get(index++);
      }
      return null;
    }

    @Override
    public void close() throws IOException {
    }
  }
}