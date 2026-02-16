package calendar.controller.commands;

import calendar.model.InterfaceCalendarManager;
import calendar.view.InterfaceCalendarView;
import java.util.List;

/**
 * An interface for commands that operate on the CalendarManager.
 */
public interface ManagerCommandInterface {

  /**
   * Executes the manager command.
   *
   * @param manager The calendar manager to operate on.
   * @param view    The view to display results to.
   * @param args    The list of command arguments.
   * @throws Exception if parsing fails or the model throws an error.
   */
  void execute(InterfaceCalendarManager manager, InterfaceCalendarView view, List<String> args)
      throws Exception;
}