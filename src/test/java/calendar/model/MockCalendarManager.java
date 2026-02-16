package calendar.model;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Mock implementation of InterfaceCalendarManager for testing controller flow and manager commands.
 * It records method calls and returns configurable mock models.
 */
public class MockCalendarManager implements InterfaceCalendarManager {

  public final StringBuilder log = new StringBuilder();
  private final InterfaceCalendarModel activeCalendar;
  public boolean throwOnNonExistentCal = false;
  public boolean throwOnDuplicateCal = false;
  private InterfaceCalendarModel targetCalendar;
  private List<String> warningsToReturn = new ArrayList<>();

  /**
   * Constructs a mock manager.
   *
   * @param activeCalendar The mock model to return as the active calendar.
   */
  public MockCalendarManager(InterfaceCalendarModel activeCalendar) {
    this.activeCalendar = activeCalendar;
  }

  /**
   * Sets the specific calendar to be returned by getCalendarByName.
   */
  public void setTargetCalendar(InterfaceCalendarModel targetCalendar) {
    this.targetCalendar = targetCalendar;
  }

  /**
   * Sets the warnings list to be returned by copy methods.
   */
  public void setWarningsToReturn(List<String> warnings) {
    this.warningsToReturn = warnings;
  }

  @Override
  public InterfaceCalendarModel getActiveCalendar() throws CalendarException {
    log.append("getActiveCalendar called.\n");
    if (activeCalendar == null) {
      throw new CalendarException("No active calendar found.");
    }
    return activeCalendar;
  }

  @Override
  public void setActiveCalendar(String name) throws CalendarException {
    if (throwOnNonExistentCal) {
      throw new CalendarException("cannot select");
    }
    log.append(String.format("setActiveCalendar: %s\n", name));
  }

  @Override
  public InterfaceCalendarModel getCalendarByName(String name) throws CalendarException {
    log.append(String.format("getCalendarByName: %s\n", name));
    if (targetCalendar == null) {
      if (activeCalendar.getName().equals(name)) {
        return activeCalendar;
      }
      throw new CalendarException("Mock calendar '" + name + "' not found.");
    }
    return targetCalendar;
  }

  @Override
  public void createCalendar(String name, ZoneId timeZone) throws CalendarException {
    if (throwOnDuplicateCal) {
      throw new CalendarException("Calendar '" + name + "' already exists.");
    }
    log.append(String.format("createCalendar: %s, TimeZone: %s\n", name, timeZone));
  }

  @Override
  public void editCalendarName(String originalName, String newName) throws CalendarException {
    log.append(String.format("editCalendarName: from %s to %s\n", originalName, newName));
  }

  @Override
  public void editCalendarTimeZone(String name, ZoneId newZone) throws CalendarException {
    log.append(String.format("editCalendarTimeZone: %s, New Zone: %s\n", name, newZone));
  }

  @Override
  public List<String> copyEvent(CalendarEvent sourceEvent, InterfaceCalendarModel targetCalendar,
                                ZonedDateTime targetStart) throws CalendarException {
    log.append(String.format("copyEvent: %s to %s at %s\n",
        sourceEvent.getSubject(), targetCalendar.getName(), targetStart));
    return warningsToReturn;
  }

  @Override
  public List<String> copyEventsOnDate(LocalDate sourceDate, InterfaceCalendarModel targetCalendar,
                                       LocalDate targetDate) throws CalendarException {
    log.append(String.format("copyEventsOnDate: %s to %s on %s\n",
        sourceDate, targetCalendar.getName(), targetDate));
    return warningsToReturn;
  }

  @Override
  public List<String> copyEventsInRange(LocalDate startDate, LocalDate endDate,
                                        InterfaceCalendarModel targetCalendar,
                                        LocalDate targetDate) throws CalendarException {
    log.append(String.format("copyEventsInRange: from %s to %s to %s on %s\n",
        startDate, endDate, targetCalendar.getName(), targetDate));
    return warningsToReturn;
  }

  @Override
  public List<String> getCalendarNames() {
    log.append("getCalendarNames called.\n");
    List<String> names = new ArrayList<>();
    if (activeCalendar != null) {
      names.add(activeCalendar.getName());
    }
    if (targetCalendar != null
        && (activeCalendar == null || !targetCalendar.getName().equals(activeCalendar.getName()))) {
      names.add(targetCalendar.getName());
    }
    return names;
  }
}