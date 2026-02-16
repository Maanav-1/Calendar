package calendar.controller;

import calendar.model.CalendarEvent;
import calendar.model.CalendarException;
import calendar.model.InterfaceCalendarManager;
import calendar.model.InterfaceCalendarModel;
import calendar.model.InterfaceCalendarModel.EditScope;
import calendar.model.RecurrenceRule;
import calendar.model.SeriesMaster;
import calendar.view.CalendarFrame;
import calendar.view.CalendarGuiView;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;

/**
 * Controller for the GUI version of the application.
 */
public class CalendarGuiController implements Features {

  private final InterfaceCalendarManager manager;
  private final CalendarGuiView view;
  private YearMonth currentMonth;

  /**
   * Constructs a new CalendarGuiController.
   *
   * @param manager manager the calendar manager responsible for business logic
   *               and model interactions
   * @param view the GUI view responsible for displaying the calendar and capturing user input
   */
  public CalendarGuiController(InterfaceCalendarManager manager, CalendarGuiView view) {
    this.manager = manager;
    this.view = view;
    this.currentMonth = YearMonth.now();

    view.addFeatures(this);


    refreshView();
  }

  private void refreshView() {
    try {
      InterfaceCalendarModel model = manager.getActiveCalendar();
      ZoneId zone = model.getTimeZone();


      if (view instanceof CalendarFrame) {
        ((CalendarFrame) view).setZoneId(zone);
      }


      LocalDate start = currentMonth.atDay(1);
      LocalDate end = currentMonth.atEndOfMonth();


      List<CalendarEvent> events = model.getEventsInRange(
          start.atStartOfDay(zone),
          end.plusDays(1).atStartOfDay(zone).minusNanos(1)
      );

      view.displayMonth(events, currentMonth);
      view.updateCalendarList(manager.getCalendarNames(), model.getName());
      view.refresh();

    } catch (CalendarException e) {
      view.displayError("Failed to refresh view: " + e.getMessage());
    }
  }

  @Override
  public void createEvent(CalendarEvent event) {
    try {
      manager.getActiveCalendar().addEvent(event);
      refreshView();
    } catch (CalendarException e) {
      view.displayError(e.getMessage());
    }
  }

  @Override
  public void createEventSeries(CalendarEvent template, RecurrenceRule rule) {
    try {
      SeriesMaster master = new SeriesMaster(template, rule);
      manager.getActiveCalendar().addEventSeries(master);
      refreshView();
    } catch (CalendarException e) {
      view.displayError(e.getMessage());
    }
  }

  @Override
  public void editEvent(CalendarEvent original, CalendarEvent updated, EditScope scope) {
    try {
      manager.getActiveCalendar().editEvent(original, updated, scope);
      refreshView();
    } catch (CalendarException e) {
      view.displayError(e.getMessage());
    }
  }

  @Override
  public void nextMonth() {
    currentMonth = currentMonth.plusMonths(1);
    refreshView();
  }

  @Override
  public void previousMonth() {
    currentMonth = currentMonth.minusMonths(1);
    refreshView();
  }

  @Override
  public void selectCalendar(String name) {
    try {
      manager.setActiveCalendar(name);
      refreshView();
    } catch (CalendarException e) {
      view.displayError(e.getMessage());
    }
  }

  @Override
  public void createCalendar(String name, ZoneId zoneId) {
    try {
      manager.createCalendar(name, zoneId);
      manager.setActiveCalendar(name);
      refreshView();
    } catch (CalendarException e) {
      view.displayError(e.getMessage());
    }
  }
}