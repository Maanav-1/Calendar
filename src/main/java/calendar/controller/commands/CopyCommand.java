package calendar.controller.commands;

import calendar.controller.utils.CommandParserUtils;
import calendar.model.CalendarEvent;
import calendar.model.InterfaceCalendarManager;
import calendar.model.InterfaceCalendarModel;
import calendar.view.InterfaceCalendarView;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

/**
 * Command to handle copying events between calendars.
 */
public class CopyCommand implements ManagerCommandInterface {

  private final CommandParserUtils utils;

  /**
   * Constructor for copy command that takes utils object as an argument.
   *
   * @param utils utils object.
   */
  public CopyCommand(CommandParserUtils utils) {
    this.utils = utils;
  }

  @Override
  public void execute(InterfaceCalendarManager manager, InterfaceCalendarView view,
                      List<String> args) throws Exception {
    InterfaceCalendarModel sourceCalendar = manager.getActiveCalendar();
    ZoneId sourceZone = sourceCalendar.getTimeZone();

    String type = args.remove(0);
    if (type.equals("event")) {
      executeCopyEvent(manager, view, args, sourceCalendar, sourceZone);
    } else if (type.equals("events")) {
      String onOrBetween = args.remove(0);
      if (onOrBetween.equals("on")) {
        executeCopyEventsOn(manager, view, args, sourceCalendar, sourceZone);
      } else if (onOrBetween.equals("between")) {
        executeCopyEventsBetween(manager, view, args, sourceCalendar, sourceZone);
      } else {
        throw new Exception("Invalid copy command. Must be 'copy events on' or "
            + "'copy events between'");
      }
    } else {
      throw new Exception("Invalid copy command. Must be 'copy event' or 'copy events'");
    }
  }

  private void executeCopyEvent(InterfaceCalendarManager manager, InterfaceCalendarView view,
                                List<String> args, InterfaceCalendarModel source,
                                ZoneId sourceZone) throws Exception {

    if (args.size() != 7 || !args.get(1).equals("on") || !args.get(3).equals("--target")
        || !args.get(5).equals("to")) {
      throw new Exception("Usage: copy event <eventName> on <start> --target <calName> "
          + "to <newStart>");
    }
    String eventName = utils.stripQuotes(args.get(0));
    ZonedDateTime sourceStart = utils.parseDateTimeToZonedDateTime(args.get(2), sourceZone);
    String targetCalName = args.get(4);
    InterfaceCalendarModel targetCal = manager.getCalendarByName(targetCalName);
    ZonedDateTime targetStart = utils.parseDateTimeToZonedDateTime(args.get(6),
        targetCal.getTimeZone());

    CalendarEvent sourceEvent = source.getEventBySubjectAndStart(eventName, sourceStart);
    List<String> warnings = manager.copyEvent(sourceEvent, targetCal, targetStart);
    displayResult(view, "Event copied successfully.", warnings);
  }

  private void executeCopyEventsOn(InterfaceCalendarManager manager, InterfaceCalendarView view,
                                   List<String> args, InterfaceCalendarModel source,
                                   ZoneId sourceZone) throws Exception {
    if (args.size() != 5 || !args.get(1).equals("--target") || !args.get(3).equals("to")) {
      throw new Exception("Usage: copy events on <date> --target <calName> to <newDate>");
    }
    LocalDate sourceDate = utils.parseDate(args.get(0), sourceZone);
    String targetCalName = args.get(2);
    InterfaceCalendarModel targetCal = manager.getCalendarByName(targetCalName);
    LocalDate targetDate = utils.parseDate(args.get(4), targetCal.getTimeZone());

    List<String> warnings = manager.copyEventsOnDate(sourceDate, targetCal, targetDate);
    displayResult(view, "Events copied successfully.", warnings);
  }

  private void executeCopyEventsBetween(InterfaceCalendarManager manager,
                                        InterfaceCalendarView view,
                                        List<String> args, InterfaceCalendarModel source,
                                        ZoneId sourceZone) throws Exception {
    if (args.size() != 7 || !args.get(1).equals("and") || !args.get(3).equals("--target")
        || !args.get(5).equals("to")) {
      throw new Exception("Usage: copy events between <date> and <date> --target "
          + "<calName> to <newDate>");
    }
    LocalDate startDate = utils.parseDate(args.get(0), sourceZone);
    LocalDate endDate = utils.parseDate(args.get(2), sourceZone);
    String targetCalName = args.get(4);
    InterfaceCalendarModel targetCal = manager.getCalendarByName(targetCalName);
    LocalDate targetDate = utils.parseDate(args.get(6), targetCal.getTimeZone());

    List<String> warnings = manager.copyEventsInRange(startDate, endDate, targetCal, targetDate);
    displayResult(view, "Events copied successfully.", warnings);
  }

  private void displayResult(InterfaceCalendarView view, String message, List<String> warnings) {
    view.displayMessage(message);
    for (String warning : warnings) {
      view.displayMessage("Warning: " + warning);
    }
  }
}