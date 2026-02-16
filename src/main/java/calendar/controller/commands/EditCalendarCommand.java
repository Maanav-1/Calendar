package calendar.controller.commands;

import calendar.model.InterfaceCalendarManager;
import calendar.view.InterfaceCalendarView;
import java.time.DateTimeException;
import java.time.ZoneId;
import java.util.List;


/**
 * Command to handle editing a calendar's properties.
 */
public class EditCalendarCommand implements ManagerCommandInterface {

  @Override
  public void execute(InterfaceCalendarManager manager, InterfaceCalendarView view,
                      List<String> args) throws Exception {

    if (args.size() != 5) {
      throw new Exception("Usage: edit calendar --name <name> --property <name|timezone> <value>");
    }

    String flag1 = args.get(0);
    String name = args.get(1);
    String flag2 = args.get(2);
    String property = args.get(3);
    String value = args.get(4);

    if (!flag1.equalsIgnoreCase("--name") || !flag2
        .equalsIgnoreCase("--property")) {
      throw new Exception("Usage: edit calendar --name <name> --property <name|timezone> <value>");
    }


    switch (property.toLowerCase()) {
      case "name":
        manager.editCalendarName(name, value);
        view.displayMessage("Calendar '" + name + "' renamed to '" + value + "'.");
        break;
      case "timezone":
        ZoneId newZone;
        try {
          newZone = ZoneId.of(value);
        } catch (DateTimeException e) {
          throw new Exception("Invalid or unsupported timezone: " + value);
        }
        manager.editCalendarTimeZone(name, newZone);
        view.displayMessage("Calendar '" + name + "' timezone set to '" + value + "'.");
        break;
      default:
        throw new Exception("Invalid property: '" + property + "'. Must be 'name' or 'timezone'.");
    }
  }
}