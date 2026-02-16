package calendar.view;

import java.util.List;

/**
 * Mock view for testing purposes.
 */
public class MockCalendarView implements InterfaceCalendarView {
  private final StringBuilder log;

  /**
   * Creates a mock calendar view that records output to the log.
   *
   * @param log to record interactions with the view
   */
  public MockCalendarView(StringBuilder log) {
    this.log = log;
  }

  @Override
  public void displayEvents(List<String> eventDetails) {
    for (String e : eventDetails) {
      log.append("EVENTS: ").append(e).append("\n");
    }
  }

  @Override
  public void displayStatus(String status) {
    log.append("STATUS: ").append(status).append("\n");
  }

  @Override
  public void displayMessage(String message) {
    log.append("MESSAGE: ").append(message).append("\n");
  }

  @Override
  public void displayError(String message) {
    log.append("ERROR: ").append(message).append("\n");
  }

  @Override
  public void displayExportConfirmation(String absolutePath) {
    log.append("EXPORT: ").append(absolutePath).append("\n");
  }

  public String getLog() {
    return log.toString();
  }
}