package calendar.view;

import static org.junit.Assert.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests for the ConsoleView class.
 * Validates output using an injected StringBuilder for standard output,
 * and captures System.err for error messages.
 */
public class ConsoleViewTest {

  private StringBuilder log;
  private ByteArrayOutputStream errContent;
  private final PrintStream originalErr = System.err;
  private InterfaceCalendarView view;

  /**
   * Prepares the test environment.
   * Initializes the view with a StringBuilder to capture standard output.
   * Redirects System.err to verify error messages.
   */
  @Before
  public void setUp() {
    log = new StringBuilder();
    errContent = new ByteArrayOutputStream();


    view = new ConsoleView(log);


    System.setErr(new PrintStream(errContent));
  }

  /**
   * Restores the original System.err stream.
   */
  @After
  public void tearDown() {
    System.setErr(originalErr);
  }

  @Test
  public void testDisplayEventsWithMultipleEvents() {
    List<String> events = List.of("Event 1 at 10:00", "Event 2 at 14:30");
    view.displayEvents(events);

    String expectedOutput =
        "- Event 1 at 10:00" + System.lineSeparator()
            + "- Event 2 at 14:30" + System.lineSeparator();

    assertEquals(expectedOutput, log.toString());
    assertEquals("", errContent.toString());
  }

  @Test
  public void testDisplayEventsEmptyList() {
    view.displayEvents(List.of());

    String expectedOutput = "No events found." + System.lineSeparator();
    assertEquals(expectedOutput, log.toString());
  }

  @Test
  public void testDisplayEventsNullList() {
    view.displayEvents(null);

    String expectedOutput = "No events found." + System.lineSeparator();
    assertEquals(expectedOutput, log.toString());
  }

  @Test
  public void testDisplayStatus() {
    view.displayStatus("Available");

    String expectedOutput = "Available" + System.lineSeparator();
    assertEquals(expectedOutput, log.toString());
  }

  @Test
  public void testDisplayMessage() {
    view.displayMessage("Event created successfully.");

    String expectedOutput = "Event created successfully." + System.lineSeparator();
    assertEquals(expectedOutput, log.toString());
  }

  @Test
  public void testDisplayError() {
    view.displayError("Invalid time format");

    String expectedErrorOutput = "Error: Invalid time format" + System.lineSeparator();


    assertEquals(expectedErrorOutput, errContent.toString());


    assertEquals("", log.toString());
  }

  @Test
  public void testDisplayExportConfirmation() {
    String path = "/users/test/calendar.csv";
    view.displayExportConfirmation(path);

    String expectedOutput =
        "Calendar exported successfully." + System.lineSeparator()
            + "File saved to: " + path + System.lineSeparator();

    assertEquals(expectedOutput, log.toString());
  }
}