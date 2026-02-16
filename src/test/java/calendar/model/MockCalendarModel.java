package calendar.model;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Mock model for testing that logs actions.
 */
public class MockCalendarModel implements InterfaceCalendarModel {

  public final StringBuilder log = new StringBuilder();
  private ZoneId currentZoneId;
  private String currentName;
  private CalendarEvent nextEventToReturn;
  private SeriesMaster nextSeriesMasterToReturn;
  private List<CalendarEvent> eventsToReturn = new ArrayList<>();
  private boolean isBusyToReturn = false;
  private boolean throwExceptionOnNextCall = false;

  /**
   * Constructs a mock with a fixed name and timezone for reliable testing.
   *
   * @param fixedName     The calendar name to return.
   * @param fixedTimeZone The timezone to return.
   */
  public MockCalendarModel(String fixedName, ZoneId fixedTimeZone) {
    this.currentName = fixedName;
    this.currentZoneId = fixedTimeZone;
  }

  /**
   * Sets the specific event to be returned by getEventBySubjectAndStart / getUniqueEvent.
   */
  public void setNextEventToReturn(CalendarEvent event) {
    this.nextEventToReturn = event;
  }

  /**
   * Sets the specific SeriesMaster to be returned by getSeriesMasterById.
   */
  public void setNextSeriesMasterToReturn(SeriesMaster master) {
    this.nextSeriesMasterToReturn = master;
  }

  /**
   * Sets the list of events to be returned by getEventsOnDay / getEventsInRange / getAllEvents.
   */
  public void setEventsToReturn(List<CalendarEvent> events) {
    this.eventsToReturn = events;
  }

  /**
   * Sets the return value for isBusy().
   */
  public void setIsBusyToReturn(boolean value) {
    this.isBusyToReturn = value;
  }

  /**
   * Sets a flag to throw a generic CalendarException on the next relevant call.
   */
  public void setThrowExceptionOnNextCall(boolean value) {
    this.throwExceptionOnNextCall = value;
  }

  @Override
  public void addEvent(CalendarEvent event) throws CalendarException {
    log.append(String.format("addEvent: %s at %s\n", event.getSubject(), event.getStart()));
    if (throwExceptionOnNextCall) {
      throw new CalendarException("Mock conflict exception on addEvent.");
    }
  }

  @Override
  public void addEventSeries(SeriesMaster master) throws CalendarException {
    CalendarEvent template = master.getTemplateEvent();
    RecurrenceRule rule = master.getRule();
    log.append(String.format("addEventSeries: %s starting %s, rule: %s\n",
        template.getSubject(), template.getStart(), rule.toString()));
    if (throwExceptionOnNextCall) {
      throw new CalendarException("Mock conflict exception on addEventSeries.");
    }
  }

  @Override
  public void editEvent(CalendarEvent originalEvent, CalendarEvent updatedTemplate, EditScope scope)
      throws CalendarException {
    log.append(String.format("editEvent: original %s, updated %s, scope %s\n",
        originalEvent.getSubject(), updatedTemplate.getSubject(), scope));
    if (throwExceptionOnNextCall) {
      throw new CalendarException("Mock exception on editEvent.");
    }
  }

  @Override
  public CalendarEvent getUniqueEvent(String subject, ZonedDateTime start, ZonedDateTime end)
      throws CalendarException {
    log.append(String.format("getUniqueEvent: %s from %s to %s\n", subject, start, end));
    if (nextEventToReturn == null) {
      throw new CalendarException("Mock Unique Event not set.");
    }
    return nextEventToReturn;
  }

  @Override
  public List<CalendarEvent> getEventsInRange(ZonedDateTime start, ZonedDateTime end) {
    log.append(String.format("getEventsInRange: from %s to %s\n", start, end));
    return eventsToReturn;
  }

  @Override
  public List<CalendarEvent> getEventsOnDay(LocalDate date) {
    log.append(String.format("getEventsOnDay: %s\n", date));
    return eventsToReturn;
  }

  @Override
  public boolean isBusy(ZonedDateTime checkTime) {
    log.append(String.format("isBusy called for %s.\n", checkTime));
    return isBusyToReturn;
  }

  @Override
  public List<CalendarEvent> getAllEvents() {
    log.append("getAllEvents called.\n");
    return eventsToReturn;
  }

  @Override
  public CalendarEvent getEventBySubjectAndStart(String subject, ZonedDateTime start)
      throws CalendarException {
    log.append(String.format("getEventBySubjectAndStart: %s at %s\n", subject, start));
    if (nextEventToReturn == null) {
      throw new CalendarException("Mock Event not set for getEventBySubjectAndStart.");
    }
    return nextEventToReturn;
  }

  @Override
  public SeriesMaster getSeriesMasterById(String id) throws CalendarException {
    log.append(String.format("getSeriesMasterById: %s\n", id));
    if (nextSeriesMasterToReturn == null) {
      throw new CalendarException("Mock Series Master not set.");
    }
    return nextSeriesMasterToReturn;
  }

  @Override
  public void validateSeriesForNewTimezone(ZoneId newZoneId) throws CalendarException {
    log.append(String.format("validateSeriesForNewTimezone: %s\n", newZoneId));
    if (throwExceptionOnNextCall) {
      throw new CalendarException("Mock validation failure for new timezone.");
    }
  }

  @Override
  public String getName() {
    log.append("getName called.\n");
    return currentName;
  }

  @Override
  public void setName(String name) {
    log.append(String.format("setName: %s\n", name));
    this.currentName = name;
  }

  @Override
  public ZoneId getTimeZone() {
    log.append("getTimeZone called.\n");
    return currentZoneId;
  }

  @Override
  public void setTimeZone(ZoneId zoneId) {
    log.append(String.format("setTimeZone: %s\n", zoneId));
    this.currentZoneId = zoneId;
  }
}