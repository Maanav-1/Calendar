package calendar.model;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Class to implement the InterfaceCalendarManager and contains operations pertaining to Calendar.
 */
public class CalendarManager implements InterfaceCalendarManager {

  private final Map<String, InterfaceCalendarModel> calendars;
  private InterfaceCalendarModel activeCalendar;

  /**
   * Constructor for CalendarManager. It initializes an empty Map of calendars and sets the active
   * calendar to null.
   */
  public CalendarManager() {
    this.calendars = new HashMap<>();
    this.activeCalendar = null;
  }

  @Override
  public void createCalendar(String name, ZoneId timeZone) throws CalendarException {
    if (calendars.containsKey(name)) {
      throw new CalendarException("A calendar with the name '" + name + "' already exists.");
    }
    if (name == null || name.trim().isEmpty()) {
      throw new CalendarException("Calendar name cannot be empty.");
    }
    if (timeZone == null) {
      throw new CalendarException("Timezone cannot be null.");
    }
    InterfaceCalendarModel newModel = new CalendarModel(name, timeZone);
    this.calendars.put(name, newModel);
  }

  @Override
  public void editCalendarName(String oldName, String newName) throws CalendarException {
    if (!calendars.containsKey(oldName)) {
      throw new CalendarException("Calendar '" + oldName + "' not found.");
    }
    if (calendars.containsKey(newName)) {
      throw new CalendarException("A calendar with the name '" + newName + "' already exists.");
    }
    if (newName == null || newName.trim().isEmpty()) {
      throw new CalendarException("New calendar name cannot be empty.");
    }
    InterfaceCalendarModel model = this.calendars.remove(oldName);
    model.setName(newName);
    this.calendars.put(newName, model);
    if (this.activeCalendar == model) {
      this.activeCalendar.setName(newName);
    }
  }

  @Override
  public void editCalendarTimeZone(String name, ZoneId newZone) throws CalendarException {
    InterfaceCalendarModel model = this.getCalendarByName(name);
    model.validateSeriesForNewTimezone(newZone);
    model.setTimeZone(newZone);
  }

  @Override
  public void setActiveCalendar(String name) throws CalendarException {
    this.activeCalendar = this.getCalendarByName(name);
  }

  @Override
  public InterfaceCalendarModel getActiveCalendar() throws CalendarException {
    if (this.activeCalendar == null) {
      throw new CalendarException("No calendar is in use. "
          + "Please use 'use calendar --name <calName>' first.");
    }
    return this.activeCalendar;
  }

  @Override
  public InterfaceCalendarModel getCalendarByName(String name) throws CalendarException {
    InterfaceCalendarModel model = this.calendars.get(name);
    if (model == null) {
      throw new CalendarException("Calendar '" + name + "' not found.");
    }
    return model;
  }

  @Override
  public List<String> getCalendarNames() {
    return new ArrayList<>(this.calendars.keySet());
  }

  @Override
  public List<String> copyEvent(CalendarEvent sourceEvent,
                                InterfaceCalendarModel targetCalendar,
                                ZonedDateTime newStartTime) throws CalendarException {
    ZoneId targetZone = targetCalendar.getTimeZone();

    ZonedDateTime newStart = newStartTime.withZoneSameInstant(targetZone);
    Duration duration = Duration.between(sourceEvent.getStart(), sourceEvent.getEnd());
    ZonedDateTime newEnd = newStart.plus(duration);

    CalendarEvent copiedEvent = sourceEvent.copy(newStart, newEnd);
    copiedEvent.setSeriesMasterId(null);
    targetCalendar.addEvent(copiedEvent);

    return new ArrayList<>();
  }

  @Override
  public List<String> copyEventsOnDate(LocalDate sourceDate,
                                       InterfaceCalendarModel targetCalendar,
                                       LocalDate targetDate) throws CalendarException {
    return copyEventsInRange(sourceDate, sourceDate, targetCalendar, targetDate);
  }

  @Override
  public List<String> copyEventsInRange(LocalDate sourceStartDate,
                                        LocalDate sourceEndDate,
                                        InterfaceCalendarModel targetCalendar,
                                        LocalDate targetStartDate) throws CalendarException {
    InterfaceCalendarModel sourceCalendar = this.getActiveCalendar();
    ZoneId sourceZone = sourceCalendar.getTimeZone();
    ZoneId targetZone = targetCalendar.getTimeZone();

    long daysToAdd = ChronoUnit.DAYS.between(sourceStartDate, targetStartDate);

    ZonedDateTime rangeStart = sourceStartDate.atStartOfDay(sourceZone);
    ZonedDateTime rangeEnd = sourceEndDate.plusDays(1).atStartOfDay(sourceZone).minusNanos(1);

    List<CalendarEvent> eventsInRange = sourceCalendar.getEventsInRange(rangeStart, rangeEnd);
    List<String> warnings = new ArrayList<>();

    Map<String, List<CalendarEvent>> seriesEventsMap = new HashMap<>();
    List<CalendarEvent> singleEvents = new ArrayList<>();

    for (CalendarEvent event : eventsInRange) {
      if (event.isRecurringEvent()) {
        seriesEventsMap.computeIfAbsent(event.getSeriesMasterId(), k -> new ArrayList<>())
            .add(event);
      } else {
        singleEvents.add(event);
      }
    }

    copySingleEventsWithOffset(singleEvents, targetCalendar, targetZone, daysToAdd, warnings);

    for (Map.Entry<String, List<CalendarEvent>> entry : seriesEventsMap.entrySet()) {
      String masterId = entry.getKey();
      List<CalendarEvent> seriesInstances = entry.getValue();

      if (seriesInstances.isEmpty()) {
        continue;
      }

      try {
        SeriesMaster originalMaster = sourceCalendar.getSeriesMasterById(masterId);
        RecurrenceRule originalRule = originalMaster.getRule();
        CalendarEvent firstEventInSeries = seriesInstances.get(0);

        LocalDate actualNewTemplateDate = targetStartDate;
        Set<DayOfWeek> validDays = originalRule.getDaysOfWeek();

        while (!validDays.contains(actualNewTemplateDate.getDayOfWeek())) {
          actualNewTemplateDate = actualNewTemplateDate.plusDays(1);
        }

        LocalTime templateTime = firstEventInSeries.getStart().withZoneSameInstant(targetZone)
            .toLocalTime();

        ZonedDateTime newTemplateStart = actualNewTemplateDate.atTime(templateTime)
            .atZone(targetZone);

        Duration duration = Duration.between(firstEventInSeries.getStart(),
            firstEventInSeries.getEnd());
        ZonedDateTime newTemplateEnd = newTemplateStart.plus(duration);

        CalendarEvent newTemplate = new CalendarEvent.CalendarEventBuilder(
            firstEventInSeries.getSubject(), newTemplateStart)
            .withEnd(newTemplateEnd)
            .withDescription(firstEventInSeries.getDescription())
            .withLocation(firstEventInSeries.getLocation())
            .withStatus(firstEventInSeries.getStatus())
            .build();

        RecurrenceRule newRule = new RecurrenceRule.Builder(originalRule.getDaysOfWeek())
            .repeatsFor(seriesInstances.size())
            .build();

        SeriesMaster newMaster = new SeriesMaster(newTemplate, newRule);
        targetCalendar.addEventSeries(newMaster);
      } catch (CalendarException e) {
        String subject = seriesInstances.get(0).getSubject();
        warnings.add("Could not copy series '" + subject + "': " + e.getMessage());
      }
    }
    return warnings;
  }

  private void copySingleEventsWithOffset(List<CalendarEvent> eventsToCopy,
                                          InterfaceCalendarModel targetCalendar,
                                          ZoneId targetZone, long daysToAdd,
                                          List<String> warnings) {
    for (CalendarEvent event : eventsToCopy) {
      ZonedDateTime newStart = event.getStart().plusDays(daysToAdd).withZoneSameInstant(targetZone);
      ZonedDateTime newEnd = event.getEnd().plusDays(daysToAdd).withZoneSameInstant(targetZone);

      CalendarEvent copiedEvent = event.copy(newStart, newEnd);
      copiedEvent.setSeriesMasterId(null);

      try {
        targetCalendar.addEvent(copiedEvent);
      } catch (CalendarException e) {
        warnings.add("Skipped event '" + copiedEvent.getSubject()
            + "' due to conflict: " + e.getMessage());
      }
    }
  }
}