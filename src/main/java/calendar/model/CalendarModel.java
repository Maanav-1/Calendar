package calendar.model;

import static calendar.model.InterfaceCalendarModel.EditScope.ALL_FOLLOWING;
import static calendar.model.InterfaceCalendarModel.EditScope.ENTIRE_SERIES;
import static calendar.model.InterfaceCalendarModel.EditScope.SINGLE_INSTANCE;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Class that implements the InterfaceCalendarModel and defines the methods to handle operations
 * on calendar events.
 */
public class CalendarModel implements InterfaceCalendarModel {

  private final List<CalendarEvent> events;
  private final Map<String, SeriesMaster> seriesMasters;
  private String name;
  private ZoneId timeZone;

  /**
   * Constructor that takes the name and timezone of calendar as arguments to initialize the
   * model object with those and assigns empty list for events and map for series master
   * respectively.
   *
   * @param name     Name of calendar
   * @param timeZone time zone of calendar
   */
  public CalendarModel(String name, ZoneId timeZone) {
    this.events = new ArrayList<>();
    this.seriesMasters = new HashMap<>();
    this.name = name;
    this.timeZone = timeZone;
  }

  @Override
  public void addEvent(CalendarEvent event) throws CalendarException, IllegalArgumentException {
    if (event.isRecurringEvent()) {
      throw new IllegalArgumentException("Use addEventSeries for recurring events.");
    }
    checkUniqueness(event, List.of());
    this.events.add(event);
  }

  @Override
  public void addEventSeries(SeriesMaster master) throws CalendarException {

    validateSeriesTemplate(master.getTemplateEvent(), master.getRule(), this.timeZone, false);

    List<CalendarEvent> instances = generateSeriesInstances(master);

    if (instances.isEmpty()) {
      throw new CalendarException(
          "Event series creates no events (e.g., end date is before first valid recurrence day).");
    }

    for (CalendarEvent instance : instances) {
      checkUniqueness(instance, List.of());
    }
    this.events.addAll(instances);
    master.setEvents(instances);
    this.seriesMasters.put(master.getMasterId(), master);
  }

  @Override
  public void editEvent(CalendarEvent original, CalendarEvent template, EditScope scope)
      throws CalendarException {
    SeriesMaster master = findMasterForEvent(original);
    if (master == null) {
      scope = SINGLE_INSTANCE;
    }

    if (scope != SINGLE_INSTANCE) {
      validateSeriesTemplate(template, master.getRule(), this.timeZone, true);
    }

    if (scope == ALL_FOLLOWING) {
      editFollowing(original, template, master);
    } else if (scope == ENTIRE_SERIES) {
      editEntireSeries(original, template, master);
    } else {
      editSingleInstance(original, template, master);
    }
  }

  @Override
  public CalendarEvent getUniqueEvent(String subject, ZonedDateTime start, ZonedDateTime end)
      throws CalendarException {
    List<CalendarEvent> matchingEvents = events.stream()
        .filter(e -> e.getSubject().equalsIgnoreCase(subject)
            && e.getStart().isEqual(start)
            && e.getEnd().isEqual(end))
        .collect(Collectors.toList());
    if (matchingEvents.isEmpty()) {
      throw new CalendarException(
          "No event found with specified subject, start, and end.");
    }
    if (matchingEvents.size() > 1) {
      throw new CalendarException(
          "Multiple events found. Cannot uniquely identify event.");
    }
    return matchingEvents.get(0);
  }

  @Override
  public CalendarEvent getEventBySubjectAndStart(String subject, ZonedDateTime start)
      throws CalendarException {
    List<CalendarEvent> matchingEvents = events.stream()
        .filter(e -> e.getSubject().equalsIgnoreCase(subject)
            && e.getStart().isEqual(start))
        .collect(Collectors.toList());
    if (matchingEvents.isEmpty()) {
      throw new CalendarException("No event found with specified subject and start time.");
    }
    if (matchingEvents.size() > 1) {
      throw new CalendarException(
          "Multiple events found. Cannot uniquely identify event.");
    }
    return matchingEvents.get(0);
  }

  @Override
  public List<CalendarEvent> getEventsInRange(ZonedDateTime start, ZonedDateTime end) {
    return events.stream()
        .filter(e -> !e.getStart().isAfter(end)
            && !e.getEnd().isBefore(start))
        .sorted(Comparator.comparing(CalendarEvent::getStart))
        .collect(Collectors.toList());
  }

  @Override
  public List<CalendarEvent> getEventsOnDay(LocalDate date) {
    ZonedDateTime startOfDay = date.atStartOfDay(this.timeZone);
    ZonedDateTime endOfDay = startOfDay.plusDays(1).minusNanos(1);
    return getEventsInRange(startOfDay, endOfDay);
  }

  @Override
  public boolean isBusy(ZonedDateTime checkTime) {
    return events.stream()
        .anyMatch(e -> !checkTime.isBefore(e.getStart())
            && checkTime.isBefore(e.getEnd()));
  }

  @Override
  public List<CalendarEvent> getAllEvents() {
    return new ArrayList<>(events);
  }

  public List<SeriesMaster> getSeriesMasters() {
    return new ArrayList<>(seriesMasters.values());
  }

  @Override
  public String getName() {
    return this.name;
  }

  @Override
  public void setName(String name) {
    this.name = name;
  }

  @Override
  public ZoneId getTimeZone() {
    return this.timeZone;
  }

  @Override
  public void setTimeZone(ZoneId zoneId) {
    this.timeZone = zoneId;
  }

  @Override
  public SeriesMaster getSeriesMasterById(String id) throws CalendarException {
    SeriesMaster master = this.seriesMasters.get(id);
    if (master == null) {
      throw new CalendarException("SeriesMaster with ID " + id + " not found.");
    }
    return master;
  }

  @Override
  public void validateSeriesForNewTimezone(ZoneId newZoneId) throws CalendarException {
    for (SeriesMaster master : this.seriesMasters.values()) {
      String errorPrefix = "Timezone change rejected: Series '"
          + master.getTemplateEvent().getSubject() + "' would become invalid. ";

      RecurrenceRule rule = master.getRule();

      for (CalendarEvent event : master.getEvents()) {
        ZonedDateTime newStart = event.getStart().withZoneSameInstant(newZoneId);
        ZonedDateTime newEnd = event.getEnd().withZoneSameInstant(newZoneId);

        if (!newStart.toLocalDate().isEqual(newEnd.toLocalDate())) {
          throw new CalendarException(errorPrefix
              + "An instance on " + newStart.toLocalDate()
              + " would span midnight in the new timezone.");
        }

        if (!rule.getDaysOfWeek().contains(newStart.getDayOfWeek())) {
          throw new CalendarException(errorPrefix
              + "An instance originally on " + event.getStart().withZoneSameInstant(this.timeZone)
              .toLocalDate()
              + " would drift to a " + newStart.getDayOfWeek()
              + " in the new timezone, which is not in the rule "
              + rule.getDaysOfWeek() + ".");
        }
      }
    }
  }


  /**
   * Centralized validation for a recurring event template against a specific timezone.
   * This is used by create and edit commands of the controller.
   *
   * @param template            The event to check.
   * @param rule                The rule associated with the event.
   * @param zoneId              The timezone to check against.
   * @param checkDayOfWeekDrift Whether to enforce the day-of-week drift rule.
   * @throws CalendarException If the template is invalid in that timezone.
   */
  private void validateSeriesTemplate(CalendarEvent template, RecurrenceRule rule, ZoneId zoneId,
                                      boolean checkDayOfWeekDrift)
      throws CalendarException {

    ZonedDateTime start = template.getStart().withZoneSameInstant(zoneId);
    ZonedDateTime end = template.getEnd().withZoneSameInstant(zoneId);

    if (!start.toLocalDate().isEqual(end.toLocalDate())) {
      throw new CalendarException(
          "Recurring events must start and end on the same day. "
              + "In " + zoneId.getId() + ", this event would start on "
              + start.toLocalDate() + " and end on " + end.toLocalDate() + "."
      );
    }

    if (checkDayOfWeekDrift) {
      if (!rule.getDaysOfWeek().contains(start.getDayOfWeek())) {
        throw new CalendarException(
            String.format(
                "Event's day of week would drift. In %s, the event would start on a %s, "
                    + "but its rule is set to repeat only on %s.",
                zoneId.getId(),
                start.getDayOfWeek(),
                rule.getDaysOfWeek()
            )
        );
      }
    }
  }

  private void checkUniqueness(CalendarEvent eventToCheck, List<CalendarEvent> eventsToIgnore)
      throws EventConflictException {
    String subject = eventToCheck.getSubject();
    ZonedDateTime start = eventToCheck.getStart();
    ZonedDateTime end = eventToCheck.getEnd();
    for (CalendarEvent existing : this.events) {
      if (eventsToIgnore.stream().anyMatch(e -> e.getId().equals(existing.getId()))) {
        continue;
      }
      if (existing.getSubject().equalsIgnoreCase(subject)
          && existing.getStart().isEqual(start)
          && existing.getEnd().isEqual(end)) {
        throw new EventConflictException(
            "Event conflict: An event with subject '" + subject
                + "' from " + start + " to " + end + " already exists.");
      }
    }
  }

  private List<CalendarEvent> generateSeriesInstances(SeriesMaster master)
      throws CalendarException {

    List<CalendarEvent> instances = new ArrayList<>();
    CalendarEvent template = master.getTemplateEvent();
    RecurrenceRule rule = master.getRule();

    long durationInMinutes = ChronoUnit.MINUTES.between(template.getStart(), template.getEnd());
    ZonedDateTime currentStart = template.getStart();

    while (!rule.getDaysOfWeek().contains(currentStart.getDayOfWeek())) {
      currentStart = currentStart.plusDays(1);
    }

    Predicate<ZonedDateTime> terminationCondition;
    if (rule.isCountBased()) {
      terminationCondition = current -> instances.size() < rule.getOccurences();
    } else {

      if (currentStart.toLocalDate().isAfter(rule.getEndDate())) {
        return instances;
      }
      terminationCondition = current -> !current.toLocalDate().isAfter(rule.getEndDate());
    }

    while (terminationCondition.test(currentStart)) {
      if (rule.getDaysOfWeek().contains(currentStart.getDayOfWeek())) {
        ZonedDateTime currentEnd = currentStart.plusMinutes(durationInMinutes);
        CalendarEvent instance =
            new CalendarEvent.CalendarEventBuilder(template.getSubject(), currentStart)
                .withEnd(currentEnd)
                .withDescription(template.getDescription())
                .withLocation(template.getLocation())
                .withStatus(template.getStatus())
                .withSeriesMasterId(master.getMasterId())
                .build();
        instances.add(instance);
      }
      currentStart = currentStart.plusDays(1);
    }
    return instances;
  }

  private SeriesMaster findMasterForEvent(CalendarEvent event) {
    if (!event.isRecurringEvent()) {
      return null;
    }
    return seriesMasters.get(event.getSeriesMasterId());
  }

  private CalendarEvent buildPropertyChange(CalendarEvent oldEvent,
                                            CalendarEvent templateEvent) {
    return new CalendarEvent.CalendarEventBuilder(
        templateEvent.getSubject(), oldEvent.getStart())
        .withEnd(oldEvent.getEnd())
        .withDescription(templateEvent.getDescription())
        .withLocation(templateEvent.getLocation())
        .withStatus(templateEvent.getStatus())
        .withSeriesMasterId(oldEvent.getSeriesMasterId())
        .build();
  }

  private CalendarEvent buildTimeChange(CalendarEvent oldEvent, CalendarEvent template) {
    long durationInMinutes = ChronoUnit.MINUTES.between(
        template.getStart(), template.getEnd());
    ZonedDateTime newStart = oldEvent.getStart().toLocalDate()
        .atTime(template.getStart().toLocalTime())
        .atZone(this.timeZone);
    ZonedDateTime newEnd = newStart.plusMinutes(durationInMinutes);
    return new CalendarEvent.CalendarEventBuilder(
        template.getSubject(), newStart)
        .withEnd(newEnd)
        .withDescription(template.getDescription())
        .withLocation(template.getLocation())
        .withStatus(template.getStatus())
        .build();
  }

  private void editSingleInstance(CalendarEvent original, CalendarEvent template,
                                  SeriesMaster master) throws CalendarException {
    checkUniqueness(template, List.of(original));
    this.events.remove(original);
    this.events.add(template);
    if (master != null) {
      master.removeEvent(original);
      template.setSeriesMasterId(null);
    }
  }

  private void editFollowing(CalendarEvent original, CalendarEvent template,
                             SeriesMaster master) throws CalendarException {
    List<CalendarEvent> allEvents = master.getSortedEvents();
    List<CalendarEvent> toChange = allEvents.stream()
        .filter(e -> !e.getStart().isBefore(original.getStart()))
        .collect(Collectors.toList());
    boolean isTimeChange = !original.getStart().toLocalTime()
        .equals(template.getStart().toLocalTime())
        || !original.getEnd().toLocalTime()
        .equals(template.getEnd().toLocalTime());
    if (isTimeChange) {
      splitSeries(master, template, toChange);
    } else {
      modifyProperties(master, template, toChange);
    }
  }

  private void editEntireSeries(CalendarEvent original, CalendarEvent template,
                                SeriesMaster master) throws CalendarException {
    List<CalendarEvent> toChange = master.getSortedEvents();
    boolean isTimeChange = !original.getStart().toLocalTime()
        .equals(template.getStart().toLocalTime())
        || !original.getEnd().toLocalTime()
        .equals(template.getEnd().toLocalTime());
    if (isTimeChange) {
      splitSeries(master, template, toChange);
    } else {
      modifyProperties(master, template, toChange);
    }
  }

  private void modifyProperties(SeriesMaster master, CalendarEvent template,
                                List<CalendarEvent> eventsToChange)
      throws CalendarException {
    List<CalendarEvent> newEvents = new ArrayList<>();
    for (CalendarEvent oldEvent : eventsToChange) {
      CalendarEvent newEvent = buildPropertyChange(oldEvent, template);
      checkUniqueness(newEvent, List.of(oldEvent));
      newEvents.add(newEvent);
    }
    this.events.removeAll(eventsToChange);
    this.events.addAll(newEvents);
    master.removeEvents(eventsToChange);
    master.addEvents(newEvents);
    master.setTemplateEvent(master.getSortedEvents().get(0));
  }

  private void splitSeries(SeriesMaster oldMaster, CalendarEvent newTemplate,
                           List<CalendarEvent> eventsToMove)
      throws CalendarException {
    RecurrenceRule newRule =
        new RecurrenceRule.Builder(oldMaster.getRule().getDaysOfWeek())
            .repeatsFor(eventsToMove.size())
            .build();
    SeriesMaster newMaster = new SeriesMaster(newTemplate, newRule);


    List<CalendarEvent> newInstances = new ArrayList<>();
    for (CalendarEvent oldEventToMove : eventsToMove) {
      CalendarEvent newInstance = buildTimeChange(oldEventToMove, newTemplate);
      newInstance.setSeriesMasterId(newMaster.getMasterId());
      checkUniqueness(newInstance, List.of(oldEventToMove));
      newInstances.add(newInstance);
    }
    this.events.removeAll(eventsToMove);
    this.events.addAll(newInstances);
    this.seriesMasters.put(newMaster.getMasterId(), newMaster);
    newMaster.setEvents(newInstances);
    oldMaster.removeEvents(eventsToMove);
    if (oldMaster.getEvents().isEmpty()) {
      this.seriesMasters.remove(oldMaster.getMasterId());
    } else {
      int remainingCount = oldMaster.getEvents().size();
      RecurrenceRule.Builder oldRuleBuilder =
          new RecurrenceRule.Builder(oldMaster.getRule().getDaysOfWeek());
      if (oldMaster.getRule().isCountBased()) {
        oldRuleBuilder.repeatsFor(remainingCount);
      } else {
        LocalDate newEndDate = oldMaster.getSortedEvents()
            .get(remainingCount - 1).getStart().toLocalDate();
        oldRuleBuilder.repeatsUntil(newEndDate);
      }
      oldMaster.setRule(oldRuleBuilder.build());
    }
  }
}