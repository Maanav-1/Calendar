package calendar.controller;

import calendar.controller.commands.CommandInterface;
import calendar.controller.commands.CopyCommand;
import calendar.controller.commands.CreateCalendarCommand;
import calendar.controller.commands.CreateCommand;
import calendar.controller.commands.EditCalendarCommand;
import calendar.controller.commands.EditCommand;
import calendar.controller.commands.ExportCommand;
import calendar.controller.commands.ManagerCommandInterface;
import calendar.controller.commands.PrintCommand;
import calendar.controller.commands.ShowCommand;
import calendar.controller.commands.UseCalendarCommand;
import calendar.controller.utils.CommandParserUtils;
import calendar.model.InterfaceCalendarManager;
import calendar.model.InterfaceCalendarModel;
import calendar.view.InterfaceCalendarView;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The main Controller for the Calendar application.
 * Connects the Manager/Model and View and drives the application loop.
 */
public class CalendarController {

  private final InterfaceCalendarManager manager;
  private final InterfaceCalendarView view;
  private final InputSource input;
  private final Map<String, CommandInterface> modelCommands;
  private final Map<String, ManagerCommandInterface> managerCommands;

  /**
   * Creates a new CalendarController.
   *
   * @param manager The business logic (Manager)
   * @param view    The output destination (View)
   * @param input   The command source (Input)
   */
  public CalendarController(InterfaceCalendarManager manager, InterfaceCalendarView view,
                            InputSource input) {
    this.manager = manager;
    this.view = view;
    this.input = input;

    CommandParserUtils utils = new CommandParserUtils();
    this.modelCommands = new HashMap<>();
    this.modelCommands.put("create", new CreateCommand(utils));
    this.modelCommands.put("edit", new EditCommand(utils));
    this.modelCommands.put("print", new PrintCommand(utils));
    this.modelCommands.put("show", new ShowCommand(utils));
    this.modelCommands.put("export", new ExportCommand());

    this.managerCommands = new HashMap<>();
    this.managerCommands.put("create-calendar", new CreateCalendarCommand());
    this.managerCommands.put("edit-calendar", new EditCalendarCommand());
    this.managerCommands.put("use-calendar", new UseCalendarCommand());
    this.managerCommands.put("copy", new CopyCommand(utils));
  }

  /**
   * Starts the main application loop.
   * Reads commands one by one and processes them until 'exit' or End of file.
   */
  public void run() {
    boolean running = true;
    try (input) {
      while (running && input.hasNextLine()) {
        String commandString = input.readLine();
        if (commandString == null) {
          break;
        }
        commandString = commandString.trim();
        if (commandString.isEmpty()) {
          continue;
        }
        if (commandString.equalsIgnoreCase("exit")) {
          running = false;
          continue;
        }
        try {
          processCommand(commandString);
        } catch (Exception e) {
          view.displayError(e.getMessage());
        }
      }
      if (running && input instanceof FileInputSource) {
        view.displayError("Input file ended without an 'exit' command.");
      }
    } catch (IOException e) {
      view.displayError("An I/O error occurred: " + e.getMessage());
    }
  }

  /**
   * Parses and executes a single command string.
   */
  private void processCommand(String commandString) throws Exception {
    List<String> tokens = CommandParser.parse(commandString);

    String commandKey = tokens.get(0).toLowerCase();

    if (tokens.size() > 1 && tokens.get(1).equalsIgnoreCase("calendar")) {
      commandKey = tokens.get(0).toLowerCase() + "-" + tokens.get(1).toLowerCase();
      tokens.remove(0);
      tokens.remove(0);
    } else {
      tokens.remove(0);
    }

    ManagerCommandInterface managerCommand = managerCommands.get(commandKey);
    CommandInterface modelCommand = modelCommands.get(commandKey);

    if (managerCommand != null) {
      managerCommand.execute(manager, view, tokens);
    } else if (modelCommand != null) {
      InterfaceCalendarModel activeModel = manager.getActiveCalendar();
      modelCommand.execute(activeModel, view, tokens);
    } else {
      throw new Exception("Unknown command: " + commandString);
    }
  }
}