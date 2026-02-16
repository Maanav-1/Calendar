package calendar.controller;

import static org.junit.Assert.assertEquals;

import calendar.controller.CommandParser;
import java.util.Arrays;
import java.util.Collections;
import org.junit.Test;

/**
 * Test class for the CommandParser utility.
 * Tests parsing of user input into command tokens.
 */
public class CommandParserTest {

  @Test
  public void emptyInput() {
    assertEquals(Collections.emptyList(), CommandParser.parse(""));
  }

  @Test
  public void createSingleWordSubject() {
    assertEquals(
        Arrays.asList(
            "create", "event", "Meeting", "from", "2025-11-01T10:00", "to", "2025-11-01T11:00"
        ),
        CommandParser.parse(
            "create event Meeting from 2025-11-01T10:00 to 2025-11-01T11:00"
        )
    );
  }

  @Test
  public void createQuotedMultiWordSubject() {
    assertEquals(
        Arrays.asList(
            "create", "event", "\"Yoga Class\"", "from", "2025-11-04T07:00", "to",
            "2025-11-04T08:00"
        ),
        CommandParser.parse(
            "create event \"Yoga Class\" from 2025-11-04T07:00 to 2025-11-04T08:00"
        )
    );
  }

  @Test
  public void createWithRepeatsUntil() {
    assertEquals(
        Arrays.asList(
            "create", "event", "\"Yoga Class\"", "from", "2025-11-04T07:00", "to",
            "2025-11-04T08:00",
            "repeats", "TWF", "until", "2025-11-20"
        ),
        CommandParser.parse(
            "create event \"Yoga Class\" from 2025-11-04T07:00 to 2025-11-04T08:00 "
                + "repeats TWF until 2025-11-20"
        )
    );
  }

  @Test
  public void printOn() {
    assertEquals(
        Arrays.asList("print", "events", "on", "2025-11-04"),
        CommandParser.parse("print events on 2025-11-04")
    );
  }

  @Test
  public void printFromTo() {
    assertEquals(
        Arrays.asList(
            "print", "events", "from", "2025-11-01T00:00", "to", "2025-11-07T23:59"
        ),
        CommandParser.parse(
            "print events from 2025-11-01T00:00 to 2025-11-07T23:59"
        )
    );
  }

  @Test
  public void exportCal() {
    assertEquals(
        Arrays.asList("export", "cal", "myCalendar.csv"),
        CommandParser.parse("export cal myCalendar.csv")
    );
  }

  @Test
  public void extraWhitespaceIgnored() {
    assertEquals(
        Arrays.asList(
            "create", "event", "\"Yoga Class\"", "on", "2025-11-04"
        ),
        CommandParser.parse(
            "  create   event  \"Yoga Class\"   on   2025-11-04  "
        )
    );
  }
}