package calendar.view;

import calendar.controller.Features;
import calendar.model.CalendarEvent;
import java.time.YearMonth;
import java.util.List;

/**
 * Interface for the GUI View of the Calendar Application.
 * Defines methods for the Controller to update the display.
 */
public interface CalendarGuiView {

  /**
   * Registers the features (callbacks) that this view can trigger.
   *
   * @param features The controller implementing the Features interface.
   */
  void addFeatures(Features features);

  /**
   * Updates the Month View with a list of events.
   *
   * @param events    The list of events for the currently visible month.
   * @param yearMonth The YearMonth being displayed.
   */
  void displayMonth(List<CalendarEvent> events, YearMonth yearMonth);

  /**
   * Updates the list of available calendars in the UI selection.
   *
   * @param calendarNames List of calendar names.
   * @param activeCalendar The name of the currently active calendar.
   */
  void updateCalendarList(List<String> calendarNames, String activeCalendar);

  /**
   * Displays an error message to the user.
   *
   * @param message The error text.
   */
  void displayError(String message);

  /**
   * Makes the GUI visible to the user.
   */
  void makeVisible();

  /**
   * Refreshes the visual components.
   */
  void refresh();
}