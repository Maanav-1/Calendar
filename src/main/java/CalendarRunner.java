import calendar.controller.CalendarController;
import calendar.controller.CalendarGuiController;
import calendar.controller.ConsoleInputSource;
import calendar.controller.FileInputSource;
import calendar.controller.InputSource;
import calendar.model.CalendarManager;
import calendar.model.InterfaceCalendarManager;
import calendar.view.CalendarFrame;
import calendar.view.ConsoleView;
import calendar.view.InterfaceCalendarView;
import java.io.IOException;
import java.time.ZoneId;

/**
 * Main entry point for the Virtual Calendar application.
 * Responsible for parsing command-line arguments and launching the application
 * in the correct mode (interactive, headless, or GUI).
 */
public class CalendarRunner {

  /**
   * Main method.
   *
   * @param args Command-line arguments.
   */
  public static void main(String[] args) {


    if (args.length == 0) {
      try {
        InterfaceCalendarManager manager = new CalendarManager();

        manager.createCalendar("Personal", ZoneId.systemDefault());
        manager.setActiveCalendar("Personal");

        CalendarFrame view = new CalendarFrame();
        CalendarGuiController controller = new CalendarGuiController(manager, view);
        view.makeVisible();
      } catch (Exception e) {
        e.printStackTrace();
      }
      return;
    }


    String modeArg = args[0].toLowerCase();
    InputSource inputSource = null;

    try {
      if (modeArg.equals("--mode")) {
        if (args.length > 1) {
          String modeType = args[1].toLowerCase();
          if (modeType.equals("interactive")) {
            if (args.length != 2) {
              printUsageError();
              return;
            }
            inputSource = new ConsoleInputSource();
          } else if (modeType.equals("headless")) {
            if (args.length != 3) {
              printUsageError();
              return;
            }
            String filename = args[2];
            inputSource = new FileInputSource(filename);
          }
        }
      }

      if (inputSource == null) {
        printUsageError();
        return;
      }

      InterfaceCalendarManager manager = new CalendarManager();
      InterfaceCalendarView view = new ConsoleView(System.out);

      CalendarController controller = new CalendarController(manager, view, inputSource);
      controller.run();

    } catch (IOException e) {
      System.err.println("Error initializing input source: " + e.getMessage());
    } catch (Exception e) {
      System.err.println("A fatal error occurred during startup: " + e.getMessage());
      e.printStackTrace();
    }
  }

  /**
   * Helper method to print the correct usage instructions.
   */
  private static void printUsageError() {
    System.err.println("Error: Invalid arguments.");
    System.err.println("Usage:");
    System.err.println("  java -jar YourJarName.jar (Launches GUI)");
    System.err.println("  java -jar YourJarName.jar --mode interactive");
    System.err.println("  java -jar YourJarName.jar --mode headless <commands.txt>");
  }
}