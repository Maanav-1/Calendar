package calendar.model;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

/**
 * Interface that manages all calendars in the application.
 * This is the new main entry point for the Controller layer.
 */
public interface InterfaceCalendarManager {

  /**
   * Creates a new, empty calendar.
   *
   * @param name     The unique name for the calendar.
   * @param timeZone The timezone for the calendar.
   * @throws CalendarException if a calendar with that name already exists.
   */
  void createCalendar(String name, ZoneId timeZone) throws CalendarException;

  /**
   * Edits the name of an existing calendar.
   *
   * @param oldName The current unique name of the calendar.
   * @param newName The new unique name.
   * @throws CalendarException if the oldName is not found or the newName already exists.
   */
  void editCalendarName(String oldName, String newName) throws CalendarException;

  /**
   * Edits the timezone of an existing calendar.
   *
   * @param name     The name of the calendar to edit.
   * @param newZone  The new timezone.
   * @throws CalendarException if the calendar is not found.
   */
  void editCalendarTimeZone(String name, ZoneId newZone) throws CalendarException;

  /**
   * Sets a calendar as the currently active one for commands.
   *
   * @param name The name of the calendar to set as active.
   * @throws CalendarException if the calendar is not found.
   */
  void setActiveCalendar(String name) throws CalendarException;

  /**
   * Retrieves the currently active calendar.
   *
   * @return The active InterfaceCalendarModel.
   * @throws CalendarException if no calendar is currently active.
   */
  InterfaceCalendarModel getActiveCalendar() throws CalendarException;

  /**
   * Retrieves a calendar by its name.
   *
   * @param name The name of the calendar.
   * @return The corresponding InterfaceCalendarModel.
   * @throws CalendarException if the calendar is not found.
   */
  InterfaceCalendarModel getCalendarByName(String name) throws CalendarException;

  /**
   * Retrieves a list of names of all available calendars.
   *
   * @return A list of calendar names.
   */
  List<String> getCalendarNames();

  /**
   * Copies a single event to a target calendar at a new start time.
   *
   * @param sourceEvent    The event to copy.
   * @param targetCalendar The calendar to copy to.
   * @param newStartTime   The new start time in the target calendar's timezone.
   * @return A list of warnings (e.g., if the event spans midnight).
   * @throws CalendarException if the copied event conflicts in the target.
   */
  List<String> copyEvent(CalendarEvent sourceEvent,
                         InterfaceCalendarModel targetCalendar,
                         ZonedDateTime newStartTime) throws CalendarException;

  /**
   * Copies all events on a specific date to a target calendar, starting on a new date.
   * Preserves the absolute instant in time.
   *
   * @param sourceDate     The date to copy events from.
   * @param targetCalendar The calendar to copy to.
   * @param targetDate     The new date to place the events on.
   * @return A list of warnings.
   * @throws CalendarException if any copied event conflicts.
   */
  List<String> copyEventsOnDate(LocalDate sourceDate,
                                InterfaceCalendarModel targetCalendar,
                                LocalDate targetDate) throws CalendarException;

  /**
   * Copies all events in a date range to a target calendar, starting at a new date.
   *
   * @param sourceStartDate The start of the source range (inclusive).
   * @param sourceEndDate   The end of the source range (inclusive).
   * @param targetCalendar  The calendar to copy to.
   * @param targetStartDate The date for the start of the new interval.
   * @return A list of warnings.
   * @throws CalendarException if any copied event conflicts.
   */
  List<String> copyEventsInRange(LocalDate sourceStartDate,
                                 LocalDate sourceEndDate,
                                 InterfaceCalendarModel targetCalendar,
                                 LocalDate targetStartDate) throws CalendarException;
}