package calendar.view;

import java.io.IOException;
import java.util.List;

/**
 * A console-based implementation of the InterfaceCalendarView.
 */
public class ConsoleView implements InterfaceCalendarView {

  private final Appendable out;

  /**
   * Constructs a ConsoleView with a specific output destination.
   *
   * @param out The appendable object to write output to (e.g., System.out or a StringBuilder).
   */
  public ConsoleView(Appendable out) {
    this.out = out;
  }

  @Override
  public void displayEvents(List<String> eventDetails) {
    if (eventDetails == null || eventDetails.isEmpty()) {
      write("No events found.");
      return;
    }
    for (String detail : eventDetails) {
      write("- " + detail);
    }
  }

  @Override
  public void displayStatus(String status) {
    write(status);
  }

  @Override
  public void displayMessage(String message) {
    write(message);
  }

  @Override
  public void displayError(String error) {
    System.err.println("Error: " + error);
  }

  @Override
  public void displayExportConfirmation(String absolutePath) {
    write("Calendar exported successfully.");
    write("File saved to: " + absolutePath);
  }

  /**
   * Helper method to write to the Appendable and handle IOExceptions.
   */
  private void write(String message) {
    try {
      out.append(message).append(System.lineSeparator());
    } catch (IOException e) {
      throw new RuntimeException("Failed to write to console output", e);
    }
  }
}