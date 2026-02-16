package calendar.controller.commands;

import calendar.controller.utils.CommandParserUtils;
import calendar.model.InterfaceCalendarManager;
import calendar.view.InterfaceCalendarView;
import java.time.DateTimeException;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

/**
 * Command to handle creating a new calendar.
 */
public class CreateCalendarCommand implements ManagerCommandInterface {

  @Override
  public void execute(InterfaceCalendarManager manager, InterfaceCalendarView view,
                      List<String> args) throws Exception {
    Map<String, String> flags = CommandParserUtils.parseFlaggedArgs(args);

    String name = flags.get("name");
    String timezoneStr = flags.get("timezone");

    if (name == null || timezoneStr == null) {
      throw new Exception("Usage: create calendar --name <calName> --timezone area/location");
    }

    ZoneId timeZone;
    try {
      timeZone = ZoneId.of(timezoneStr);
    } catch (DateTimeException e) {
      throw new Exception("Invalid or unsupported timezone: " + timezoneStr);
    }

    manager.createCalendar(name, timeZone);
    view.displayMessage("Calendar '" + name + "' created successfully.");
  }
}