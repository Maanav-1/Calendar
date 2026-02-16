package calendar.controller;

import calendar.model.CalendarEvent;
import calendar.model.InterfaceCalendarModel.EditScope;
import calendar.model.RecurrenceRule;
import java.time.ZoneId;

/**
 * Interface defining the high-level user actions available in the GUI.
 * The View calls these methods to trigger application logic.
 */
public interface Features {

  /**
   * Request to create a single event.
   *
   * @param event The event object constructed from user input.
   */
  void createEvent(CalendarEvent event);

  /**
   * Request to create a recurring series.
   *
   * @param template The template event.
   * @param rule The recurrence rule.
   */
  void createEventSeries(CalendarEvent template, RecurrenceRule rule);

  /**
   * Request to edit an existing event.
   *
   * @param original The original event.
   * @param updated The new version.
   * @param scope The scope of the edit.
   */
  void editEvent(CalendarEvent original, CalendarEvent updated, EditScope scope);

  /**
   * Move the view to the next month.
   */
  void nextMonth();

  /**
   * Move the view to the previous month.
   */
  void previousMonth();

  /**
   * Switch the active calendar.
   *
   * @param name The name of the calendar to switch to.
   */
  void selectCalendar(String name);

  /**
   * Create a new calendar.
   *
   * @param name Name of the calendar.
   * @param zoneId Timezone.
   */
  void createCalendar(String name, ZoneId zoneId);
}