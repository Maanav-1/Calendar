package calendar.controller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import calendar.controller.ConsoleInputSource;
import calendar.controller.InputSource;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.junit.After;
import org.junit.Test;

/**
 * Tests for the ConsoleInputSource class.
 * This test class simulates console input by redirecting System.in.
 */
public class ConsoleInputSourceTest {

  private final InputStream originalSystemIn = System.in;
  private ByteArrayInputStream testIn;

  /**
   * Helper method to provide simulated console input.
   *
   * @param input The string to be "typed" by the user, with newlines.
   */
  private void provideInput(String input) {
    testIn = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
    System.setIn(testIn);
  }

  /**
   * Restore System.in after each test.
   */
  @After
  public void restoreSystemIn() throws IOException {
    System.setIn(originalSystemIn);
    if (testIn != null) {
      testIn.close();
    }
  }

  @Test
  public void testHasNextLine() {

    provideInput("test");
    InputSource source = new ConsoleInputSource();
    assertTrue(source.hasNextLine());
  }

  @Test
  public void testReadLineSingle() throws IOException {
    String command = "show status on 2025-11-01T10:00";
    provideInput(command);

    InputSource source = new ConsoleInputSource();
    assertEquals(command, source.readLine());
  }

  @Test
  public void testReadLineMultiple() throws IOException {
    String command1 = "print events on 2025-11-04";
    String command2 = "exit";
    String fullInput = command1 + "\n" + command2;

    provideInput(fullInput);
    InputSource source = new ConsoleInputSource();

    assertEquals(command1, source.readLine());
    assertTrue(source.hasNextLine());
    assertEquals(command2, source.readLine());
  }

  @Test
  public void testReadLineEmpty() throws IOException {
    String command = "\n";
    provideInput(command);

    InputSource source = new ConsoleInputSource();
    assertEquals("", source.readLine());
  }

  @Test
  public void testClose() throws IOException {
    provideInput("test");
    InputSource source = new ConsoleInputSource();

    try {
      source.close();
      source.close();
    } catch (IOException e) {
      fail("ConsoleInputSource.close() should not throw an exception.");
    }
  }
}