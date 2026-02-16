package calendar.view;

import calendar.controller.Features;
import calendar.model.CalendarEvent;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/**
 * A mock GUI view for testing CalendarGuiController.
 * Records all interactions for assertion in unit tests.
 */
public class MockCalendarGuiView implements CalendarGuiView {

  public Features registeredFeatures;
  public List<CalendarEvent> lastDisplayedEvents = new ArrayList<>();
  public YearMonth lastDisplayedMonth;
  public List<String> lastCalendarNames = new ArrayList<>();
  public String lastActiveCalendar;
  public String lastErrorMessage;
  public boolean visible = false;
  public int refreshCount = 0;

  @Override
  public void addFeatures(Features features) {
    this.registeredFeatures = features;
  }

  @Override
  public void displayMonth(List<CalendarEvent> events, YearMonth yearMonth) {
    this.lastDisplayedEvents = new ArrayList<>(events);
    this.lastDisplayedMonth = yearMonth;
  }

  @Override
  public void updateCalendarList(List<String> calendarNames, String activeCalendar) {
    this.lastCalendarNames = new ArrayList<>(calendarNames);
    this.lastActiveCalendar = activeCalendar;
  }

  @Override
  public void displayError(String message) {
    this.lastErrorMessage = message;
  }

  @Override
  public void makeVisible() {
    this.visible = true;
  }

  @Override
  public void refresh() {
    this.refreshCount++;
  }
}