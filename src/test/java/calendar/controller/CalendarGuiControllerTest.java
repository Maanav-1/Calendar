package calendar.controller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import calendar.model.CalendarEvent;
import calendar.model.CalendarException;
import calendar.model.CalendarManager;
import calendar.model.InterfaceCalendarModel;
import calendar.model.MockCalendarManager;
import calendar.model.MockCalendarModel;
import calendar.model.RecurrenceRule;
import calendar.view.CalendarFrame;
import calendar.view.MockCalendarGuiView;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Set;
import org.junit.Before;
import org.junit.Test;

/**
 * Class to test the GUI Controller which implements the Features interface.
 */
public class CalendarGuiControllerTest {
  private MockCalendarModel mockModel;
  private MockCalendarManager mockManager;
  private MockCalendarGuiView mockView;
  private CalendarGuiController controller;

  /**
   * Setting up the mocks and defaults for testing purpose.
   *
   * @throws Exception if there is an error while initializing the components.
   */
  @Before
  public void setup() throws Exception {
    ZoneId zone = ZoneId.systemDefault();
    mockModel = new MockCalendarModel("DefaultCalendar", zone);
    mockManager = new MockCalendarManager(mockModel);
    mockView = new MockCalendarGuiView();
    controller = new CalendarGuiController(mockManager, mockView);
  }

  @Test
  public void testConstructorUsesFeaturesWithInitialRefresh() throws Exception {
    assertNotNull(mockView.registeredFeatures);
    YearMonth now = YearMonth.now();
    assertEquals(now, mockView.lastDisplayedMonth);
    assertEquals(1, mockView.refreshCount);
  }

  @Test
  public void testNextMonthViewAndDisplay() {
    YearMonth initial = mockView.lastDisplayedMonth;
    mockView.registeredFeatures.nextMonth();
    YearMonth expected = initial.plusMonths(1);
    assertEquals(expected, mockView.lastDisplayedMonth);
  }

  @Test
  public void testPreviousMonthViewAndDisplay() {
    YearMonth initial = mockView.lastDisplayedMonth;
    mockView.registeredFeatures.previousMonth();
    YearMonth expected = initial.minusMonths(1);
    assertEquals(expected, mockView.lastDisplayedMonth);
  }

  @Test
  public void testSelectCalendarSetsActiveCalendar() throws Exception {
    String newName = "WorkCalendar";
    mockView.registeredFeatures.selectCalendar(newName);
    String log = mockManager.log.toString();
    assertTrue("Manager should receive setActiveCalendar call",
        log.contains("setActiveCalendar: " + newName));
  }

  @Test
  public void testCreateCalendarCreatesAndSetsActive() throws Exception {
    String newName = "Personal";
    ZoneId zone = ZoneId.systemDefault();
    mockView.registeredFeatures.createCalendar(newName, zone);
    String log = mockManager.log.toString();
    assertTrue("Manager should receive createCalendar call",
        log.contains("createCalendar: " + newName));
    assertTrue("Manager should receive setActiveCalendar call",
        log.contains("setActiveCalendar: " + newName));
  }

  @Test
  public void testCreateEventAddsEvent() throws Exception {
    ZoneId zone = ZoneId.systemDefault();
    ZonedDateTime start = ZonedDateTime.of(2025, 3, 15, 10, 0, 0, 0, zone);
    ZonedDateTime end = start.plusHours(1);
    CalendarEvent event =
        new CalendarEvent.CalendarEventBuilder("Test Event", start).withEnd(end).build();
    mockView.registeredFeatures.createEvent(event);
    String modelLog = mockModel.log.toString();
    assertTrue(modelLog.contains("addEvent: Test Event"));
    assertEquals(2, mockView.refreshCount);
  }

  @Test
  public void testEditEventEditsEvent() throws Exception {
    ZoneId zone = ZoneId.systemDefault();
    ZonedDateTime startOrig = ZonedDateTime.of(2025, 3, 20, 9, 0, 0, 0, zone);
    ZonedDateTime endOrig = startOrig.plusHours(1);
    CalendarEvent
        original =
        new CalendarEvent.CalendarEventBuilder("Orig Event", startOrig).withEnd(endOrig).build();

    ZonedDateTime startUpdated = ZonedDateTime.of(2025, 3, 20, 10, 0, 0, 0, zone);
    ZonedDateTime endUpdated = startUpdated.plusHours(1);
    CalendarEvent updated =
        new CalendarEvent.CalendarEventBuilder("Updated Event", startUpdated).withEnd(endUpdated)
            .build();

    mockView.registeredFeatures.editEvent(original, updated,
        InterfaceCalendarModel.EditScope.SINGLE_INSTANCE);
    String modelLog = mockModel.log.toString();
    assertTrue(modelLog.contains("editEvent: original Orig Event, updated Updated Event"));
    assertEquals(2, mockView.refreshCount);
  }

  @Test
  public void testCreateEventAddsEventAndRefresh() {
    try {
      ZonedDateTime start =
          ZonedDateTime.now().plusDays(1).withHour(9).withMinute(0).withSecond(0).withNano(0);
      ZonedDateTime end = start.plusHours(1);
      CalendarEvent event =
          new CalendarEvent.CalendarEventBuilder("Meeting", start).withEnd(end).build();
      controller.createEvent(event);
      String log = mockModel.log.toString();
      assertTrue(log.contains("addEvent"));
      YearMonth now = YearMonth.now();
      assertEquals(now, mockView.lastDisplayedMonth);
    } catch (Exception e) {
      fail(e.getMessage());
    }
  }

  @Test
  public void testRefreshViewUpdatesCalendar() {
    try {
      controller.nextMonth();
      assertNotNull(mockView.lastCalendarNames);
      assertNotNull(mockView.lastActiveCalendar);
    } catch (Exception e) {
      fail(e.getMessage());
    }
  }

  @Test
  public void testCreateEventWithDisplayError() {
    try {
      mockModel.setThrowExceptionOnNextCall(true);
      ZonedDateTime start =
          ZonedDateTime.now().plusDays(2).withHour(10).withMinute(0).withSecond(0).withNano(0);
      ZonedDateTime end = start.plusHours(1);
      CalendarEvent event =
          new CalendarEvent.CalendarEventBuilder("Conflict", start).withEnd(end).build();
      controller.createEvent(event);
      assertEquals("Mock conflict exception on addEvent.", mockView.lastErrorMessage);
    } catch (Exception e) {
      fail(e.getMessage());
    }
  }

  @Test
  public void testCreateEventSeriesAddsSeries() {
    try {
      ZonedDateTime start =
          ZonedDateTime.now().plusDays(3).withHour(14).withMinute(0).withSecond(0).withNano(0);
      ZonedDateTime end = start.plusHours(1);
      CalendarEvent template =
          new CalendarEvent.CalendarEventBuilder("Scrum", start).withEnd(end).build();
      RecurrenceRule rule =
          new RecurrenceRule.Builder(Set.of(DayOfWeek.MONDAY)).repeatsFor(2).build();
      controller.createEventSeries(template, rule);
      String log = mockModel.log.toString();
      assertTrue(log.contains("addEventSeries"));
    } catch (Exception e) {
      fail(e.getMessage());
    }
  }

  @Test
  public void testEditEventAndRefresh() {
    try {
      ZonedDateTime start =
          ZonedDateTime.now().plusDays(4).withHour(11).withMinute(0).withSecond(0).withNano(0);
      ZonedDateTime end = start.plusHours(1);
      CalendarEvent original =
          new CalendarEvent.CalendarEventBuilder("Original", start).withEnd(end).build();
      CalendarEvent updated =
          new CalendarEvent.CalendarEventBuilder("Updated", start).withEnd(end).build();
      controller.editEvent(original, updated,
          calendar.model.InterfaceCalendarModel.EditScope.SINGLE_INSTANCE);
      String log = mockModel.log.toString();
      assertTrue(log.contains("editEvent"));
    } catch (Exception e) {
      fail(e.getMessage());
    }
  }

  @Test
  public void testEditEventWithDisplayError() {
    try {
      mockModel.setThrowExceptionOnNextCall(true);
      ZonedDateTime start =
          ZonedDateTime.now().plusDays(5).withHour(15).withMinute(0).withSecond(0).withNano(0);
      ZonedDateTime end = start.plusHours(1);
      CalendarEvent original =
          new CalendarEvent.CalendarEventBuilder("Orig2", start).withEnd(end).build();
      CalendarEvent updated =
          new CalendarEvent.CalendarEventBuilder("Upd2", start).withEnd(end).build();
      controller.editEvent(original, updated,
          calendar.model.InterfaceCalendarModel.EditScope.ENTIRE_SERIES);
      assertEquals("Mock exception on editEvent.", mockView.lastErrorMessage);
    } catch (Exception e) {
      fail(e.getMessage());
    }
  }

  @Test
  public void testRefreshHandlesManager() {
    try {
      MockCalendarManager brokenManager = new MockCalendarManager(null);
      MockCalendarGuiView localView = new MockCalendarGuiView();
      new CalendarGuiController(brokenManager, localView);
      assertTrue(localView.lastErrorMessage.startsWith("Failed to refresh view:"));
    } catch (Exception e) {
      fail(e.getMessage());
    }
  }

  @Test
  public void testSelectCalendarForCalendarException() {
    mockManager.throwOnNonExistentCal = true;
    controller.selectCalendar("FakeFakeCal");
    assertNotNull(mockView.lastErrorMessage);
    assertTrue(mockView.lastErrorMessage.contains("cannot select"));
  }

  @Test
  public void testCreateCalendarDuplicateName() {
    try {
      ZoneId zone = ZoneId.systemDefault();
      controller.createCalendar("DefaultCalendar", zone);
    } catch (Exception e) {
      assertNotNull(mockView.lastErrorMessage);
      assertTrue(mockView.lastErrorMessage.contains("DefaultCalendar"));
      fail(e.getMessage());
    }
  }

  @Test
  public void testRefreshViewFunctioning() {
    try {
      int before = mockView.refreshCount;
      controller.nextMonth();
      assertTrue(mockView.refreshCount > before);
    } catch (Exception e) {
      fail(e.getMessage());
    }
  }

  @Test
  public void testRefreshViewFetchesEventsAndDisplaysMonth() {
    try {
      controller.nextMonth();
      assertNotNull(mockView.lastDisplayedEvents);
      assertNotNull(mockView.lastDisplayedMonth);
    } catch (Exception e) {
      fail(e.getMessage());
    }
  }

  @Test
  public void testEditEventDisplaysErrorForCalendarException() {
    try {
      ZonedDateTime start = ZonedDateTime.now(mockModel.getTimeZone());
      ZonedDateTime end = start.plusHours(1);

      CalendarEvent existing = new CalendarEvent.CalendarEventBuilder("Existing", start)
          .withEnd(end)
          .build();
      mockModel.addEvent(existing);

      CalendarEvent original = new CalendarEvent.CalendarEventBuilder("Original", start)
          .withEnd(end)
          .build();
      mockModel.addEvent(original);

      CalendarEvent updated = new CalendarEvent.CalendarEventBuilder("Existing", start)
          .withEnd(end)
          .build();

      controller.editEvent(original, updated, InterfaceCalendarModel.EditScope.SINGLE_INSTANCE);
    } catch (CalendarException e) {
      assertNotNull(mockView.lastErrorMessage);
      assertTrue(mockView.lastErrorMessage.contains("already exists"));
      assert true;
    } catch (Exception e) {
      assert false;
    }
  }


  @Test
  public void testCreateEventSeriesHandlesException() throws Exception {
    try {
      LocalDate templateDate = LocalDate.of(2025, 3, 10);
      ZonedDateTime start = templateDate.atTime(9, 0).atZone(ZoneId.systemDefault());
      ZonedDateTime end = start.plusHours(1);
      CalendarEvent template = new CalendarEvent.CalendarEventBuilder("Failing Series", start)
          .withEnd(end)
          .build();
      RecurrenceRule rule = new RecurrenceRule.Builder(Set.of(DayOfWeek.MONDAY))
          .repeatsFor(5)
          .build();
      mockModel.setThrowExceptionOnNextCall(true);
      mockView.registeredFeatures.createEventSeries(template, rule);
      assertEquals("Mock conflict exception on addEventSeries.", mockView.lastErrorMessage);
    } catch (Exception e) {
      fail("Unexpected exception: " + e.getMessage());
    }
  }

  @Test
  public void testSelectCalendarDisplaysErrorManager() {
    try {
      CalendarManager realManager = new CalendarManager();
      MockCalendarGuiView viewForRealManager = new MockCalendarGuiView();
      CalendarGuiController controllerWithRealManager =
          new CalendarGuiController(realManager, viewForRealManager);
      controllerWithRealManager.selectCalendar("NonExistentCal");
      String expected = "Calendar 'NonExistentCal' not found.";
      assertEquals(expected, viewForRealManager.lastErrorMessage);
    } catch (Exception e) {
      fail();
    }
  }

  @Test
  public void testCreateCalendarFailedCreate() {
    try {
      mockManager.throwOnDuplicateCal = true;
      String name = "DefaultCalendar";
      ZoneId zone = ZoneId.systemDefault();
      controller.createCalendar(name, zone);
      assertNotNull(mockView.lastErrorMessage);
      assertTrue(mockView.lastErrorMessage.contains(name));
    } catch (Exception e) {
      fail();
    }
  }

  @Test
  public void testCreateEventDuplicateInvalid() {
    try {
      ZonedDateTime start = ZonedDateTime.now(mockModel.getTimeZone());
      ZonedDateTime end = start.plusHours(1);

      CalendarEvent event = new CalendarEvent.CalendarEventBuilder("Test Event", start)
          .withEnd(end)
          .build();
      controller.createEvent(event);
      controller.createEvent(event);
    } catch (Exception e) {
      assertNotNull(mockView.lastErrorMessage);
      assertTrue(mockView.lastErrorMessage.contains("already exists"));
    }
  }

  @Test
  public void testCreateEventSeriesDisplaysErrorForConflictingSeries() {
    ZonedDateTime start = ZonedDateTime.now(mockModel.getTimeZone());
    ZonedDateTime end = start.plusHours(1);
    CalendarEvent template = new CalendarEvent.CalendarEventBuilder("Series Event", start)
        .withEnd(end)
        .build();
    RecurrenceRule rule = new RecurrenceRule.Builder(Set.of(DayOfWeek.MONDAY))
        .repeatsFor(5)
        .build();
    controller.createEventSeries(template, rule);
    try {
      controller.createEventSeries(template, rule);
    } catch (Exception e) {
      assertNotNull(mockView.lastErrorMessage);
      assertTrue(mockView.lastErrorMessage.contains("already exists"));
    }
  }

  @Test
  public void testEditEventDisplaysErrorWhenConflict() {
    ZonedDateTime start = ZonedDateTime.now(mockModel.getTimeZone());
    ZonedDateTime end = start.plusHours(1);

    CalendarEvent event1 =
        new CalendarEvent.CalendarEventBuilder("Event1", start).withEnd(end).build();
    CalendarEvent event2 =
        new CalendarEvent.CalendarEventBuilder("Event2", start).withEnd(end).build();

    controller.createEvent(event1);
    controller.createEvent(event2);
    CalendarEvent updated = new CalendarEvent.CalendarEventBuilder("Event2", start)
        .withEnd(end)
        .build();

    try {
      controller.editEvent(event1, updated, InterfaceCalendarModel.EditScope.SINGLE_INSTANCE);
    } catch (Exception e) {
      assertNotNull(mockView.lastErrorMessage);
      assertTrue(mockView.lastErrorMessage.contains("already exists"));
    }
  }

  @Test
  public void testSelectCalendarViewRefresh() throws CalendarException {
    mockManager.createCalendar("Work", ZoneId.systemDefault());
    controller.selectCalendar("Work");
    assertEquals(2, mockView.refreshCount);
  }

  @Test
  public void testCreateCalendarViewRefresh() {
    controller.createCalendar("NewCal", ZoneId.systemDefault());
    assertEquals(2, mockView.refreshCount);
  }

  @Test
  public void testCreateEventSeriesViewRefresh() {
    mockView.refreshCount = 0;
    mockView.lastErrorMessage = null;

    ZonedDateTime start = ZonedDateTime.now(mockModel.getTimeZone());
    ZonedDateTime end = start.plusHours(1);

    CalendarEvent template = new CalendarEvent.CalendarEventBuilder("Series Event", start)
        .withEnd(end)
        .build();

    RecurrenceRule rule = new RecurrenceRule.Builder(Set.of(DayOfWeek.MONDAY))
        .repeatsFor(3)
        .build();

    controller.createEventSeries(template, rule);
    assertEquals(1, mockView.refreshCount);
    assertNull(mockView.lastErrorMessage);
    assertEquals("DefaultCalendar", mockView.lastActiveCalendar);
    assertTrue(mockView.lastCalendarNames.contains("DefaultCalendar"));
  }
}