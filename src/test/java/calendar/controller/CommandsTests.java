package calendar.controller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import calendar.controller.commands.CommandInterface;
import calendar.controller.commands.CopyCommand;
import calendar.controller.commands.CreateCalendarCommand;
import calendar.controller.commands.CreateCommand;
import calendar.controller.commands.EditCalendarCommand;
import calendar.controller.commands.EditCommand;
import calendar.controller.commands.ExportCommand;
import calendar.controller.commands.ManagerCommandInterface;
import calendar.controller.commands.PrintCommand;
import calendar.controller.commands.ShowCommand;
import calendar.controller.commands.UseCalendarCommand;
import calendar.controller.utils.CommandParserUtils;
import calendar.model.CalendarEvent;
import calendar.model.InterfaceCalendarModel;
import calendar.model.MockCalendarManager;
import calendar.model.MockCalendarModel;
import calendar.view.InterfaceCalendarView;
import calendar.view.MockCalendarView;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

/**
 * Test class for calendar commands.
 * Tests the execution of Create, Edit, Print, Show, and Export commands using
 * mocks of View and Model.
 */
public class CommandsTests {

  private final ZoneId testZone = ZoneId.of("America/New_York");
  private final String activeName = "TestCal";
  private MockCalendarModel mockActiveModel;
  private MockCalendarManager mockManager;
  private MockCalendarView mockView;

  /**
   * Setting up mocks to test the controller.
   */
  @Before
  public void setUp() {
    mockActiveModel = new MockCalendarModel(activeName, testZone);
    mockManager = new MockCalendarManager(mockActiveModel);
    mockView = new MockCalendarView(new StringBuilder());
  }

  @Test
  public void testCreateCommandSimpleAllDayEvent() throws Exception {
    final String sub = "Opera session";
    List<String> args = Arrays.asList("event", "\"" + sub + "\"", "on", "2025-10-30");
    CommandInterface createCmd = new CreateCommand(new CommandParserUtils());

    createCmd.execute(mockActiveModel, mockView, args);

    String expectedModelLog = "getTimeZone called.\n"
        + String.format("addEvent: %s at 2025-10-30T08:00-04:00[America/New_York]\n", sub);
    String expectedViewLog = "MESSAGE: Event created successfully.\n";

    assertEquals(expectedModelLog, mockActiveModel.log.toString());
    assertEquals(expectedViewLog, mockView.getLog());
  }

  @Test
  public void testEditCommandSingleInstanceSuccess() throws Exception {
    final String ogSub = "Christmas Planning";
    final String newSub = "Thanksgiving party";

    List<String> args = Arrays.asList(
        "event", "subject", "\"" + ogSub + "\"",
        "from", "2025-10-30T08:00", "to", "2025-10-30T09:00",
        "with", "\"" + newSub + "\"");
    CommandInterface editCmd = new EditCommand(new CommandParserUtils());

    ZonedDateTime start = ZonedDateTime.of(2025, 10, 30, 8, 0, 0, 0, testZone);
    ZonedDateTime end = ZonedDateTime.of(2025, 10, 30, 9, 0, 0, 0, testZone);
    CalendarEvent mockOriginal =
        new CalendarEvent.CalendarEventBuilder(ogSub, start).withEnd(end).build();
    mockActiveModel.setNextEventToReturn(mockOriginal);

    editCmd.execute(mockActiveModel, mockView, args);

    String expectedModelLog = "getTimeZone called.\n"
        + String.format(
        "getUniqueEvent: %s from 2025-10-30T08:00-04:00[America/New_York] "
            + "to 2025-10-30T09:00-04:00[America/New_York]\n",
        ogSub)
        + String.format("editEvent: original %s, updated %s, scope SINGLE_INSTANCE\n",
        ogSub, newSub);
    String expectedViewLog = "MESSAGE: Event edited successfully.\n";

    assertEquals(expectedModelLog, mockActiveModel.log.toString());
    assertEquals(expectedViewLog, mockView.getLog());
  }

  @Test
  public void testPrintCommandNoEventsFound() throws Exception {
    List<String> args = Arrays.asList("events", "on", "2025-10-30");
    CommandInterface printCmd = new PrintCommand(new CommandParserUtils());
    mockActiveModel.setEventsToReturn(Collections.emptyList());

    printCmd.execute(mockActiveModel, mockView, args);

    String expectedModelLog = "getTimeZone called.\ngetEventsOnDay: 2025-10-30\n";
    String expectedViewLog = "MESSAGE: No events found.\n";

    assertEquals(expectedModelLog, mockActiveModel.log.toString());
    assertEquals(expectedViewLog, mockView.getLog());
  }

  @Test
  public void testShowCommandStatusAvailable() throws Exception {
    List<String> args = Arrays.asList("status", "on", "2025-10-30T08:00");
    CommandInterface showCmd = new ShowCommand(new CommandParserUtils());
    mockActiveModel.setIsBusyToReturn(false);

    showCmd.execute(mockActiveModel, mockView, args);

    String expectedTime = "2025-10-30T08:00-04:00[America/New_York]";
    String expectedModelLog = "getTimeZone called.\nisBusy called for " + expectedTime + ".\n";
    String expectedViewLog = "STATUS: Available\n";

    assertEquals(expectedModelLog, mockActiveModel.log.toString());
    assertEquals(expectedViewLog, mockView.getLog());
  }

  @Test
  public void testExportCommandIcalSuccess() throws Exception {
    ExportCommand exportCmd = new ExportCommand() {
      @Override
      public void execute(InterfaceCalendarModel model, InterfaceCalendarView view,
                          List<String> args) throws Exception {
        model.getAllEvents();
        model.getName();
        model.getTimeZone();
        view.displayExportConfirmation("/fake/path/" + args.get(1));
      }
    };

    List<String> args = Arrays.asList("cal", "my_calendar.ical");
    exportCmd.execute(mockActiveModel, mockView, args);

    String expectedModelLog = "getAllEvents called.\ngetName called.\ngetTimeZone called.\n";
    String expectedViewLog = "EXPORT: /fake/path/my_calendar.ical\n";

    assertEquals(expectedModelLog, mockActiveModel.log.toString());
    assertEquals(expectedViewLog, mockView.getLog());
  }

  @Test
  public void testCreateCalendarCommandSuccess() throws Exception {
    ManagerCommandInterface createCalCmd = new CreateCalendarCommand();
    List<String> args = Arrays.asList("--name", "HomeCal", "--timezone", "Europe/London");

    createCalCmd.execute(mockManager, mockView, args);

    String expectedManagerLog = "createCalendar: HomeCal, TimeZone: Europe/London\n";
    String expectedViewLog = "MESSAGE: Calendar 'HomeCal' created successfully.\n";

    assertEquals(expectedManagerLog, mockManager.log.toString());
    assertEquals(expectedViewLog, mockView.getLog());
  }

  @Test
  public void testUseCalendarCommandSuccess() throws Exception {
    ManagerCommandInterface useCalCmd = new UseCalendarCommand();
    List<String> args = Arrays.asList("--name", "PersonalCal");

    useCalCmd.execute(mockManager, mockView, args);

    String expectedManagerLog = "setActiveCalendar: PersonalCal\n";
    String expectedViewLog = "MESSAGE: Now using calendar 'PersonalCal'.\n";

    assertEquals(expectedManagerLog, mockManager.log.toString());
    assertEquals(expectedViewLog, mockView.getLog());
  }

  @Test
  public void testEditCalendarCommandRenameSuccess() throws Exception {
    ManagerCommandInterface editCalCmd = new EditCalendarCommand();
    List<String> args = Arrays.asList("--name", activeName, "--property", "name", "NewCalName");

    editCalCmd.execute(mockManager, mockView, args);

    String expectedManagerLog = "editCalendarName: from TestCal to NewCalName\n";
    String expectedViewLog = "MESSAGE: Calendar 'TestCal' renamed to 'NewCalName'.\n";

    assertEquals(expectedManagerLog, mockManager.log.toString());
    assertEquals(expectedViewLog, mockView.getLog());
  }

  @Test
  public void testCopyCommandSingleEventSuccess() throws Exception {
    final String sub = "Thanksgiving party";
    final CopyCommand copyCmd = new CopyCommand(new CommandParserUtils());
    String targetName = "TargetCal";

    ZonedDateTime start = ZonedDateTime.of(2025, 11, 10, 9, 0, 0, 0, testZone);
    CalendarEvent sourceEvent = new CalendarEvent.CalendarEventBuilder(sub, start).build();

    mockActiveModel.setNextEventToReturn(sourceEvent);
    InterfaceCalendarModel mockTargetModel = new MockCalendarModel(targetName, ZoneId.of("UTC"));
    mockManager.setTargetCalendar(mockTargetModel);
    mockManager.setWarningsToReturn(Collections.emptyList());

    List<String> args =
        new ArrayList<>(Arrays.asList("event", "\"" + sub + "\"", "on", "2025-11-10T09:00",
            "--target", targetName, "to", "2025-12-10T09:00"));

    copyCmd.execute(mockManager, mockView, args);

    String expectedActiveModelLog = "getTimeZone called.\n"
        +
        String.format("getEventBySubjectAndStart: %s at 2025-11-10T09:00-05:00[America/New_York]\n",
            sub);

    String expectedManagerLog = "getActiveCalendar called.\n"
        + "getCalendarByName: TargetCal\n"
        + String.format("copyEvent: %s to TargetCal at 2025-12-10T09:00Z[UTC]\n", sub);

    String expectedViewLog = "MESSAGE: Event copied successfully.\n";

    assertEquals("Active Model Log Mismatch", expectedActiveModelLog,
        mockActiveModel.log.toString());
    assertEquals("Manager Log Mismatch", expectedManagerLog, mockManager.log.toString());
    assertEquals("View Log Mismatch", expectedViewLog, mockView.getLog());
  }

  @Test
  public void testCopyEventsOnDateSuccess() throws Exception {
    CopyCommand copyCmd = new CopyCommand(new CommandParserUtils());
    String targetName = "TargetCal";
    InterfaceCalendarModel mockTargetModel =
        new MockCalendarModel(targetName, ZoneId.of("Europe/London"));
    mockManager.setTargetCalendar(mockTargetModel);
    mockManager.setWarningsToReturn(
        Collections.singletonList("Skipped conflicting event: 'Coffee Break'."));
    List<String> args = new ArrayList<>(Arrays.asList("events", "on", "2025-11-10",
        "--target", targetName, "to", "2025-12-01"));

    copyCmd.execute(mockManager, mockView, args);
    String expectedActiveModelLog = "getTimeZone called.\n";
    String expectedManagerLog = "getActiveCalendar called.\n"
        + "getCalendarByName: TargetCal\n"
        + "copyEventsOnDate: 2025-11-10 to TargetCal on 2025-12-01\n";

    String expectedViewLog = "MESSAGE: Events copied successfully.\n"
        + "MESSAGE: Warning: Skipped conflicting event: 'Coffee Break'.\n";

    assertEquals("Active Model Log Mismatch", expectedActiveModelLog,
        mockActiveModel.log.toString());
    assertEquals("Manager Log Mismatch", expectedManagerLog, mockManager.log.toString());
    assertEquals("View Log Mismatch", expectedViewLog, mockView.getLog());
  }

  @Test
  public void testCopyEventsBetweenDateSuccess() throws Exception {
    CopyCommand copyCmd = new CopyCommand(new CommandParserUtils());
    String targetName = "HolidayCal";

    InterfaceCalendarModel mockTargetModel =
        new MockCalendarModel(targetName, ZoneId.of("Australia/Sydney"));
    mockManager.setTargetCalendar(mockTargetModel);
    mockManager.setWarningsToReturn(Collections.emptyList());

    List<String> args =
        new ArrayList<>(Arrays.asList("events", "between", "2025-12-01", "and", "2025-12-31",
            "--target", targetName, "to", "2026-01-01"));

    copyCmd.execute(mockManager, mockView, args);

    String expectedActiveModelLog = "getTimeZone called.\n";
    String expectedManagerLog = "getActiveCalendar called.\n"
        + "getCalendarByName: HolidayCal\n"
        + "copyEventsInRange: from 2025-12-01 to 2025-12-31 to HolidayCal on 2026-01-01\n";

    String expectedViewLog = "MESSAGE: Events copied successfully.\n";

    assertEquals("Active Model Log Mismatch", expectedActiveModelLog,
        mockActiveModel.log.toString());
    assertEquals("Manager Log Mismatch", expectedManagerLog, mockManager.log.toString());
    assertEquals("View Log Mismatch", expectedViewLog, mockView.getLog());
  }

  @Test
  public void testCopyCommandInvalidTypeFailure() throws Exception {
    CopyCommand copyCmd = new CopyCommand(new CommandParserUtils());

    List<String> args = new ArrayList<>(Arrays.asList("calendar", "--target", "OtherCal"));

    try {
      copyCmd.execute(mockManager, mockView, args);
      fail();
    } catch (Exception e) {
      assertEquals("Invalid copy command. Must be 'copy event' or 'copy events'", e.getMessage());
    }
  }

  @Test
  public void testEditCalendarCommandTimezoneSuccess() throws Exception {
    ManagerCommandInterface editCalCmd = new EditCalendarCommand();
    final String calendarName = "MyTestCal";
    final String newZoneId = "Europe/Paris";

    List<String> args = Arrays.asList("--name", calendarName, "--property", "timezone", newZoneId);

    editCalCmd.execute(mockManager, mockView, args);

    String expectedManagerLog =
        String.format("editCalendarTimeZone: %s, New Zone: %s\n", calendarName, newZoneId);
    String expectedViewLog =
        String.format("MESSAGE: Calendar '%s' timezone set to '%s'.\n", calendarName, newZoneId);

    assertEquals("Manager Log Mismatch", expectedManagerLog, mockManager.log.toString());
    assertEquals("View Log Mismatch", expectedViewLog, mockView.getLog());
  }

  @Test
  public void testEditCalendarCommandInvalidPropertyFailure() throws Exception {
    ManagerCommandInterface editCalCmd = new EditCalendarCommand();
    final String invalidProperty = "color";

    List<String> args = Arrays.asList("--name", activeName, "--property", invalidProperty, "blue");

    try {
      editCalCmd.execute(mockManager, mockView, args);
      fail();
    } catch (Exception e) {
      assertEquals(
          String.format("Invalid property: '%s'. Must be 'name' or 'timezone'.", invalidProperty),
          e.getMessage());
    }
  }

  @Test
  public void testEditCalendarCommandInvalidUsageFailure() throws Exception {
    ManagerCommandInterface editCalCmd = new EditCalendarCommand();

    List<String> args = Arrays.asList("--name", activeName, "--property", "name");

    try {
      editCalCmd.execute(mockManager, mockView, args);
      fail();
    } catch (Exception e) {
      assertEquals("Usage: edit calendar --name <name> --property <name|timezone> <value>",
          e.getMessage());
    }
  }

  @Test
  public void testCopyEventInvalidUsageFailure() throws Exception {
    CopyCommand copyCmd = new CopyCommand(new CommandParserUtils());

    List<String> args = new ArrayList<>(
        Arrays.asList("event", "\"Subject\"", "on", "2025-11-10T09:00", "--target", "CalName"));

    try {
      copyCmd.execute(mockManager, mockView, args);
      fail();
    } catch (Exception e) {
      assertEquals("Usage: copy event <eventName> on <start> --target <calName> to <newStart>",
          e.getMessage());
    }
  }

  @Test
  public void testCopyEventsOnInvalidKeywordFailure() throws Exception {
    CopyCommand copyCmd = new CopyCommand(new CommandParserUtils());

    List<String> args = new ArrayList<>(
        Arrays.asList("events", "on", "2025-11-10", "--target", "TargetCal", "and", "2025-12-01"));

    try {
      copyCmd.execute(mockManager, mockView, args);
      fail();
    } catch (Exception e) {
      assertEquals("Usage: copy events on <date> --target <calName> to <newDate>", e.getMessage());
    }
  }

  @Test
  public void testCopyEventsBetweenMissingArgsFailure() throws Exception {
    CopyCommand copyCmd = new CopyCommand(new CommandParserUtils());

    List<String> args = new ArrayList<>(
        Arrays.asList("events", "between", "2025-12-01", "and", "2025-12-31", "--target",
            "TargetCal"));
    try {
      copyCmd.execute(mockManager, mockView, args);
      fail();
    } catch (Exception e) {
      assertEquals("Usage: copy events between <date> and <date> --target <calName> to <newDate>",
          e.getMessage());
    }
  }

  @Test
  public void testCopyEventsInvalidSubCommandFailure() throws Exception {
    CopyCommand copyCmd = new CopyCommand(new CommandParserUtils());
    List<String> args = new ArrayList<>(Arrays.asList("events", "today", "--target", "CalName"));

    try {
      copyCmd.execute(mockManager, mockView, args);
      fail();
    } catch (Exception e) {
      assertEquals("Invalid copy command. Must be 'copy events on' or 'copy events between'",
          e.getMessage());
    }
  }

  @Test
  public void testCopyCommandInvalidTypeFailureOuterElse() throws Exception {
    CopyCommand copyCmd = new CopyCommand(new CommandParserUtils());

    List<String> args = new ArrayList<>(Arrays.asList("calendar", "--target", "OtherCal"));

    try {
      copyCmd.execute(mockManager, mockView, args);
      fail();
    } catch (Exception e) {
      assertEquals("Invalid copy command. Must be 'copy event' or 'copy events'", e.getMessage());
    }
  }

  @Test
  public void testCopyEventMissingOnKeywordFailure() throws Exception {
    CopyCommand copyCmd = new CopyCommand(new CommandParserUtils());

    List<String> args = new ArrayList<>(
        Arrays.asList("event", "\"Subject\"", "at", "2025-11-10T09:00", "--target", "Cal", "to",
            "2025-12-10T09:00"));
    try {
      copyCmd.execute(mockManager, mockView, args);
      fail();
    } catch (Exception e) {
      assertEquals("Usage: copy event <eventName> on <start> --target <calName> to <newStart>",
          e.getMessage());
    }
  }

  @Test
  public void testCopyEventsOnMissingTargetKeywordFailure() throws Exception {
    CopyCommand copyCmd = new CopyCommand(new CommandParserUtils());

    List<String> args = new ArrayList<>(
        Arrays.asList("events", "on", "2025-11-10", "target", "TargetCal", "to", "2025-12-01"));
    try {
      copyCmd.execute(mockManager, mockView, args);
      fail("Expected Exception not thrown for invalid 'copy events on' syntax.");
    } catch (Exception e) {
      assertEquals("Usage: copy events on <date> --target <calName> to <newDate>", e.getMessage());
    }
  }

  @Test
  public void testCopyEventsBetweenMissingAndKeywordFailure() throws Exception {
    CopyCommand copyCmd = new CopyCommand(new CommandParserUtils());

    List<String> args = new ArrayList<>(
        Arrays.asList("events", "between", "2025-12-01", "until", "2025-12-31", "--target", "Cal",
            "to", "2026-01-01"));

    try {
      copyCmd.execute(mockManager, mockView, args);
      fail("Expected Exception not thrown for invalid 'copy events between' syntax.");
    } catch (Exception e) {
      assertEquals("Usage: copy events between <date> and <date> --target <calName> to <newDate>",
          e.getMessage());
    }
  }

  @Test
  public void testCopyEventsBetweenMissingToKeywordFailure() throws Exception {
    CopyCommand copyCmd = new CopyCommand(new CommandParserUtils());
    List<String> args = new ArrayList<>(
        Arrays.asList("events", "between", "2025-12-01", "and", "2025-12-31", "--target", "Cal",
            "starting", "2026-01-01"));

    try {
      copyCmd.execute(mockManager, mockView, args);
      fail("Expected Exception not thrown for invalid 'copy events between' syntax.");
    } catch (Exception e) {
      assertEquals("Usage: copy events between <date> and <date> --target <calName> to <newDate>",
          e.getMessage());
    }
  }

  @Test
  public void testCopyEventArgumentCountFailure() throws Exception {
    CopyCommand copyCmd = new CopyCommand(new CommandParserUtils());
    List<String> args = new ArrayList<>(
        Arrays.asList("event", "\"Subject\"", "on", "2025-11-10T09:00", "--target", "Cal", "to"));
    try {
      copyCmd.execute(mockManager, mockView, args);
      fail("Expected Exception not thrown for incorrect argument count.");
    } catch (Exception e) {
      assertEquals("Usage: copy event <eventName> on <start> --target <calName> to <newStart>",
          e.getMessage());
    }
  }
}