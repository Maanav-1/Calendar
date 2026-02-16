package calendar.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import calendar.model.InterfaceCalendarModel.EditScope;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import org.junit.Before;
import org.junit.Test;

/**
 * Class that contains tests for CalendarModel implementation.
 */
public class CalendarModelTest {
  private static final String TEST_CAL_NAME = "MyCal";
  private static final DateTimeFormatter ICAL_TEST_FORMATTER =
      DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss");
  private final ZoneId zoneId = ZoneId.of("America/New_York");
  private final ZoneId bostonZone = ZoneId.of("America/New_York");
  private final ZoneId indiaZone = ZoneId.of("Asia/Kolkata");
  private final String oldName = "OldCal2024";
  private final String newName = "NewCal2025";
  private InterfaceCalendarManager manager;
  private InterfaceCalendarModel model;

  /**
   * Setting up the model.
   */
  @Before
  public void setUp() throws CalendarException {
    manager = new CalendarManager();
    manager.createCalendar(TEST_CAL_NAME, zoneId);
    manager.setActiveCalendar(TEST_CAL_NAME);
    model = manager.getActiveCalendar();
  }

  /**
   * Private helper method to build a CalendarEvent object when its unique properties are passed as
   * an argument.
   *
   * @param subject String object containing the subject of the event
   * @param start   ZonedDateTime object representing the start of the event
   * @param end     ZonedDateTime object representing the end of the event
   * @return CalendarEvent object built form these properties
   */
  private CalendarEvent buildEvent(String subject, ZonedDateTime start, ZonedDateTime end) {
    return new CalendarEvent.CalendarEventBuilder(subject, start).withEnd(end).build();
  }

  private CalendarEvent createFullEvent() {
    ZonedDateTime originalStart = ZonedDateTime.of(2026, 1, 1, 9, 0, 0, 0, zoneId);
    ZonedDateTime originalEnd = originalStart.plusHours(2);

    return new CalendarEvent.CalendarEventBuilder("Thanksgiving Planner", originalStart)
        .withEnd(originalEnd)
        .withDescription("Meeting to plan the celebrations for thanksgiving.")
        .withLocation(EventLocation.ONLINE)
        .withStatus(EventStatus.PRIVATE)
        .withSeriesMasterId("S-66934")
        .build();
  }

  private CalendarEvent createMinimalEvent() {
    ZonedDateTime originalStart = ZonedDateTime.of(2026, 1, 1, 9, 0, 0, 0, zoneId);
    return new CalendarEvent.CalendarEventBuilder("Thanksgiving", originalStart).build();
  }

  /**
   * Helper to format ZonedDateTime consistently for assertion checks.
   */
  private String formatIcalTime(ZonedDateTime dateTime) {
    return ICAL_TEST_FORMATTER.format(dateTime);
  }

  @Test
  public void testAddEvent() throws CalendarException {
    ZonedDateTime start = ZonedDateTime.of(2025, 12, 1, 9, 30, 0, 0, zoneId);
    ZonedDateTime end = ZonedDateTime.of(2025, 12, 1, 10, 30, 0, 0, zoneId);
    String subject = "Office hours";

    CalendarEvent event = new CalendarEvent.CalendarEventBuilder(subject, start)
        .withEnd(end)
        .withLocation(EventLocation.ONLINE)
        .withStatus(EventStatus.PUBLIC)
        .build();

    try {
      model.addEvent(event);
    } catch (CalendarException e) {
      fail("Should not throw exception: " + e.getMessage());
    }

    CalendarEvent retrievedEvent = null;
    try {
      retrievedEvent = model.getUniqueEvent(subject, start, end);
    } catch (CalendarException e) {
      fail("Should not throw exception: " + e.getMessage());
    }

    assertEquals(subject, retrievedEvent.getSubject());
    assertEquals(start, retrievedEvent.getStart());
    assertEquals(end, retrievedEvent.getEnd());
    assertEquals(EventLocation.ONLINE, retrievedEvent.getLocation());
    assertEquals(EventStatus.PUBLIC, retrievedEvent.getStatus());
    assertFalse(retrievedEvent.isRecurringEvent());
  }

  @Test
  public void testCalendarEventBuilderwithDescription() {
    ZonedDateTime start = ZonedDateTime.of(2025, 12, 1, 10, 0, 0, 0, zoneId);

    CalendarEvent event1 = new CalendarEvent.CalendarEventBuilder("Podcast with IWC team", start)
        .withDescription("A special note")
        .build();
    assertEquals("A special note", event1.getDescription());

    CalendarEvent event2 = new CalendarEvent.CalendarEventBuilder("Podcast take 2", start)
        .withDescription(null)
        .build();
    assertEquals("", event2.getDescription());
  }

  @Test
  public void testCalendarEventBuilderwithLocation() {
    ZonedDateTime start = ZonedDateTime.of(2025, 12, 1, 11, 0, 0, 0, zoneId);
    CalendarEvent event1 = new CalendarEvent.CalendarEventBuilder("Taekwondo Class", start)
        .withLocation(EventLocation.PHYSICAL)
        .build();
    assertEquals(EventLocation.PHYSICAL, event1.getLocation());

    CalendarEvent event2 = new CalendarEvent.CalendarEventBuilder("Zoom breakout room", start)
        .withLocation(null)
        .build();
    assertEquals(EventLocation.ONLINE, event2.getLocation());
  }

  @Test
  public void testCalendarEventBuilderwithStatusNull() {
    ZonedDateTime start = ZonedDateTime.of(2025, 12, 10, 16, 0, 0, 0, zoneId);
    CalendarEvent event = new CalendarEvent.CalendarEventBuilder("Default Public", start)
        .withStatus(null)
        .build();

    assertEquals(EventStatus.PUBLIC, event.getStatus());
  }

  @Test
  public void testAddDuplicateEventConflict() throws CalendarException {
    ZonedDateTime start = ZonedDateTime.of(2025, 12, 15, 14, 0, 0, 0, zoneId);
    ZonedDateTime end = ZonedDateTime.of(2025, 12, 15, 15, 0, 0, 0, zoneId);
    String subject = "Guitar Classes";

    CalendarEvent event1 = new CalendarEvent.CalendarEventBuilder(subject, start)
        .withEnd(end)
        .withLocation(EventLocation.PHYSICAL)
        .build();

    model.addEvent(event1);

    CalendarEvent event2Duplicate = new CalendarEvent.CalendarEventBuilder(subject, start)
        .withEnd(end)
        .withLocation(EventLocation.PHYSICAL)
        .build();

    try {
      model.addEvent(event2Duplicate);
      fail("Should have thrown EventConflictException");
    } catch (EventConflictException e) {
      String expectedMsg = "Event conflict: An event with subject 'Guitar Classes' "
          + "from 2025-12-15T14:00-05:00[America/New_York] "
          + "to 2025-12-15T15:00-05:00[America/New_York] already exists.";
      assertEquals(expectedMsg, e.getMessage());
    }

    List<CalendarEvent> allEvents = model.getEventsInRange(start.minusDays(1), end.plusDays(1));
    assertEquals(1, allEvents.size());
  }

  @Test
  public void testValidCreateEvent() {
    ZonedDateTime start = ZonedDateTime.of(2025, 10, 27, 10, 0, 0, 0, zoneId);
    CalendarEvent event = new CalendarEvent.CalendarEventBuilder("CS5010", start).build();

    assertNotNull(event);
    assertEquals("CS5010", event.getSubject());
    assertEquals(start, event.getStart());
  }

  @Test
  public void testValidEventEnd() {
    ZonedDateTime start = ZonedDateTime.of(2025, 10, 27, 10, 0, 0, 0, zoneId);
    CalendarEvent event = new CalendarEvent.CalendarEventBuilder("Yoga class", start).build();

    assertTrue(event.getEnd().isAfter(event.getStart()));
  }

  @Test
  public void testInvalidEventEnd() {
    ZonedDateTime start = ZonedDateTime.of(2025, 10, 27, 10, 0, 0, 0, zoneId);
    ZonedDateTime end = ZonedDateTime.of(2025, 10, 27, 9, 30, 0, 0, zoneId);

    try {
      new CalendarEvent.CalendarEventBuilder("Meeting", start).withEnd(end).build();
      fail();
    } catch (IllegalArgumentException e) {
      assertEquals("End time must be after start time", e.getMessage());
    } catch (Exception e) {
      fail();
    }
  }

  @Test
  public void testIsRecurringEvent() {
    ZonedDateTime start = ZonedDateTime.of(2025, 10, 27, 10, 0, 0, 0, zoneId);
    CalendarEvent event =
        new CalendarEvent.CalendarEventBuilder("Catch-up!", start)
            .build();
    assertFalse(event.isRecurringEvent());
  }

  @Test
  public void testEventStatusWithNull() throws IllegalArgumentException {
    try {
      EventStatus.fromString(null);
      fail();
    } catch (IllegalArgumentException e) {
      assertEquals("Status cannot be null", e.getMessage());
    } catch (Exception e) {
      fail();
    }
  }

  @Test
  public void testValidEventStatus() {
    try {
      String stat1 = EventStatus.PUBLIC.toString();
      assertEquals("public", stat1);
      String stat2 = EventStatus.PRIVATE.toString();
      assertEquals("private", stat2);
    } catch (Exception e) {
      fail();
    }
  }

  @Test
  public void testEventLocationWithNull() throws IllegalArgumentException {
    try {
      EventLocation.fromString(null);
      fail();
    } catch (IllegalArgumentException e) {
      assertEquals("Location cannot be null", e.getMessage());
    } catch (Exception e) {
      fail();
    }
  }

  @Test
  public void testValidEventLocation() {
    try {
      String loc1 = EventLocation.ONLINE.toString();
      assertEquals("Online", loc1);
      String loc2 = EventLocation.PHYSICAL.toString();
      assertEquals("Physical", loc2);
    } catch (Exception e) {
      fail();
    }
  }

  @Test
  public void testAllDayEvent() {
    ZonedDateTime start = ZonedDateTime.of(2025, 10, 27, 8, 0, 0, 0, zoneId);

    CalendarEvent event =
        new CalendarEvent.CalendarEventBuilder("Vehicle Expo 2025", start).build();

    ZonedDateTime expectedEnd =
        start.withHour(8).withMinute(0).plusHours(9).withSecond(0).withNano(0);

    assertEquals(expectedEnd, event.getEnd());
    assertEquals("Vehicle Expo 2025", event.getSubject());
    assertEquals(start, event.getStart());
  }

  @Test
  public void testCalendarEventWithLocation() {
    ZonedDateTime start = ZonedDateTime.now(zoneId).plusHours(1);

    CalendarEvent eventOnline =
        new CalendarEvent.CalendarEventBuilder("Khoury Virtual Event", start)
            .withLocation(EventLocation.ONLINE)
            .build();

    CalendarEvent eventPhysical =
        new CalendarEvent.CalendarEventBuilder("CS5010 Richards Hall", start)
            .withLocation(EventLocation.PHYSICAL)
            .build();

    assertEquals(EventLocation.ONLINE, eventOnline.getLocation());
    assertEquals(EventLocation.PHYSICAL, eventPhysical.getLocation());
  }

  @Test
  public void testAddRecurringEventSeries() throws CalendarException {
    ZonedDateTime start = ZonedDateTime.of(2025, 10, 27, 10, 0, 0, 0, zoneId);
    ZonedDateTime end = start.plusHours(1);

    CalendarEvent templateEvent =
        new CalendarEvent.CalendarEventBuilder("Weekly Team review", start)
            .withEnd(end)
            .withDescription("Review to discuss weekly tasks for the team")
            .withLocation(EventLocation.PHYSICAL)
            .withStatus(EventStatus.PUBLIC)
            .build();

    RecurrenceRule rule = new RecurrenceRule.Builder(Set.of(DayOfWeek.MONDAY))
        .repeatsFor(5)
        .build();

    SeriesMaster master = new SeriesMaster(templateEvent, rule);
    model.addEventSeries(master);

    assertEquals(5, model.getAllEvents().size());
    List<CalendarEvent> eventsInRange =
        model.getEventsInRange(start.minusDays(1), start.plusWeeks(1).plusDays(1).minusNanos(1));
    assertEquals(2, eventsInRange.size());
  }

  @Test
  public void testEditSingleEvent() throws CalendarException {
    ZonedDateTime start = ZonedDateTime.of(2025, 10, 27, 10, 0, 0, 0, zoneId);
    ZonedDateTime end = start.plusHours(1);
    String subject = "Excursion!!";

    CalendarEvent event = new CalendarEvent.CalendarEventBuilder(subject, start)
        .withEnd(end)
        .withDescription("Salem")
        .withLocation(EventLocation.PHYSICAL)
        .withStatus(EventStatus.PUBLIC)
        .build();

    model.addEvent(event);

    CalendarEvent updatedTemplate = new CalendarEvent.CalendarEventBuilder(subject, start)
        .withEnd(end)
        .withDescription("New York")
        .withLocation(EventLocation.ONLINE)
        .withStatus(EventStatus.PRIVATE)
        .build();

    model.editEvent(event, updatedTemplate, EditScope.SINGLE_INSTANCE);

    CalendarEvent retrievedEvent = model.getUniqueEvent(subject, start, end);
    assertNotNull(retrievedEvent);
    assertEquals("New York", retrievedEvent.getDescription());
    assertEquals(EventLocation.ONLINE, retrievedEvent.getLocation());
    assertEquals(EventStatus.PRIVATE, retrievedEvent.getStatus());
    assertNull(retrievedEvent.getSeriesMasterId());
  }

  @Test
  public void testGetEventsInRange() throws CalendarException {
    ZonedDateTime start = ZonedDateTime.of(2025, 10, 27, 10, 0, 0, 0, zoneId);
    ZonedDateTime end = start.plusHours(1);
    String subject = "Aerobics";

    CalendarEvent event = new CalendarEvent.CalendarEventBuilder(subject, start)
        .withEnd(end)
        .withLocation(EventLocation.PHYSICAL)
        .withStatus(EventStatus.PUBLIC)
        .build();

    model.addEvent(event);

    List<CalendarEvent> eventsInRange =
        model.getEventsInRange(start.minusHours(1), start.plusHours(2));
    assertEquals(1, eventsInRange.size());
  }

  @Test
  public void testEditSeriesFrom() throws CalendarException {
    ZonedDateTime start = ZonedDateTime.of(2025, 10, 27, 10, 0, 0, 0, zoneId);
    ZonedDateTime end = start.plusHours(1);

    CalendarEvent templateEvent = new CalendarEvent.CalendarEventBuilder("Study Plan", start)
        .withEnd(end)
        .withDescription("Plan the studies and activities for the week")
        .withLocation(EventLocation.PHYSICAL)
        .withStatus(EventStatus.PUBLIC)
        .build();

    RecurrenceRule rule = new RecurrenceRule.Builder(Set.of(DayOfWeek.MONDAY))
        .repeatsFor(5)
        .build();

    SeriesMaster master = new SeriesMaster(templateEvent, rule);
    model.addEventSeries(master);

    CalendarEvent startingEvent = master.getSortedEvents().get(2);

    CalendarEvent updatedTemplateEvent =
        new CalendarEvent.CalendarEventBuilder("Library Study", startingEvent.getStart())
            .withEnd(startingEvent.getEnd())
            .withDescription("Planning study plus library visit")
            .withLocation(EventLocation.ONLINE)
            .withStatus(EventStatus.PRIVATE)
            .build();

    model.editEvent(startingEvent, updatedTemplateEvent, EditScope.ALL_FOLLOWING);

    List<CalendarEvent> allEvents =
        model.getEventsInRange(start.minusDays(1), start.plusWeeks(5));

    long updatedCount = allEvents.stream()
        .filter(e -> "Library Study".equals(e.getSubject()))
        .count();

    long originalCount = allEvents.stream()
        .filter(e -> "Study Plan".equals(e.getSubject()))
        .count();

    assertEquals(3, updatedCount);
    assertEquals(2, originalCount);
    assertEquals(5, allEvents.size());

    allEvents.stream()
        .filter(e -> "Library Study".equals(e.getSubject()))
        .forEach(e -> {
          assertEquals(EventLocation.ONLINE, e.getLocation());
          assertEquals(EventStatus.PRIVATE, e.getStatus());
          assertEquals("Planning study plus library visit", e.getDescription());
        });
  }

  @Test
  public void testNoEventsInRange() throws CalendarException {
    ZonedDateTime start = ZonedDateTime.of(2025, 11, 1, 10, 0, 0, 0, zoneId);
    List<CalendarEvent> eventsInRange = model.getEventsInRange(start.minusDays(1),
        start.plusDays(1));
    assertTrue(eventsInRange.isEmpty());
  }

  @Test
  public void testRemoveEventFromSeries() throws CalendarException {
    ZonedDateTime start = ZonedDateTime.of(2025, 10, 27, 10, 0, 0, 0, zoneId);
    ZonedDateTime end = start.plusHours(1);

    CalendarEvent templateEvent = new CalendarEvent.CalendarEventBuilder("Weekly Meeting", start)
        .withEnd(end)
        .withDescription("Weekly sync")
        .withLocation(EventLocation.PHYSICAL)
        .withStatus(EventStatus.PUBLIC)
        .build();

    RecurrenceRule rule = new RecurrenceRule.Builder(Set.of(DayOfWeek.MONDAY))
        .repeatsFor(5)
        .build();

    SeriesMaster master = new SeriesMaster(templateEvent, rule);
    model.addEventSeries(master);

    assertEquals(5, master.getEvents().size());
    CalendarEvent startingEvent = master.getSortedEvents().get(0);
    CalendarEvent updatedEvent =
        new CalendarEvent.CalendarEventBuilder("Updated Weekly Meeting", start)
            .withEnd(end)
            .withDescription("Updated description")
            .withLocation(EventLocation.PHYSICAL)
            .withStatus(EventStatus.PUBLIC)
            .build();

    model.editEvent(startingEvent, updatedEvent, EditScope.ENTIRE_SERIES);

    List<CalendarEvent> allEvents = model.getAllEvents();
    assertTrue(allEvents.stream().noneMatch(e -> "Weekly Meeting".equals(e.getSubject())));
    assertTrue(allEvents.stream().allMatch(e -> "Updated Weekly Meeting".equals(e.getSubject())));
    assertEquals(5, allEvents.size());
  }

  @Test
  public void testRecurringSeriesEditPartial() throws CalendarException {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, zoneId);
    ZonedDateTime end = start.plusHours(1);

    CalendarEvent templateEvent = new CalendarEvent.CalendarEventBuilder("First", start)
        .withEnd(end)
        .build();

    RecurrenceRule rule = new RecurrenceRule.Builder(Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY))
        .repeatsFor(6)
        .build();

    SeriesMaster master = new SeriesMaster(templateEvent, rule);
    model.addEventSeries(master);

    List<CalendarEvent> allEvents = model.getAllEvents();
    assertEquals(6, allEvents.size());

    ZonedDateTime may12Start = ZonedDateTime.of(2025, 5, 12, 10, 0, 0, 0, zoneId);
    CalendarEvent startingEvent = model.getEventBySubjectAndStart("First", may12Start);

    CalendarEvent updatedTemplate = new CalendarEvent.CalendarEventBuilder("Second", may12Start)
        .withEnd(may12Start.plusHours(1))
        .build();

    model.editEvent(startingEvent, updatedTemplate, EditScope.ALL_FOLLOWING);
    allEvents = model.getAllEvents();
    assertEquals(6, allEvents.size());
    assertEquals(2, allEvents.stream().filter(e -> e.getSubject().equals("First")).count());
    assertEquals(4, allEvents.stream().filter(e -> e.getSubject().equals("Second")).count());
    assertTrue(allEvents.stream()
        .filter(e -> e.getStart().isBefore(may12Start))
        .allMatch(e -> e.getSubject().equals("First")));
    assertTrue(allEvents.stream()
        .filter(e -> !e.getStart().isBefore(may12Start))
        .allMatch(e -> e.getSubject().equals("Second")));
  }

  @Test
  public void testEditSeriesAllEvents() throws CalendarException {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, zoneId);
    ZonedDateTime end = start.plusHours(1);

    CalendarEvent templateEvent = new CalendarEvent.CalendarEventBuilder("First", start)
        .withEnd(end)
        .build();

    RecurrenceRule rule = new RecurrenceRule.Builder(Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY))
        .repeatsFor(6)
        .build();

    SeriesMaster master = new SeriesMaster(templateEvent, rule);
    model.addEventSeries(master);

    CalendarEvent startingEvent = model.getEventBySubjectAndStart("First", start);

    CalendarEvent updatedTemplate = new CalendarEvent.CalendarEventBuilder("Third", start)
        .withEnd(end)
        .build();

    model.editEvent(startingEvent, updatedTemplate, EditScope.ENTIRE_SERIES);

    List<CalendarEvent> allEvents = model.getAllEvents();
    assertEquals(6, allEvents.size());
    assertTrue(allEvents.stream().allMatch(e -> e.getSubject().equals("Third")));
    assertEquals(0, allEvents.stream().filter(e -> e.getSubject().equals("First")).count());
  }

  @Test
  public void testEditSeriesTimeChangePartial() throws CalendarException {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, zoneId);
    ZonedDateTime end = start.plusHours(1);

    CalendarEvent templateEvent = new CalendarEvent.CalendarEventBuilder("First", start)
        .withEnd(end)
        .build();

    RecurrenceRule rule = new RecurrenceRule.Builder(Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY))
        .repeatsFor(6)
        .build();

    SeriesMaster master = new SeriesMaster(templateEvent, rule);
    model.addEventSeries(master);

    ZonedDateTime oldMay12Start = ZonedDateTime.of(2025, 5, 12, 10, 0, 0, 0, zoneId);
    CalendarEvent startingEvent = model.getEventBySubjectAndStart("First", oldMay12Start);

    ZonedDateTime newMay12Start = ZonedDateTime.of(2025, 5, 12, 10, 30, 0, 0, zoneId);
    CalendarEvent updatedTemplate = new CalendarEvent.CalendarEventBuilder("First", newMay12Start)
        .withEnd(newMay12Start.plusHours(1))
        .build();

    model.editEvent(startingEvent, updatedTemplate, EditScope.ALL_FOLLOWING);

    List<CalendarEvent> allEvents = model.getAllEvents();
    assertEquals(6, allEvents.size());

    assertEquals(2, allEvents.stream()
        .filter(e -> e.getStart().getHour() == 10
            && e.getStart().getMinute() == 0)
        .count());

    assertEquals(4, allEvents.stream()
        .filter(e -> e.getStart().getHour() == 10
            && e.getStart().getMinute() == 30)
        .count());
  }

  @Test
  public void testEditEventsFromStart() throws CalendarException {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, zoneId);
    ZonedDateTime end = start.plusHours(1);

    CalendarEvent templateEvent = new CalendarEvent.CalendarEventBuilder("First", start)
        .withEnd(end)
        .build();
    RecurrenceRule rule = new RecurrenceRule.Builder(Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY))
        .repeatsFor(6)
        .build();
    SeriesMaster master = new SeriesMaster(templateEvent, rule);
    model.addEventSeries(master);
    CalendarEvent startingEvent = model.getEventBySubjectAndStart("First", start);

    CalendarEvent updatedTemplate = new CalendarEvent.CalendarEventBuilder("Fourth", start)
        .withEnd(end)
        .build();

    model.editEvent(startingEvent, updatedTemplate, EditScope.ENTIRE_SERIES);

    List<CalendarEvent> allEvents = model.getAllEvents();
    assertEquals(6, allEvents.size());
    assertTrue(allEvents.stream().allMatch(e -> e.getSubject().equals("Fourth")));
  }

  @Test
  public void testEditSeriesFromMiddle() throws CalendarException {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, zoneId);
    ZonedDateTime end = start.plusHours(1);

    CalendarEvent templateEvent = new CalendarEvent.CalendarEventBuilder("First", start)
        .withEnd(end)
        .build();
    RecurrenceRule rule = new RecurrenceRule.Builder(Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY))
        .repeatsFor(6)
        .build();
    SeriesMaster master = new SeriesMaster(templateEvent, rule);
    model.addEventSeries(master);

    ZonedDateTime may12Start = ZonedDateTime.of(2025, 5, 12, 10, 0, 0, 0, zoneId);
    CalendarEvent startingEvent = model.getEventBySubjectAndStart("First", may12Start);

    CalendarEvent updatedTemplate = new CalendarEvent.CalendarEventBuilder("Fifth", may12Start)
        .withEnd(may12Start.plusHours(1))
        .build();

    model.editEvent(startingEvent, updatedTemplate, EditScope.ALL_FOLLOWING);

    List<CalendarEvent> allEvents = model.getAllEvents();
    assertEquals(6, allEvents.size());
    assertEquals(2, allEvents.stream().filter(e -> e.getSubject().equals("First")).count());
    assertEquals(4, allEvents.stream().filter(e -> e.getSubject().equals("Fifth")).count());
  }

  @Test
  public void testEditSeriesPartialEditNewSeries() throws CalendarException {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, zoneId);
    ZonedDateTime end = start.plusHours(1);

    CalendarEvent templateEvent = new CalendarEvent.CalendarEventBuilder("First", start)
        .withEnd(end)
        .build();
    RecurrenceRule rule = new RecurrenceRule.Builder(Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY))
        .repeatsFor(6)
        .build();
    model.addEventSeries(new SeriesMaster(templateEvent, rule));

    ZonedDateTime oldMay12Start = ZonedDateTime.of(2025, 5, 12, 10, 0, 0, 0, zoneId);
    CalendarEvent startingEvent4 = model.getEventBySubjectAndStart("First", oldMay12Start);

    ZonedDateTime newMay12Start = ZonedDateTime.of(2025, 5, 12, 10, 30, 0, 0, zoneId);
    CalendarEvent updatedTemplate4 = new CalendarEvent.CalendarEventBuilder("First", newMay12Start)
        .withEnd(newMay12Start.plusHours(1))
        .build();

    model.editEvent(startingEvent4, updatedTemplate4, EditScope.ALL_FOLLOWING);

    assertEquals(2, model.getAllEvents().stream()
        .filter(e -> e.getStart().getHour() == 10 && e.getStart().getMinute() == 0).count());
    assertEquals(4, model.getAllEvents().stream()
        .filter(e -> e.getStart().getHour() == 10 && e.getStart().getMinute() == 30).count());

    CalendarEvent startingEvent5 = model.getEventBySubjectAndStart("First", start);
    CalendarEvent updatedTemplate5 = new CalendarEvent.CalendarEventBuilder("Fourth", start)
        .withEnd(end)
        .build();

    model.editEvent(startingEvent5, updatedTemplate5, EditScope.ENTIRE_SERIES);

    List<CalendarEvent> allEvents = model.getAllEvents();
    assertEquals(6, allEvents.size());
    assertEquals(2, allEvents.stream().filter(e -> e.getSubject().equals("Fourth")).count());
    assertEquals(4, allEvents.stream().filter(e -> e.getSubject().equals("First")).count());
  }

  @Test
  public void testEditSeriesFromMiddle2() throws CalendarException {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, zoneId);
    CalendarEvent templateEvent = new CalendarEvent.CalendarEventBuilder("First", start)
        .withEnd(start.plusHours(1))
        .build();
    RecurrenceRule rule = new RecurrenceRule.Builder(Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY))
        .repeatsFor(6)
        .build();
    model.addEventSeries(new SeriesMaster(templateEvent, rule));

    ZonedDateTime may12Start = ZonedDateTime.of(2025, 5, 12, 10, 0, 0, 0, zoneId);
    CalendarEvent startingEvent = model.getEventBySubjectAndStart("First", may12Start);
    CalendarEvent updatedTemplate = new CalendarEvent.CalendarEventBuilder("Fifth", may12Start)
        .withEnd(may12Start.plusHours(1))
        .build();

    model.editEvent(startingEvent, updatedTemplate, EditScope.ALL_FOLLOWING);

    assertEquals(2, model.getAllEvents().stream().filter(e -> e.getSubject()
        .equals("First")).count());
    assertEquals(4, model.getAllEvents().stream().filter(e -> e.getSubject()
        .equals("Fifth")).count());
  }

  @Test
  public void testAddDuplicateEventConflictCoverage() throws CalendarException {
    ZonedDateTime start = ZonedDateTime.of(2025, 6, 10, 10, 0, 0, 0, zoneId);
    ZonedDateTime end = start.plusHours(1);
    String subject = "Meeting with TA";

    model.addEvent(buildEvent(subject, start, end));

    try {
      model.addEvent(buildEvent(subject, start, end));
      fail("Expected EventConflictException was not thrown.");
    } catch (EventConflictException e) {
      String expectedMsg = "Event conflict: An event with subject 'Meeting with TA' "
          + "from 2025-06-10T10:00-04:00[America/New_York] "
          + "to 2025-06-10T11:00-04:00[America/New_York] already exists.";
      assertEquals(expectedMsg, e.getMessage());
    }
  }

  @Test
  public void testRecurrenceRuleCorrectDaysOfWeek() throws CalendarException {
    ZonedDateTime start =
        ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, zoneId);
    ZonedDateTime end = start.plusHours(1);

    CalendarEvent templateEvent = new CalendarEvent.CalendarEventBuilder("MW Check-in", start)
        .withEnd(end)
        .build();
    Set<DayOfWeek> days = Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY);
    RecurrenceRule rule = new RecurrenceRule.Builder(days)
        .repeatsFor(4)
        .build();

    SeriesMaster master = new SeriesMaster(templateEvent, rule);
    model.addEventSeries(master);
    List<CalendarEvent> allEvents = model.getAllEvents();

    assertEquals(4, allEvents.size());
    for (CalendarEvent event : allEvents) {
      DayOfWeek actualDay = event.getStart().getDayOfWeek();
      assertTrue(days.contains(actualDay));
      LocalDate date = event.getStart().toLocalDate();
      if (actualDay == DayOfWeek.MONDAY) {
        assertTrue(
            date.isEqual(LocalDate.of(2025, 5, 5)) || date.isEqual(LocalDate.of(2025, 5, 12)));
      } else if (actualDay == DayOfWeek.WEDNESDAY) {
        assertTrue(
            date.isEqual(LocalDate.of(2025, 5, 7)) || date.isEqual(LocalDate.of(2025, 5, 14)));
      } else {
        fail("Generated event on wrong day: " + actualDay);
      }
    }
    ZonedDateTime tuesdayStart = ZonedDateTime.of(2025, 5, 6, 0, 0, 0, 0, zoneId);
    ZonedDateTime tuesdayEnd = tuesdayStart.plusDays(1);
    List<CalendarEvent> eventsOnTuesday = model.getEventsInRange(tuesdayStart, tuesdayEnd);
    assertTrue("Should be no events on Tuesday, May 6", eventsOnTuesday.isEmpty());
  }

  @Test
  public void testAddEventOverlapNoConflict() throws CalendarException {
    ZonedDateTime start = ZonedDateTime.of(2025, 6, 10, 10, 0, 0, 0, zoneId);
    ZonedDateTime end = start.plusHours(2);
    model.addEvent(buildEvent("PDP", start, end));
    model.addEvent(buildEvent("DBMS", start, end));
    assertEquals(2, model.getAllEvents().size());
  }

  @Test
  public void testUniqueEventNoMatch() {
    try {
      model.getUniqueEvent("Shopping",
          ZonedDateTime.of(2025, 6, 15, 12, 0, 0, 0, zoneId),
          ZonedDateTime.of(2025, 6, 15, 13, 0, 0, 0, zoneId));
      fail("Expected CalendarException was not thrown.");
    } catch (CalendarException e) {
      assertEquals("No event found with specified subject, start, and end.", e.getMessage());
    }
  }

  @Test
  public void testEventBySubjectAndStartMultipleMatch() throws CalendarException {
    ZonedDateTime start = ZonedDateTime.of(2025, 6, 20, 10, 0, 0, 0, zoneId);
    String subject = "Gym";
    model.addEvent(buildEvent(subject, start, start.plusHours(1)));
    model.addEvent(buildEvent(subject, start, start.plusHours(2)));

    try {
      model.getEventBySubjectAndStart(subject, start);
      fail("Expected CalendarException for multiple matches");
    } catch (CalendarException e) {
      assertEquals("Multiple events found. Cannot uniquely identify event.", e.getMessage());
    }
  }

  @Test
  public void testWithEndNullDefault() {
    ZonedDateTime start = ZonedDateTime.of(2025, 6, 25, 14, 30, 0, 0, zoneId);
    ZonedDateTime expectedEnd = ZonedDateTime.of(2025, 6, 25, 15, 30, 0, 0, zoneId);

    CalendarEvent event = new CalendarEvent.CalendarEventBuilder("DBMS", start)
        .withEnd(null)
        .build();
    assertEquals(expectedEnd, event.getEnd());
  }

  @Test
  public void testInvalidNullSubject() {
    ZonedDateTime validStart = ZonedDateTime.of(2025, 6, 18, 10, 0, 0, 0, zoneId);
    try {
      new CalendarEvent.CalendarEventBuilder(null, validStart);
      fail();
    } catch (IllegalArgumentException e) {
      assertEquals("Subject cannot be null or empty", e.getMessage());
    }
  }

  @Test
  public void testInvalidEmptySubject() {
    ZonedDateTime validStart = ZonedDateTime.of(2025, 6, 19, 10, 0, 0, 0, zoneId);
    try {
      new CalendarEvent.CalendarEventBuilder("  \t ", validStart);
      fail();
    } catch (IllegalArgumentException e) {
      assertEquals("Subject cannot be null or empty", e.getMessage());
    }
  }

  @Test
  public void testInvalidNullStart() {
    String validSubject = "Meet";
    try {
      new CalendarEvent.CalendarEventBuilder(validSubject, null);
      fail();
    } catch (IllegalArgumentException e) {
      assertEquals("Start date and time is required", e.getMessage());
    }
  }

  @Test
  public void testInvalidStartEqualsEnd() {
    ZonedDateTime time = ZonedDateTime.of(2025, 7, 1, 14, 0, 0, 0, zoneId);
    try {
      new CalendarEvent.CalendarEventBuilder("Same Time Test", time)
          .withEnd(time)
          .build();
      fail();
    } catch (IllegalArgumentException e) {
      assertEquals("End time must be after start time", e.getMessage());
    }
  }

  @Test
  public void testConstructorDefaultDuration() {
    ZonedDateTime start = ZonedDateTime.of(2025, 7, 2, 9, 0, 0, 0, zoneId);
    ZonedDateTime expectedEnd = ZonedDateTime.of(2025, 7, 2, 10, 0, 0, 0, zoneId);
    CalendarEvent event = new CalendarEvent.CalendarEventBuilder("Default Duration", start).build();
    assertEquals(expectedEnd, event.getEnd());
  }

  @Test
  public void testConstructorStartAtEight() {
    ZonedDateTime start = ZonedDateTime.of(2025, 7, 4, 8, 30, 0, 0, zoneId);
    ZonedDateTime expectedEnd = start.plusHours(1);
    CalendarEvent event = new CalendarEvent.CalendarEventBuilder("8:30 Start Test", start).build();
    assertEquals(expectedEnd, event.getEnd());
  }

  @Test
  public void testFromStringLocationSuccessfulParse() {
    assertEquals(EventLocation.ONLINE, EventLocation.fromString("Online"));
    assertEquals(EventLocation.PHYSICAL, EventLocation.fromString("Physical"));
  }

  @Test
  public void testFromStringLocationCaseInsensitive() {
    assertEquals(EventLocation.ONLINE, EventLocation.fromString("online"));
    assertEquals(EventLocation.PHYSICAL, EventLocation.fromString("physical"));
  }

  @Test
  public void testFromStringStatusSuccessfulParse() {
    assertEquals(EventStatus.PUBLIC, EventStatus.fromString("public"));
    assertEquals(EventStatus.PRIVATE, EventStatus.fromString("private"));
  }

  @Test
  public void testEditSeriesFromThrowsWhenSeriesMasterNotFound() throws CalendarException {
    ZonedDateTime start = ZonedDateTime.of(2026, 2, 1, 10, 0, 0, 0, zoneId);
    CalendarEvent nonSeriesEvent =
        new CalendarEvent.CalendarEventBuilder("Single Event", start).build();
    model.addEvent(nonSeriesEvent);

    CalendarEvent updatedTemplate =
        new CalendarEvent.CalendarEventBuilder("Updated", start).build();

    try {
      model.editEvent(nonSeriesEvent, updatedTemplate, EditScope.ALL_FOLLOWING);
    } catch (Exception e) {
      fail("Edit should downgrade to SINGLE_INSTANCE and succeed, but threw: " + e);
    }

    assertEquals(1, model.getAllEvents().size());
    assertEquals("Updated", model.getAllEvents().get(0).getSubject());
  }

  @Test
  public void testEditSeriesFromNoTimeChangeRerunsGeneration() throws CalendarException {
    ZonedDateTime start = ZonedDateTime.of(2026, 4, 1, 10, 0, 0, 0, zoneId);

    RecurrenceRule rule =
        new RecurrenceRule.Builder(Set.of(DayOfWeek.WEDNESDAY)).repeatsFor(5).build();
    CalendarEvent template =
        new CalendarEvent.CalendarEventBuilder("Original Series", start).build();
    SeriesMaster master = new SeriesMaster(template, rule);
    model.addEventSeries(master);

    CalendarEvent startingEvent = master.getSortedEvents().get(2);

    CalendarEvent updatedTemplate =
        new CalendarEvent.CalendarEventBuilder("Original Series", startingEvent.getStart())
            .withEnd(startingEvent.getEnd())
            .withDescription("Office Hours")
            .build();

    model.editEvent(startingEvent, updatedTemplate, EditScope.ALL_FOLLOWING);

    assertEquals(5, master.getEvents().size());
    CalendarEvent regeneratedEvent = master.getSortedEvents().get(2);
    assertEquals("Office Hours", regeneratedEvent.getDescription());
    assertEquals("", master.getSortedEvents().get(0).getDescription());
  }

  @Test
  public void testEditSeriesFromTimeChangeCreatesNewMaster() throws CalendarException {
    ZonedDateTime start = ZonedDateTime.of(2026, 5, 4, 10, 0, 0, 0, zoneId);
    RecurrenceRule rule =
        new RecurrenceRule.Builder(Set.of(DayOfWeek.MONDAY)).repeatsFor(5).build();
    CalendarEvent template =
        new CalendarEvent.CalendarEventBuilder("Series To Split", start).build();
    SeriesMaster originalMaster = new SeriesMaster(template, rule);
    model.addEventSeries(originalMaster);

    CalendarEvent startingEvent = originalMaster.getSortedEvents().get(2);

    ZonedDateTime newStart = startingEvent.getStart().withHour(11);
    CalendarEvent updatedTemplate =
        new CalendarEvent.CalendarEventBuilder("Series To Split", newStart)
            .withEnd(newStart.plusHours(1))
            .build();

    model.editEvent(startingEvent, updatedTemplate, EditScope.ALL_FOLLOWING);

    assertEquals(5, model.getAllEvents().size());
    assertEquals(2, originalMaster.getEvents().size());
  }

  @Test
  public void testGetEventsInRangeIncludesOverlappingEvents() throws CalendarException {
    ZonedDateTime rangeStart = ZonedDateTime.of(2025, 12, 1, 12, 0, 0, 0, zoneId);
    ZonedDateTime rangeEnd = ZonedDateTime.of(2025, 12, 1, 14, 0, 0, 0, zoneId);

    model.addEvent(buildEvent("Full", rangeStart.plusMinutes(1), rangeEnd.minusMinutes(1)));
    model.addEvent(buildEvent("Overlap Start", rangeStart.minusHours(1),
        rangeStart.plusMinutes(30)));
    model.addEvent(buildEvent("Overlap End", rangeEnd.minusMinutes(30), rangeEnd.plusHours(1)));
    model.addEvent(buildEvent("Contains", rangeStart.minusHours(1), rangeEnd.plusHours(1)));

    List<CalendarEvent> result = model.getEventsInRange(rangeStart, rangeEnd);
    assertEquals(4, result.size());
  }

  @Test
  public void testIsBusyReturnsFalseAtEndTime() throws CalendarException {
    ZonedDateTime start = ZonedDateTime.of(2025, 11, 16, 10, 0, 0, 0, zoneId);
    ZonedDateTime end = start.plusHours(1);
    model.addEvent(buildEvent("End Time Check", start, end));
    assertFalse(model.isBusy(end));
  }

  @Test
  public void testAddEventSeriesDateBasedTermination() throws CalendarException {
    ZonedDateTime start = ZonedDateTime.of(2025, 12, 1, 10, 0, 0, 0, zoneId);
    LocalDate endDate = LocalDate.of(2025, 12, 15);
    RecurrenceRule rule = new RecurrenceRule.Builder(Set.of(DayOfWeek.MONDAY))
        .repeatsUntil(endDate)
        .build();
    SeriesMaster master = new SeriesMaster(buildEvent("Date Series", start, start.plusHours(1)),
        rule);
    model.addEventSeries(master);

    List<CalendarEvent> events = master.getSortedEvents();
    assertEquals(3, events.size());
    assertEquals(endDate, events.get(2).getStart().toLocalDate());
  }

  @Test
  public void testGetUniqueEventSuccessfulUniqueMatch() throws CalendarException {
    ZonedDateTime start = ZonedDateTime.of(2025, 10, 29, 10, 0, 0, 0, zoneId);
    ZonedDateTime end = start.plusHours(1);
    String subject = "Target Event";
    CalendarEvent event = buildEvent(subject, start, end);
    model.addEvent(event);
    CalendarEvent result = model.getUniqueEvent(subject.toLowerCase(), start, end);
    assertEquals(event, result);
  }

  @Test
  public void testGetUniqueEventPartialMatchFailsStart() throws CalendarException {
    ZonedDateTime start = ZonedDateTime.of(2025, 10, 30, 9, 0, 0, 0, zoneId);
    ZonedDateTime end = start.plusHours(1);
    model.addEvent(buildEvent("Partial Match", start, end));
    try {
      model.getUniqueEvent("Partial Match", start.plusMinutes(1), end);
      fail();
    } catch (CalendarException e) {
      assertEquals("No event found with specified subject, start, and end.", e.getMessage());
    }
  }

  @Test
  public void testIsBusyReturnsFalseWhenNoMatchFound() throws CalendarException {
    ZonedDateTime start = ZonedDateTime.of(2025, 11, 21, 10, 0, 0, 0, zoneId);
    ZonedDateTime end = start.plusHours(1);
    model.addEvent(buildEvent("Control Event", start, end));
    assertFalse(model.isBusy(start.minusHours(1)));
    assertFalse(model.isBusy(end.plusHours(1)));
  }

  @Test
  public void testGetUniqueEventSubjectCaseInsensitiveMatch() throws CalendarException {
    ZonedDateTime start = ZonedDateTime.of(2025, 11, 1, 10, 0, 0, 0, zoneId);
    ZonedDateTime end = start.plusHours(1);
    String storedSubject = "Important Meeting";
    String lookupSubject = "important mEETing";
    CalendarEvent event = buildEvent(storedSubject, start, end);
    model.addEvent(event);
    CalendarEvent result = model.getUniqueEvent(lookupSubject, start, end);
    assertEquals(event, result);
  }

  @Test
  public void testGetUniqueEventPartialMatchFailsEnd() throws CalendarException {
    ZonedDateTime start = ZonedDateTime.of(2025, 11, 3, 11, 0, 0, 0, zoneId);
    ZonedDateTime end = start.plusHours(1);
    model.addEvent(buildEvent("End Time Failure", start, end));
    try {
      model.getUniqueEvent("End Time Failure", start, end.plusMinutes(1));
      fail();
    } catch (CalendarException e) {
      assertEquals("No event found with specified subject, start, and end.", e.getMessage());
    }
  }

  @Test
  public void testNullTemplateInSeries() throws IllegalArgumentException {
    RecurrenceRule rule = new RecurrenceRule.Builder(Set.of(java.time.DayOfWeek.MONDAY))
        .repeatsFor(1)
        .build();
    try {
      SeriesMaster series = new SeriesMaster(null, rule);
      fail();
    } catch (IllegalArgumentException e) {
      assert true;
    } catch (Exception e) {
      fail();
    }
  }

  @Test
  public void testNullRuleInSeries() throws IllegalArgumentException {
    ZonedDateTime start = ZonedDateTime.now(zoneId);
    CalendarEvent event = new CalendarEvent.CalendarEventBuilder("Test", start)
        .withEnd(start.plusHours(1))
        .build();
    try {
      SeriesMaster series = new SeriesMaster(event, null);
      fail();
    } catch (IllegalArgumentException e) {
      assertTrue(true);
    } catch (Exception e) {
      fail();
    }
  }

  @Test
  public void testRuleBuilderWithNullDays() throws IllegalArgumentException {
    try {
      new RecurrenceRule.Builder(null);
      fail();
    } catch (IllegalArgumentException e) {
      assertTrue(true);
    } catch (Exception e) {
      fail();
    }
  }

  @Test
  public void testRuleBuilderWithEmptyDays() throws IllegalArgumentException {
    try {
      new RecurrenceRule.Builder(Collections.emptySet());
      fail();
    } catch (IllegalArgumentException e) {
      assertTrue(true);
    } catch (Exception e) {
      fail();
    }
  }

  @Test
  public void testRecurrenceZero() throws IllegalArgumentException {
    Set<DayOfWeek> days = Set.of(DayOfWeek.MONDAY);
    RecurrenceRule.Builder ruleBuilder = new RecurrenceRule.Builder(days);
    try {
      ruleBuilder.repeatsFor(0);
      fail();
    } catch (IllegalArgumentException e) {
      assertTrue(true);
    } catch (Exception e) {
      fail();
    }
  }

  @Test
  public void testRecurrenceInvalid() throws IllegalArgumentException {
    Set<DayOfWeek> days = Set.of(DayOfWeek.MONDAY);
    RecurrenceRule.Builder ruleBuilder = new RecurrenceRule.Builder(days);
    try {
      ruleBuilder.repeatsFor(-2);
      fail();
    } catch (IllegalArgumentException e) {
      assertTrue(true);
    } catch (Exception e) {
      fail();
    }
  }

  @Test
  public void testRuleBuilderWithRuleConflict1() throws IllegalArgumentException {
    Set<DayOfWeek> days = Set.of(DayOfWeek.MONDAY);
    LocalDate endDate = LocalDate.of(2025, 12, 31);
    RecurrenceRule.Builder ruleBuilder = new RecurrenceRule.Builder(days);
    ruleBuilder.repeatsFor(3);
    try {
      ruleBuilder.repeatsUntil(endDate);
      fail();
    } catch (IllegalArgumentException e) {
      assertTrue(true);
    } catch (Exception e) {
      fail();
    }
  }

  @Test
  public void testRuleBuilderWithRuleConflict2() throws IllegalArgumentException {
    Set<DayOfWeek> days = Set.of(DayOfWeek.MONDAY);
    LocalDate endDate = LocalDate.of(2025, 12, 31);
    RecurrenceRule.Builder ruleBuilder = new RecurrenceRule.Builder(days);
    ruleBuilder.repeatsUntil(endDate);
    try {
      ruleBuilder.repeatsFor(3);
      fail();
    } catch (IllegalArgumentException e) {
      assertTrue(true);
    } catch (Exception e) {
      fail();
    }
  }

  @Test
  public void testRepeatsUntilNullArgument() throws IllegalArgumentException {
    Set<DayOfWeek> days = Set.of(DayOfWeek.MONDAY);
    RecurrenceRule.Builder ruleBuilder = new RecurrenceRule.Builder(days);
    try {
      ruleBuilder.repeatsUntil(null);
      fail();
    } catch (IllegalArgumentException e) {
      assertTrue(true);
    } catch (Exception e) {
      fail();
    }
  }

  @Test
  public void testRuleBuilderInvalidBuild() throws IllegalStateException {
    Set<DayOfWeek> days = Set.of(DayOfWeek.MONDAY);
    RecurrenceRule.Builder ruleBuilder = new RecurrenceRule.Builder(days);
    try {
      ruleBuilder.build();
      fail();
    } catch (IllegalStateException e) {
      assertTrue(true);
    } catch (Exception e) {
      fail();
    }
  }

  @Test
  public void testAddEventInvalidRecurringEvent() {
    ZonedDateTime start = ZonedDateTime.of(2025, 10, 27, 10, 0, 0, 0, zoneId);
    ZonedDateTime end = start.plusHours(1);

    CalendarEvent recurring = new CalendarEvent.CalendarEventBuilder("Learning Hour", start)
        .withEnd(end)
        .withSeriesMasterId("sr_62537")
        .build();
    try {
      model.addEvent(recurring);
      fail();
    } catch (IllegalArgumentException e) {
      assertEquals("Use addEventSeries for recurring events.", e.getMessage());
    } catch (Exception e) {
      fail();
    }
  }

  @Test
  public void testEditSingleInstanceConflictExistingEvent() {
    ZonedDateTime start = ZonedDateTime.of(2025, 10, 27, 10, 0, 0, 0, zoneId);
    ZonedDateTime end = start.plusHours(1);
    try {
      CalendarEvent existing = new CalendarEvent.CalendarEventBuilder("Gardening", start)
          .withEnd(end)
          .build();
      model.addEvent(existing);

      CalendarEvent original = new CalendarEvent.CalendarEventBuilder("Running", start.plusHours(2))
          .withEnd(end.plusHours(2))
          .build();
      model.addEvent(original);

      CalendarEvent template = new CalendarEvent.CalendarEventBuilder("Gardening", start)
          .withEnd(end)
          .build();

      model.editEvent(original, template, EditScope.SINGLE_INSTANCE);
      fail();
    } catch (CalendarException e) {
      assertTrue(e.getMessage().contains("already exists"));
    } catch (Exception e) {
      fail();
    }
  }

  @Test
  public void testEditEntireSeriesTimeChangeSplit() {
    try {
      ZonedDateTime originalStart = ZonedDateTime.of(2025, 10, 27, 10, 0, 0, 0, zoneId);
      ZonedDateTime originalEnd = originalStart.plusHours(1);

      CalendarEvent templateEvent = new CalendarEvent.CalendarEventBuilder("Movies", originalStart)
          .withEnd(originalEnd)
          .build();
      RecurrenceRule rule = new RecurrenceRule.Builder(Set.of(DayOfWeek.MONDAY))
          .repeatsFor(3)
          .build();
      SeriesMaster master = new SeriesMaster(templateEvent, rule);
      model.addEventSeries(master);

      CalendarEvent original = model.getAllEvents().get(0);
      ZonedDateTime newStart = originalStart.plusHours(1);
      CalendarEvent updatedTemplate = new CalendarEvent.CalendarEventBuilder("Movies", newStart)
          .withEnd(newStart.plusHours(1))
          .build();

      model.editEvent(original, updatedTemplate, EditScope.ENTIRE_SERIES);

      assertEquals(3, model.getAllEvents().size());
      assertTrue(model.getAllEvents().stream()
          .allMatch(e -> e.getStart().getHour() == 11));
    } catch (Exception e) {
      fail();
    }
  }

  @Test
  public void testEditEntireSeriesDifferentEndTime() {
    try {
      ZonedDateTime originalStart = ZonedDateTime.of(2025, 11, 3, 10, 0, 0, 0, zoneId);
      ZonedDateTime originalEnd = originalStart.plusHours(1);

      CalendarEvent templateEvent =
          new CalendarEvent.CalendarEventBuilder("Football", originalStart)
              .withEnd(originalEnd)
              .build();
      RecurrenceRule rule = new RecurrenceRule.Builder(Set.of(DayOfWeek.MONDAY))
          .repeatsFor(2)
          .build();
      SeriesMaster master = new SeriesMaster(templateEvent, rule);
      model.addEventSeries(master);

      CalendarEvent original = model.getAllEvents().get(0);
      ZonedDateTime newEnd = originalEnd.plusMinutes(30);
      CalendarEvent updatedTemplate =
          new CalendarEvent.CalendarEventBuilder("Football", originalStart)
              .withEnd(newEnd)
              .build();

      model.editEvent(original, updatedTemplate, EditScope.ENTIRE_SERIES);

      assertEquals(2, model.getAllEvents().size());
      assertTrue(model.getAllEvents().stream()
          .allMatch(e -> e.getEnd().getHour() == 11 && e.getEnd().getMinute() == 30));
    } catch (Exception e) {
      fail();
    }
  }

  @Test
  public void testEditFollowingDifferentEndTime() {
    try {
      ZonedDateTime start1 = ZonedDateTime.of(2025, 11, 3, 10, 0, 0, 0, zoneId);
      ZonedDateTime start2 = start1.plusWeeks(1);
      ZonedDateTime end1 = start1.plusHours(1);
      ZonedDateTime end2 = start2.plusHours(1);

      CalendarEvent templateEvent = new CalendarEvent.CalendarEventBuilder("Aerobics", start1)
          .withEnd(end1)
          .build();
      RecurrenceRule rule = new RecurrenceRule.Builder(Set.of(DayOfWeek.MONDAY))
          .repeatsFor(2)
          .build();
      SeriesMaster master = new SeriesMaster(templateEvent, rule);
      model.addEventSeries(master);

      CalendarEvent original = model.getAllEvents().get(1);
      ZonedDateTime newEnd = end2.plusMinutes(30);
      CalendarEvent updatedTemplate = new CalendarEvent.CalendarEventBuilder("Aerobics", start2)
          .withEnd(newEnd)
          .build();

      model.editEvent(original, updatedTemplate, EditScope.ALL_FOLLOWING);

      assertEquals(2, model.getAllEvents().size());
      assertTrue(model.getAllEvents().stream()
          .anyMatch(e -> e.getEnd().getMinute() == 0));
      assertTrue(model.getAllEvents().stream()
          .anyMatch(e -> e.getEnd().getMinute() == 30));
    } catch (Exception e) {
      fail();
    }
  }

  @Test
  public void testEditSingleInstanceInSeriesBreak() {
    try {
      ZonedDateTime start = ZonedDateTime.of(2025, 10, 27, 10, 0, 0, 0, zoneId);
      ZonedDateTime end = start.plusHours(1);

      CalendarEvent templateEvent = new CalendarEvent.CalendarEventBuilder("Weekly", start)
          .withEnd(end)
          .build();
      RecurrenceRule rule = new RecurrenceRule.Builder(Set.of(DayOfWeek.MONDAY))
          .repeatsFor(2)
          .build();
      SeriesMaster master = new SeriesMaster(templateEvent, rule);
      model.addEventSeries(master);

      CalendarEvent original = model.getAllEvents().get(0);
      CalendarEvent updated = new CalendarEvent.CalendarEventBuilder("Ad-hoc", start)
          .withEnd(end.plusMinutes(30))
          .build();

      model.editEvent(original, updated, EditScope.SINGLE_INSTANCE);

      assertFalse(master.getEvents().contains(original));
      assertEquals(1, master.getEvents().size());
      assertNull(updated.getSeriesMasterId());

      assertEquals(2, model.getAllEvents().size());
      assertFalse(model.getAllEvents().contains(original));
      assertTrue(model.getAllEvents().contains(updated));
    } catch (Exception e) {
      fail();
    }
  }

  @Test
  public void testRecurringDifferentDays() {
    try {
      ZonedDateTime start = ZonedDateTime.of(2025, 10, 27, 10, 0, 0, 0, zoneId);
      ZonedDateTime end = start.plusDays(1);
      CalendarEvent template = new CalendarEvent.CalendarEventBuilder("Overnight Assignment", start)
          .withEnd(end)
          .build();
      RecurrenceRule rule = new RecurrenceRule.Builder(Set.of(DayOfWeek.MONDAY))
          .repeatsFor(2)
          .build();
      SeriesMaster master = new SeriesMaster(template, rule);
      model.addEventSeries(master);
      fail();
    } catch (CalendarException e) {
      assertEquals(
          "Recurring events must start and end on the same day. In America/New_York, "
              + "this event would start on 2025-10-27 and end on 2025-10-28.",
          e.getMessage());
    } catch (Exception e) {
      fail();
    }
  }

  @Test
  public void testCopyFullEventAndUpdateTime() {
    CalendarEvent original = createFullEvent();
    ZonedDateTime newStart = original.getStart().plusDays(7).withHour(11);
    ZonedDateTime newEnd = newStart.plusHours(1);
    CalendarEvent copy = original.copy(newStart, newEnd);
    assertEquals(newStart, copy.getStart());
    assertEquals(newEnd, copy.getEnd());
    assertNotEquals(original.getStart(), copy.getStart());
    assertEquals(original.getSubject(), copy.getSubject());
    assertEquals(original.getDescription(), copy.getDescription());
    assertEquals(original.getLocation(), copy.getLocation());
    assertEquals(original.getStatus(), copy.getStatus());
    assertEquals(original.getSeriesMasterId(), copy.getSeriesMasterId());
    assertEquals(original.getStart().getZone(), copy.getStart().getZone());
  }

  @Test
  public void testCopyMinimalEventNullFields() {
    CalendarEvent original = createMinimalEvent();
    ZonedDateTime newStart = original.getStart().plusDays(10);
    ZonedDateTime newEnd = newStart.plusHours(1);
    CalendarEvent copy = original.copy(newStart, newEnd);
    assertEquals(newStart, copy.getStart());
    assertEquals(newEnd, copy.getEnd());
    assertEquals("Thanksgiving", copy.getSubject());
    assertEquals("", copy.getDescription());
    assertEquals(EventLocation.ONLINE, copy.getLocation());
    assertNull(copy.getSeriesMasterId());
  }

  @Test
  public void testValidateSeriesForNewTimezoneSuccess() {
    CalendarModel model = new CalendarModel("TestCalendar", bostonZone);

    ZonedDateTime start = ZonedDateTime.of(2026, 3, 9, 11, 0, 0, 0, bostonZone);
    ZonedDateTime end = start.plusHours(1);

    Set<DayOfWeek> validDays = Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY);

    RecurrenceRule rule = new RecurrenceRule.Builder(validDays)
        .repeatsFor(5)
        .build();

    CalendarEvent template = new CalendarEvent.CalendarEventBuilder("Khoury Webinar", start)
        .withEnd(end)
        .build();

    SeriesMaster master = new SeriesMaster(template, rule);

    try {
      model.addEventSeries(master);
    } catch (CalendarException e) {
      throw new RuntimeException("Test setup failed: " + e.getMessage());
    }
  }

  @Test
  public void testGetEventsOnDayRetrievesCorrectEvents() throws CalendarException {
    CalendarModel model = new CalendarModel("TestCalendar", bostonZone);
    LocalDate targetDate = LocalDate.of(2025, 12, 10);
    ZonedDateTime eventStart = ZonedDateTime.of(2025, 12, 10, 10, 0, 0, 0, bostonZone);
    ZonedDateTime eventEnd = eventStart.plusHours(1);
    CalendarEvent targetEvent = new CalendarEvent.CalendarEventBuilder("Meeting 1", eventStart)
        .withEnd(eventEnd)
        .build();
    model.addEvent(targetEvent);
    ZonedDateTime otherStart = ZonedDateTime.of(2025, 12, 11, 10, 0, 0, 0, bostonZone);
    CalendarEvent otherEvent = new CalendarEvent.CalendarEventBuilder("Meeting 2", otherStart)
        .build();
    model.addEvent(otherEvent);
    List<CalendarEvent> resultEvents = model.getEventsOnDay(targetDate);
    assertFalse(resultEvents.isEmpty());
    assertEquals(1, resultEvents.size());
    assertEquals("Meeting 1", resultEvents.get(0).getSubject());
  }

  @Test
  public void testGetSeriesMastersEmpty() {
    CalendarModel model = new CalendarModel("TestCalendar", bostonZone);
    List<SeriesMaster> masters = model.getSeriesMasters();
    assertTrue(masters.isEmpty());
    assertEquals(0, masters.size());
  }

  @Test
  public void testGetEventBySubjectAndStartThrowsWhenNotFound() {
    CalendarModel model = new CalendarModel("MyCal", bostonZone);

    String nonExistentSubject = "Casual Meeting";
    ZonedDateTime searchStart = ZonedDateTime.of(2025, 12, 15, 10, 0, 0, 0, bostonZone);

    try {
      model.getEventBySubjectAndStart(nonExistentSubject, searchStart);
      fail();
    } catch (CalendarException e) {
      assertTrue(e.getMessage().contains("No event found with specified subject and start time."));

    } catch (Exception e) {
      fail();
    }
  }

  @Test
  public void testGetSeriesMasterByIdThrowsWhenNotFound() {
    InterfaceCalendarModel model = new CalendarModel("TestCalendar", bostonZone);
    String nonExistentId = "non-existent-uuid-43256";
    try {
      model.getSeriesMasterById(nonExistentId);
      fail();
    } catch (CalendarException e) {
      assertTrue(e.getMessage().contains("SeriesMaster with ID " + nonExistentId + " not found."));
    } catch (Exception e) {
      fail();
    }
  }

  @Test
  public void testCreateCalendarThrowsWhenCalendarExists() {
    CalendarManager manager = new CalendarManager();
    String name = "TestCal";

    try {
      manager.createCalendar(name, bostonZone);
    } catch (CalendarException e) {
      fail();
    }

    try {
      manager.createCalendar(name, bostonZone);
      fail();
    } catch (CalendarException e) {
      assertTrue(e.getMessage().contains("already exists."));
    } catch (Exception e) {
      fail();
    }
  }

  @Test
  public void testCreateCalendarThrowsWhenNameIsEmpty() {
    CalendarManager manager = new CalendarManager();

    try {
      manager.createCalendar("", bostonZone);
      fail();
    } catch (CalendarException e) {
      assertTrue(e.getMessage().contains("Calendar name cannot be empty."));
    } catch (Exception e) {
      fail();
    }
  }

  @Test
  public void testCreateCalendarThrowsWhenTimeZoneIsNull() {
    CalendarManager manager = new CalendarManager();

    try {
      manager.createCalendar("ValidName", null);
      fail();
    } catch (CalendarException e) {
      assertTrue(e.getMessage().contains("Timezone cannot be null."));
    } catch (Exception e) {
      fail();
    }
  }

  @Test
  public void testGetActiveCalendarThrowsWhenNoneIsSet() {
    CalendarManager manager = new CalendarManager();
    try {
      assertNotNull(manager.getActiveCalendar());
    } catch (CalendarException e) {
      assertTrue(e.getMessage().contains("No calendar is in use."));
    } catch (Exception e) {
      fail();
    }
  }

  @Test
  public void testEditCalendarNameUpdatesActiveCalendarReferencePublicly() {
    CalendarManager manager = new CalendarManager();

    try {
      manager.createCalendar(oldName, bostonZone);
      manager.setActiveCalendar(oldName);
      InterfaceCalendarModel activeCalendarBefore = manager.getActiveCalendar();
      manager.editCalendarName(oldName, newName);
      InterfaceCalendarModel retrievedCalendarNewName = manager.getCalendarByName(newName);
      InterfaceCalendarModel activeCalendarAfter = manager.getActiveCalendar();
      assertEquals(activeCalendarBefore, activeCalendarAfter);
      assertEquals(newName, activeCalendarAfter.getName());
      assertEquals(activeCalendarBefore, retrievedCalendarNewName);
      try {
        manager.getCalendarByName(oldName);
        fail();
      } catch (CalendarException e) {
        assert true;
      }
    } catch (Exception e) {
      fail();
    }
  }

  @Test
  public void testEditCalendarNameThrowsWhenOldCalendarNotFound() {
    CalendarManager manager = new CalendarManager();
    String oldName = "MissingCal";
    String newName = "NewCal";

    try {
      manager.editCalendarName(oldName, newName);
      fail();
    } catch (CalendarException e) {
      assertTrue(e.getMessage().contains("Calendar '" + oldName + "' not found."));
    } catch (Exception e) {
      fail();
    }
  }

  @Test
  public void testEditCalendarNameThrowsWhenNewNameAlreadyExists() {
    CalendarManager manager = new CalendarManager();
    String oldName = "OriginalCal";
    String existingName = "ExistingCal";

    try {
      manager.createCalendar(oldName, bostonZone);
      manager.createCalendar(existingName, bostonZone);
    } catch (CalendarException e) {
      fail();
    }

    try {
      manager.editCalendarName(oldName, existingName);
      fail();
    } catch (CalendarException e) {
      assertTrue(e.getMessage()
          .contains("A calendar with the name '" + existingName + "' already exists."));
    } catch (Exception e) {
      fail();
    }
  }

  @Test
  public void testEditCalendarNameThrowsWhenNewNameIsEmpty() {
    CalendarManager manager = new CalendarManager();
    String oldName = "OriginalCal";
    String emptyName = "";

    try {
      manager.createCalendar(oldName, bostonZone);
    } catch (CalendarException e) {
      fail();
    }

    try {
      manager.editCalendarName(oldName, emptyName);
      fail();
    } catch (CalendarException e) {
      assertTrue(e.getMessage().contains("New calendar name cannot be empty."));
    } catch (Exception e) {
      fail();
    }

    try {
      manager.editCalendarName(oldName, null);
      fail();
    } catch (CalendarException e) {
      assertTrue(e.getMessage().contains("New calendar name cannot be empty."));
    } catch (Exception e) {
      fail();
    }
  }

  @Test
  public void testCopyEventCopiesAndAddsEvent() {
    CalendarManager manager = new CalendarManager();
    CalendarModel targetCalendar = new CalendarModel("TargetCal", indiaZone);

    ZonedDateTime sourceStart = ZonedDateTime.of(2026, 1, 15, 10, 0, 0, 0, bostonZone);
    ZonedDateTime sourceEnd = sourceStart.plusMinutes(90);
    CalendarEvent sourceEvent = new CalendarEvent.CalendarEventBuilder("Source Event", sourceStart)
        .withEnd(sourceEnd)
        .withSeriesMasterId("77563")
        .build();

    ZonedDateTime requestedNewStart = ZonedDateTime.of(2026, 1, 20, 14, 0, 0, 0, bostonZone);

    try {
      manager.copyEvent(sourceEvent, targetCalendar, requestedNewStart);
      CalendarEvent copied = targetCalendar.getEventBySubjectAndStart("Source Event",
          ZonedDateTime.of(2026, 1, 21, 0, 30, 0, 0, indiaZone));

      assertEquals(indiaZone, copied.getStart().getZone());
      assertEquals(0, copied.getStart().getHour());
      assertEquals(30, copied.getStart().getMinute());
      assertEquals(2, copied.getEnd().getHour());
      assertEquals(0, copied.getEnd().getMinute());
      assertNull(copied.getSeriesMasterId());

    } catch (CalendarException e) {
      fail();
    } catch (Exception e) {
      fail();
    }
  }

  @Test
  public void testEditCalendarTimeZoneSuccessUpdatesZone() {
    CalendarManager manager = new CalendarManager();

    try {
      manager.createCalendar(newName, bostonZone);

      CalendarModel model = (CalendarModel) manager.getCalendarByName(newName);
      ZonedDateTime start = ZonedDateTime.of(2026, 3, 9, 11, 0, 0, 0, bostonZone);
      ZonedDateTime end = start.plusHours(1);
      RecurrenceRule rule =
          new RecurrenceRule.Builder(Set.of(DayOfWeek.MONDAY)).repeatsFor(5).build();
      CalendarEvent template =
          new CalendarEvent.CalendarEventBuilder("Safe Event", start).withEnd(end).build();
      SeriesMaster master = new SeriesMaster(template, rule);
      model.addEventSeries(master);

      manager.editCalendarTimeZone(newName, indiaZone);

      assertEquals(indiaZone, model.getTimeZone());

    } catch (CalendarException e) {
      fail();
    } catch (Exception e) {
      fail();
    }
  }

  @Test
  public void testEditCalendarTimeZoneFailsAndDoesNotUpdateZone() {
    CalendarManager manager = new CalendarManager();

    try {
      manager.createCalendar(oldName, bostonZone);
      CalendarModel model = (CalendarModel) manager.getCalendarByName(oldName);

      ZonedDateTime start = ZonedDateTime.of(2026, 3, 9, 20, 0, 0, 0, bostonZone);
      ZonedDateTime end = start.plusHours(1);

      Set<DayOfWeek> failDayRule = Set.of(DayOfWeek.MONDAY);
      RecurrenceRule failureRule = new RecurrenceRule.Builder(failDayRule).repeatsFor(5).build();
      CalendarEvent template =
          new CalendarEvent.CalendarEventBuilder("Failing Event", start).withEnd(end).build();
      SeriesMaster master = new SeriesMaster(template, failureRule);
      model.addEventSeries(master);

      manager.editCalendarTimeZone(oldName, indiaZone);

      fail();

    } catch (CalendarException e) {
      try {
        InterfaceCalendarModel model = manager.getCalendarByName(oldName);
        assertEquals(bostonZone, model.getTimeZone());
      } catch (CalendarException ce) {
        fail();
      }

    } catch (Exception e) {
      fail();
    }
  }

  @Test
  public void testCopyEventsOnDateDelegatesCorrectly() {
    CalendarManager manager = new CalendarManager();
    LocalDate sourceDate = LocalDate.of(2026, 1, 10);
    LocalDate targetDate = LocalDate.of(2026, 1, 17);

    try {
      manager.createCalendar(oldName, bostonZone);
      manager.createCalendar(newName, indiaZone);
      manager.setActiveCalendar(oldName);

      CalendarModel targetCalendar = (CalendarModel) manager.getCalendarByName(newName);
      CalendarModel sourceCalendar = (CalendarModel) manager.getActiveCalendar();
      ZonedDateTime start = sourceDate.atStartOfDay(bostonZone).plusHours(10);
      CalendarEvent event = new CalendarEvent.CalendarEventBuilder("Daily Check", start).build();
      sourceCalendar.addEvent(event);

      manager.copyEventsOnDate(sourceDate, targetCalendar, targetDate);
      ZonedDateTime originalStart = sourceCalendar.getEventsOnDay(sourceDate).get(0).getStart();
      ZonedDateTime expectedZonedDateTime = originalStart.plusDays(7);
      ZonedDateTime expectedTargetStart = expectedZonedDateTime.withZoneSameInstant(indiaZone);
      CalendarEvent copiedEvent =
          targetCalendar.getEventBySubjectAndStart("Daily Check", expectedTargetStart);

      assertEquals("Daily Check", copiedEvent.getSubject());
      assertEquals(indiaZone, copiedEvent.getStart().getZone());
      assertEquals(20, copiedEvent.getStart().getHour());
      assertEquals(30, copiedEvent.getStart().getMinute());

    } catch (CalendarException e) {
      fail();
    }
  }

  @Test
  public void testCopyEventsInRangeCopiesSeriesSuccessfully() {
    CalendarManager manager = new CalendarManager();
    LocalDate sourceStartDate = LocalDate.of(2026, 1, 5);
    LocalDate targetStartDate = LocalDate.of(2026, 1, 12);

    try {
      manager.createCalendar(oldName, bostonZone);
      manager.createCalendar(newName, indiaZone);
      manager.setActiveCalendar(oldName);

      CalendarModel targetCalendar = (CalendarModel) manager.getCalendarByName(newName);
      CalendarModel sourceCalendar = (CalendarModel) manager.getActiveCalendar();

      ZonedDateTime templateStart =
          ZonedDateTime.of(sourceStartDate, LocalTime.of(9, 0), bostonZone);
      RecurrenceRule rule =
          new RecurrenceRule.Builder(Set.of(DayOfWeek.MONDAY)).repeatsFor(3).build();
      CalendarEvent template =
          new CalendarEvent.CalendarEventBuilder("Weekly Sync", templateStart).build();
      SeriesMaster master = new SeriesMaster(template, rule);
      sourceCalendar.addEventSeries(master);

      manager.copyEventsInRange(sourceStartDate, sourceStartDate, targetCalendar, targetStartDate);

      ZonedDateTime expectedNewTemplateStart =
          ZonedDateTime.of(targetStartDate, LocalTime.of(9, 0), bostonZone)
              .withZoneSameInstant(indiaZone);

      SeriesMaster newMaster = targetCalendar.getSeriesMasters().stream()
          .filter(m -> m.getTemplateEvent().getSubject().equals("Weekly Sync"))
          .findFirst().orElse(null);

      assertEquals("Weekly Sync", newMaster.getTemplateEvent().getSubject());
      assertEquals(expectedNewTemplateStart.toLocalTime(),
          newMaster.getTemplateEvent().getStart().toLocalTime());
      assertEquals(targetStartDate, newMaster.getTemplateEvent().getStart().toLocalDate());

    } catch (CalendarException e) {
      fail();
    }
  }

  @Test
  public void testAddEventSeriesThrowsForNoEvents() {
    ZoneId zone = ZoneId.of("America/New_York");
    CalendarModel model = new CalendarModel("TestCalendar", zone);

    LocalDate seriesStartDay = LocalDate.of(2026, 1, 10);
    LocalTime time = LocalTime.of(10, 0);
    ZonedDateTime templateStart = ZonedDateTime.of(seriesStartDay, time, zone);
    ZonedDateTime templateEnd = templateStart.plusHours(1);

    Set<DayOfWeek> mondayRule = Set.of(DayOfWeek.MONDAY);
    LocalDate seriesEndDate = LocalDate.of(2026, 1, 11);

    RecurrenceRule failingRule = new RecurrenceRule.Builder(mondayRule)
        .repeatsUntil(seriesEndDate)
        .build();

    CalendarEvent template = new CalendarEvent.CalendarEventBuilder("No Events", templateStart)
        .withEnd(templateEnd)
        .build();
    SeriesMaster master = new SeriesMaster(template, failingRule);

    try {
      model.addEventSeries(master);
      fail("Expected CalendarException to be thrown because no events were generated.");
    } catch (CalendarException e) {
      assertTrue(e.getMessage().contains("Event series creates no events"));
    } catch (Exception e) {
      fail("Caught wrong exception type: " + e.getClass().getSimpleName());
    }
  }

  @Test
  public void testGetCalendarNames() {
    CalendarManager manager = new CalendarManager();

    List<String> namesEmpty = manager.getCalendarNames();
    assertTrue(namesEmpty.isEmpty());
    try {
      manager.createCalendar("Work", ZoneId.systemDefault());
      manager.createCalendar("Personal", ZoneId.systemDefault());
      manager.createCalendar("Cal1", ZoneId.systemDefault());
    } catch (Exception e) {
      fail();
    }

    List<String> names = manager.getCalendarNames();
    assertEquals(3, names.size());
    assertTrue(names.contains("Work"));
    assertTrue(names.contains("Personal"));
    assertTrue(names.contains("Cal1"));
  }

  @Test
  public void testEditCalendarUpdatesActiveCalendar() throws Exception {
    CalendarManager manager = new CalendarManager();
    manager.createCalendar("Old_2025", ZoneId.systemDefault());
    manager.setActiveCalendar("Old_2025");

    manager.editCalendarName("Old_2025", "Welcome_2026");
    assertEquals("Welcome_2026", manager.getCalendarByName("Welcome_2026").getName());
    assertEquals("Welcome_2026", manager.getActiveCalendar().getName());
  }

  @Test
  public void testCopyEventModifiableList() throws Exception {
    CalendarManager manager = new CalendarManager();
    manager.createCalendar("Cal1", ZoneId.systemDefault());
    InterfaceCalendarModel model = manager.getCalendarByName("Cal1");

    ZonedDateTime now = ZonedDateTime.now();
    CalendarEvent e = new CalendarEvent.CalendarEventBuilder("E", now)
        .withEnd(now.plusHours(1)).build();
    model.addEvent(e);
    List<String> result = manager.copyEvent(e, model, now.plusDays(1));
    try {
      result.add("x");
    } catch (UnsupportedOperationException ex) {
      fail();
    }
  }

  @Test
  public void testCopyEventsOnDateModifiableList() throws Exception {
    CalendarManager manager = new CalendarManager();
    manager.createCalendar("Cal", ZoneId.systemDefault());
    InterfaceCalendarModel model = manager.getCalendarByName("Cal");
    manager.setActiveCalendar("Cal");

    ZonedDateTime now = ZonedDateTime.now();
    CalendarEvent event = new CalendarEvent.CalendarEventBuilder("Aerobics", now)
        .withEnd(now.plusHours(1)).build();
    model.addEvent(event);

    List<String> warnings =
        manager.copyEventsOnDate(now.toLocalDate(), model, now.toLocalDate().plusDays(1));

    try {
      warnings.add("x");
    } catch (UnsupportedOperationException ex) {
      fail();
    }
  }

  @Test
  public void testCopyEventsInRangeModifiableList() throws Exception {
    CalendarManager manager = new CalendarManager();
    manager.createCalendar("Cal", ZoneId.systemDefault());
    InterfaceCalendarModel model = manager.getCalendarByName("Cal");
    manager.setActiveCalendar("Cal");

    ZonedDateTime now = ZonedDateTime.now();
    CalendarEvent event = new CalendarEvent.CalendarEventBuilder("Zumba", now)
        .withEnd(now.plusHours(1)).build();
    model.addEvent(event);

    List<String> warnings =
        manager.copyEventsInRange(now.toLocalDate(), now.toLocalDate(), model, now.toLocalDate());

    try {
      warnings.add("x");
    } catch (UnsupportedOperationException ex) {
      fail();
    }
  }

  @Test
  public void testCopySingleEventClearsSeriesId() throws Exception {
    CalendarManager manager = new CalendarManager();
    manager.createCalendar("Cal", ZoneId.systemDefault());
    InterfaceCalendarModel model = manager.getCalendarByName("Cal");
    manager.setActiveCalendar("Cal");

    ZonedDateTime templateStart = ZonedDateTime.now()
        .with(DayOfWeek.MONDAY)
        .withHour(10).withMinute(0).withSecond(0).withNano(0);
    ZonedDateTime templateEnd = templateStart.plusHours(1);

    RecurrenceRule rule =
        new RecurrenceRule.Builder(Set.of(DayOfWeek.MONDAY)).repeatsFor(1).build();
    SeriesMaster master = new SeriesMaster(
        new CalendarEvent.CalendarEventBuilder("Basketball Practice", templateStart)
            .withEnd(templateEnd).build(),
        rule);

    model.addEventSeries(master);
    CalendarEvent instance = model.getEventsInRange(
        templateStart.minusDays(1),
        templateStart.plusDays(1)).get(0);
    ZonedDateTime newStart = templateStart.plusDays(10);

    manager.copyEvent(instance, model, newStart);
    List<CalendarEvent> afterCopy =
        model.getEventsInRange(newStart.minusHours(1), newStart.plusHours(2));

    assertEquals(1, afterCopy.size());
    CalendarEvent copied = afterCopy.get(0);
    assertNull(copied.getSeriesMasterId());
  }

  @Test
  public void testEditCalendarNameInactive() throws Exception {
    CalendarManager manager = new CalendarManager();
    manager.createCalendar("A", ZoneId.systemDefault());
    manager.createCalendar("B", ZoneId.systemDefault());
    manager.setActiveCalendar("A");

    manager.editCalendarName("B", "C");

    InterfaceCalendarModel active = manager.getActiveCalendar();
    assertEquals("A", active.getName());
    assertNotNull(manager.getCalendarByName("C"));
  }

  @Test
  public void testAddEventSeriesExistingEventConflict() throws Exception {
    ZonedDateTime templateStart = ZonedDateTime.of(2026, 3, 9, 9, 0, 0, 0, bostonZone);
    ZonedDateTime templateEnd = templateStart.plusHours(1);

    RecurrenceRule rule =
        new RecurrenceRule.Builder(Set.of(DayOfWeek.MONDAY)).repeatsFor(1).build();
    CalendarEvent template = new CalendarEvent.CalendarEventBuilder("Team Sync", templateStart)
        .withEnd(templateEnd).build();
    SeriesMaster master = new SeriesMaster(template, rule);

    CalendarEvent conflict = new CalendarEvent.CalendarEventBuilder("Team Sync", templateStart)
        .withEnd(templateEnd).build();
    model.addEvent(conflict);

    try {
      model.addEventSeries(master);
      fail();
    } catch (EventConflictException e) {
      assertTrue(e.getMessage().contains("Event conflict"));
    }
  }

  @Test
  public void testEditEvent4() throws Exception {
    ZonedDateTime templateStart = ZonedDateTime.of(2026, 3, 9, 9, 0, 0, 0, bostonZone);
    ZonedDateTime templateEnd = templateStart.plusHours(1);

    RecurrenceRule masterRule =
        new RecurrenceRule.Builder(Set.of(DayOfWeek.MONDAY)).repeatsFor(2).build();
    CalendarEvent masterTemplate = new CalendarEvent.CalendarEventBuilder("Class", templateStart)
        .withEnd(templateEnd).build();
    SeriesMaster master = new SeriesMaster(masterTemplate, masterRule);
    model.addEventSeries(master);

    CalendarEvent origInstance = master.getEvents().get(0);

    ZonedDateTime badTemplateStart = templateStart.plusDays(1);
    CalendarEvent badTemplate = new CalendarEvent.CalendarEventBuilder("Class", badTemplateStart)
        .withEnd(badTemplateStart.plusHours(1)).build();

    try {
      model.editEvent(origInstance, badTemplate, InterfaceCalendarModel.EditScope.ENTIRE_SERIES);
      fail();
    } catch (CalendarException e) {
      assertTrue(e.getMessage().toLowerCase().contains("drift")
          || e.getMessage().toLowerCase().contains("day"));
    }
  }

  @Test
  public void testEditSingleInstance4() throws Exception {
    ZonedDateTime templateStart = ZonedDateTime.of(2026, 3, 9, 9, 0, 0, 0, bostonZone);
    ZonedDateTime templateEnd = templateStart.plusHours(1);

    RecurrenceRule rule =
        new RecurrenceRule.Builder(Set.of(DayOfWeek.MONDAY)).repeatsFor(1).build();
    CalendarEvent template = new CalendarEvent.CalendarEventBuilder("Practice", templateStart)
        .withEnd(templateEnd).build();
    SeriesMaster master = new SeriesMaster(template, rule);
    model.addEventSeries(master);

    CalendarEvent original = master.getEvents().get(0);
    CalendarEvent updated =
        new CalendarEvent.CalendarEventBuilder("Practice - Edited", original.getStart())
            .withEnd(original.getEnd()).build();

    model.editEvent(original, updated, InterfaceCalendarModel.EditScope.SINGLE_INSTANCE);

    List<CalendarEvent> all = model.getAllEvents();
    assertEquals(1, all.size());
    CalendarEvent stored = all.get(0);
    assertFalse(stored.isRecurringEvent());
    assertNull(stored.getSeriesMasterId());
  }

  @Test
  public void testModifyPropertiesConflictWithExistingEvent() throws Exception {
    ZonedDateTime templateStart = ZonedDateTime.of(2026, 3, 9, 9, 0, 0, 0, bostonZone);
    ZonedDateTime templateEnd = templateStart.plusHours(1);

    RecurrenceRule rule =
        new RecurrenceRule.Builder(Set.of(DayOfWeek.MONDAY)).repeatsFor(2).build();
    CalendarEvent masterTemplate = new CalendarEvent.CalendarEventBuilder("Morning", templateStart)
        .withEnd(templateEnd).build();
    SeriesMaster master = new SeriesMaster(masterTemplate, rule);
    model.addEventSeries(master);

    List<CalendarEvent> seriesEvents = master.getEvents();
    CalendarEvent first = seriesEvents.get(0);
    CalendarEvent second = seriesEvents.get(1);

    CalendarEvent externalConflict =
        new CalendarEvent.CalendarEventBuilder("NewSubject", second.getStart())
            .withEnd(second.getEnd()).build();
    model.addEvent(externalConflict);

    CalendarEvent propTemplate =
        new CalendarEvent.CalendarEventBuilder("NewSubject", first.getStart())
            .withEnd(first.getEnd()).build();

    try {
      model.editEvent(first, propTemplate, InterfaceCalendarModel.EditScope.ENTIRE_SERIES);
      fail();
    } catch (EventConflictException e) {
      assertTrue(e.getMessage().toLowerCase().contains("conflict"));
    }
  }
}