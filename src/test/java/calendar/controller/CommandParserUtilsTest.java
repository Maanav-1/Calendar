package calendar.controller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import calendar.controller.utils.CommandParserUtils;
import calendar.model.CalendarEvent;
import calendar.model.EventLocation;
import calendar.model.EventStatus;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.Before;
import org.junit.Test;


/**
 * Test class for CommandParserUtils.
 */
public class CommandParserUtilsTest {
  private final ZoneId testZone = ZoneId.of("America/New_York");
  private CommandParserUtils utils;
  private ZonedDateTime testStart;
  private ZonedDateTime testEnd;
  private CalendarEvent baseEvent;

  /**
   * Helper to create a base event for editing.
   *
   * @return A CalendarEvent with default values for testing.
   */
  private CalendarEvent createBaseEvent() {
    return new CalendarEvent.CalendarEventBuilder("Meeting", testStart)
        .withEnd(testEnd)
        .withDescription("Original Description")
        .withLocation(EventLocation.PHYSICAL)
        .withStatus(EventStatus.PUBLIC)
        .build();
  }

  /**
   * Initializes the CommandParserUtils and base test data before each test.
   */
  @Before
  public void setUp() {
    utils = new CommandParserUtils();
    testStart = ZonedDateTime.of(2025, 11, 1, 10, 0, 0, 0, testZone);
    testEnd = ZonedDateTime.of(2025, 11, 1, 11, 0, 0, 0, testZone);
    baseEvent = createBaseEvent();
  }

  @Test
  public void testParseFlaggedArgsSuccess() throws Exception {
    List<String> args = Arrays.asList("--name", "TestCal", "--timezone", "Asia/Kolkata");
    Map<String, String> result = CommandParserUtils.parseFlaggedArgs(args);
    assertEquals(2, result.size());
    assertEquals("TestCal", result.get("name"));
    assertEquals("Asia/Kolkata", result.get("timezone"));
  }

  @Test
  public void testParseFlaggedArgsIgnoresCaseForFlagKey() throws Exception {
    List<String> args = Arrays.asList("--NaMe", "CaseTest", "--TIMEZONE", "Europe/Paris");
    Map<String, String> result = CommandParserUtils.parseFlaggedArgs(args);
    assertEquals(2, result.size());
    assertEquals("CaseTest", result.get("name"));
    assertEquals("Europe/Paris", result.get("timezone"));
  }

  @Test
  public void testParseFlaggedArgsInvalidFormat() {
    List<String> args = Arrays.asList("--name", "TestCal", "value_without_flag");
    Exception exception = assertThrows(Exception.class, () ->
        CommandParserUtils.parseFlaggedArgs(args));
    assertEquals("Invalid argument format. Flags must have values.", exception.getMessage());
  }

  @Test
  public void testParseFlaggedArgsMissingFlagPrefix() {
    List<String> args = Arrays.asList("--name", "TestCal", "timezone", "Asia/Kolkata");
    Exception exception = assertThrows(Exception.class, () ->
        CommandParserUtils.parseFlaggedArgs(args));
    assertEquals("Invalid argument: timezone. Expected flag starting with '--'.",
        exception.getMessage());
  }

  @Test
  public void testParseFlaggedArgsEmptyList() throws Exception {
    Map<String, String> result = CommandParserUtils.parseFlaggedArgs(List.of());
    assertTrue(result.isEmpty());
  }

  @Test
  public void testStripQuotesSuccess() {
    assertEquals("Hello World", utils.stripQuotes("\"Hello World\""));
  }

  @Test
  public void testStripQuotesNoQuotes() {
    assertEquals("No Quotes", utils.stripQuotes("No Quotes"));
  }

  @Test
  public void testStripQuotesEmptyQuotes() {
    assertEquals("", utils.stripQuotes("\"\""));
  }

  @Test
  public void testStripQuotesStartQuoteOnly() {
    assertEquals("\"Hello", utils.stripQuotes("\"Hello"));
  }

  @Test
  public void testStripQuotesEndQuoteOnly() {
    assertEquals("Hello\"", utils.stripQuotes("Hello\""));
  }

  @Test
  public void testStripQuotesSingleQuote() {
    assertEquals("\"", utils.stripQuotes("\""));
  }

  @Test
  public void testParseDateTimeSuccess() throws Exception {
    String token = "2025-11-01T10:00";
    ZonedDateTime expected = ZonedDateTime.of(2025, 11, 1, 10, 0, 0, 0, testZone);
    assertEquals(expected, utils.parseDateTimeToZonedDateTime(token, testZone));
  }

  @Test
  public void testParseDateTimeInvalidFormat() {
    assertThrows(Exception.class, () ->
        utils.parseDateTimeToZonedDateTime("2025-11-01 10:00", testZone));
  }

  @Test
  public void testParseDateTimeExceptionMessage() {
    try {
      utils.parseDateTimeToZonedDateTime("invalid-token", testZone);
      fail("Exception was not thrown");
    } catch (Exception e) {
      String expectedMsg =
          "Invalid date/time format: 'invalid-token'. Expected format: YYYY-MM-DDTHH:MM";
      assertEquals(expectedMsg, e.getMessage());
    }
  }

  @Test
  public void testParseDateToZonedSuccess() throws Exception {
    String token = "2025-11-04";
    ZonedDateTime expected = ZonedDateTime.of(2025, 11, 4, 8, 0, 0, 0, testZone);
    assertEquals(expected, utils.parseDateToZonedDateTime(token, testZone));
  }

  @Test
  public void testParseDateToZonedInvalidFormat() {
    assertThrows(Exception.class, () ->
        utils.parseDateToZonedDateTime("2025/11/04", testZone));
  }

  @Test
  public void testParseDateToZonedExceptionMessage() {
    try {
      utils.parseDateToZonedDateTime("invalid-date", testZone);
      fail("Exception was not thrown");
    } catch (Exception e) {
      String expectedMsg = "Invalid date format: 'invalid-date'. Expected format: YYYY-MM-DD";
      assertEquals(expectedMsg, e.getMessage());
    }
  }

  @Test
  public void testParseDateSuccess() throws Exception {
    String token = "2025-11-20";
    LocalDate expected = LocalDate.of(2025, 11, 20);
    assertEquals(expected, utils.parseDate(token, testZone));
  }

  @Test
  public void testParseDateInvalidFormat() {
    assertThrows(Exception.class, () -> utils.parseDate("20-11-2025", testZone));
  }

  @Test
  public void testParseDateExceptionMessage() {
    try {
      utils.parseDate("invalid-date", testZone);
      fail("Exception was not thrown");
    } catch (Exception e) {
      assertEquals("Invalid date format: 'invalid-date'. Expected format: YYYY-MM-DD",
          e.getMessage());
    }
  }

  @Test
  public void testParseOccurrencesSuccess() throws Exception {
    assertEquals(10, utils.parseOccurrences("10"));
  }

  @Test
  public void testParseOccurrencesZero() {
    assertThrows(Exception.class, () -> utils.parseOccurrences("0"));
  }

  @Test
  public void testParseOccurrencesNegative() {
    assertThrows(Exception.class, () -> utils.parseOccurrences("-5"));
  }

  @Test
  public void testParseOccurrencesZeroExceptionMessage() {
    try {
      utils.parseOccurrences("0");
      fail("Exception was not thrown");
    } catch (Exception e) {
      assertEquals("Occurrences must be a positive number.", e.getMessage());
    }
  }

  @Test
  public void testParseOccurrencesNotaNumber() {
    assertThrows(Exception.class, () -> utils.parseOccurrences("five"));
  }

  @Test
  public void testParseOccurrencesNotaNumberExceptionMessage() {
    try {
      utils.parseOccurrences("five");
      fail("Exception was not thrown");
    } catch (Exception e) {
      assertEquals("Invalid number of occurrences: 'five' must be a whole number.",
          e.getMessage());
    }
  }

  @Test
  public void testParseWeekdaysAllDays() throws Exception {
    Set<DayOfWeek> expected = EnumSet.of(
        DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
        DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY, DayOfWeek.SUNDAY
    );

    assertEquals(expected, utils.parseWeekdays("MTWRFSU"));
  }

  @Test
  public void testParseWeekdaysEmpty() {
    assertThrows(Exception.class, () -> utils.parseWeekdays(""));
  }

  @Test
  public void testParseWeekdaysEmptyExceptionMessage() {
    try {
      utils.parseWeekdays("");
      fail("Exception was not thrown");
    } catch (Exception e) {
      assertEquals("You must specify at least one weekday for a recurring event.", e.getMessage());
    }
  }

  @Test
  public void testParseWeekdaysInvalidChar() {
    assertThrows(Exception.class, () -> utils.parseWeekdays("MWX"));
  }

  @Test
  public void testParseWeekdaysInvalidCharExceptionMessage() {
    try {
      utils.parseWeekdays("MXF");
      fail("Exception was not thrown");
    } catch (Exception e) {
      assertEquals("Invalid weekday character: 'X'. Use only M, T, W, R, F, S, U.", e.getMessage());
    }
  }

  @Test
  public void testParseStatusPublic() throws Exception {
    assertEquals(EventStatus.PUBLIC, utils.parseStatus("public"));
  }

  @Test
  public void testParseStatusPrivate() throws Exception {
    assertEquals(EventStatus.PRIVATE, utils.parseStatus("private"));
  }

  @Test
  public void testParseStatusCaseInsensitive() throws Exception {
    assertEquals(EventStatus.PUBLIC, utils.parseStatus("PUBLIC"));
    assertEquals(EventStatus.PRIVATE, utils.parseStatus("Private"));
  }

  @Test
  public void testParseStatusInvalid() {
    assertThrows(Exception.class, () -> utils.parseStatus("free"));
  }

  @Test
  public void testParseStatusInvalidExceptionMessage() {
    try {
      utils.parseStatus("invalid");
      fail("Exception was not thrown");
    } catch (Exception e) {
      assertEquals("Invalid status: 'invalid'. Must be 'public' or 'private'.", e.getMessage());
    }
  }

  @Test
  public void testFormatDate() {
    ZonedDateTime zdt = ZonedDateTime.of(2025, 11, 4, 7, 0, 0, 0, testZone);
    assertEquals("2025-11-04", utils.formatDate(zdt, testZone));
  }

  @Test
  public void testFormatTime() {
    ZonedDateTime zdt = ZonedDateTime.of(2025, 11, 1, 10, 0, 0, 0, testZone);
    assertEquals("10:00", utils.formatTime(zdt, testZone));
  }

  @Test
  public void testFormatTimeWithPadding() {
    ZonedDateTime zdt = ZonedDateTime.of(2025, 11, 4, 7, 5, 0, 0, testZone);
    assertEquals("07:05", utils.formatTime(zdt, testZone));
  }

  @Test
  public void testBuildUpdatedEventSubject() throws Exception {
    String newSubject = "New Subject";
    CalendarEvent newEvent = utils.buildUpdatedEvent(baseEvent, "subject", newSubject, testZone);
    assertEquals(newSubject, newEvent.getSubject());
    assertEquals(baseEvent.getStart(), newEvent.getStart());
  }

  @Test
  public void testBuildUpdatedEventStart() throws Exception {
    String newStartStr = "2025-11-01T10:30";
    ZonedDateTime newStart = utils.parseDateTimeToZonedDateTime(newStartStr, testZone);
    CalendarEvent newEvent = utils.buildUpdatedEvent(baseEvent, "start", newStartStr, testZone);
    assertEquals(baseEvent.getSubject(), newEvent.getSubject());
    assertEquals(newStart, newEvent.getStart());
  }

  @Test
  public void testBuildUpdatedEventEnd() throws Exception {
    String newEndStr = "2025-11-01T11:30";
    ZonedDateTime newEnd = utils.parseDateTimeToZonedDateTime(newEndStr, testZone);
    CalendarEvent newEvent = utils.buildUpdatedEvent(baseEvent, "end", newEndStr, testZone);
    assertEquals(baseEvent.getSubject(), newEvent.getSubject());
    assertEquals(newEnd, newEvent.getEnd());
  }

  @Test
  public void testBuildUpdatedEventDescription() throws Exception {
    String newDesc = "New Description";
    CalendarEvent newEvent = utils.buildUpdatedEvent(baseEvent, "description", newDesc, testZone);
    assertEquals(newDesc, newEvent.getDescription());
  }

  @Test
  public void testBuildUpdatedEventLocation() throws Exception {
    String newLocStr = "Online";
    CalendarEvent newEvent = utils.buildUpdatedEvent(baseEvent, "location", newLocStr, testZone);
    assertEquals(EventLocation.ONLINE, newEvent.getLocation());
  }

  @Test
  public void testBuildUpdatedEventStatus() throws Exception {
    String newStatusStr = "private";
    CalendarEvent newEvent = utils.buildUpdatedEvent(baseEvent, "status", newStatusStr, testZone);
    assertEquals(EventStatus.PRIVATE, newEvent.getStatus());
  }

  @Test
  public void testBuildUpdatedEventUnknownProperty() {
    assertThrows(Exception.class, () ->
        utils.buildUpdatedEvent(baseEvent, "invalidProp", "someValue", testZone));
  }

  @Test
  public void testBuildUpdatedEventUnknownPropertyExceptionMessage() {
    try {
      utils.buildUpdatedEvent(baseEvent, "attendees", "user@example.com", testZone);
      fail("Exception was not thrown");
    } catch (Exception e) {
      assertEquals("Unknown property to edit: 'attendees'", e.getMessage());
    }
  }

  @Test
  public void testBuildUpdatedEventInvalidStartValue() {
    assertThrows(Exception.class, () ->
        utils.buildUpdatedEvent(baseEvent, "start", "not-a-date", testZone));
  }

  @Test
  public void testBuildUpdatedEventInvalidEndValue() {
    assertThrows(Exception.class, () ->
        utils.buildUpdatedEvent(baseEvent, "end", "not-a-date", testZone));
  }

  @Test
  public void testBuildUpdatedEventInvalidLocationValue() {
    assertThrows(IllegalArgumentException.class, () ->
        utils.buildUpdatedEvent(baseEvent, "location", "not-a-location", testZone));
  }

  @Test
  public void testBuildUpdatedEventInvalidStatusValue() {
    assertThrows(Exception.class, () ->
        utils.buildUpdatedEvent(baseEvent, "status", "not-a-status", testZone));
  }
}