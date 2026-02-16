package calendar.controller.commands;

import calendar.controller.utils.CommandParserUtils;
import calendar.model.InterfaceCalendarManager;
import calendar.view.InterfaceCalendarView;
import java.util.List;
import java.util.Map;

/**
 * Command to set the active calendar.
 */
public class UseCalendarCommand implements ManagerCommandInterface {

  @Override
  public void execute(InterfaceCalendarManager manager, InterfaceCalendarView view,
                      List<String> args) throws Exception {
    Map<String, String> flags = CommandParserUtils.parseFlaggedArgs(args);

    String name = flags.get("name");
    if (name == null) {
      throw new Exception("Usage: use calendar --name <name-of-calendar>");
    }

    manager.setActiveCalendar(name);
    view.displayMessage("Now using calendar '" + name + "'.");
  }
}