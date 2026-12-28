# Java Calendar

A desktop calendar in plain Java with a Swing month view, an interactive command line and a script mode, all running on the same model. It handles several calendars in different time zones, recurring event series, and export to CSV and iCal. Built as coursework for Programming Design Paradigms.

![Month view of the Swing app showing December 2025 with two recurring series and several single events](docs/month-view.png)

*The real Swing window contents, filled with sample events.*

## What it does

- Keeps multiple named calendars, each with its own IANA time zone, and switches between them.
- Creates single events and recurring series that repeat on chosen weekdays, ending after a number of occurrences or on a date.
- Edits one occurrence, that occurrence and all following ones, or the whole series.
- Rejects duplicates: an event with the same subject, start and end as an existing one. Events that merely overlap in time are allowed.
- Copies an event, a day or a date range into another calendar, converting time zones (command line only).
- Exports to `.csv` (Google Calendar column layout) or `.ical` (command line only).

![Create Event dialog with Monday and Wednesday ticked and a limit of 6 occurrences](docs/recurring-event-dialog.png)

*Creating a series that repeats on Mondays and Wednesdays.*

## How it works

```mermaid
flowchart TB
    CLI["Console or script file"] --> CC["CalendarController"]
    GUI["CalendarFrame, EventDialog"] -->|"Features interface"| GC["CalendarGuiController"]
    CC --> CMD["Command classes"]
    CMD --> EX["ExporterFactory:<br/>CSV or iCal"]
    CMD --> M["CalendarManager / CalendarModel"]
    GC --> M
```

- **Two controllers, one model.** `CalendarRunner` picks the GUI or text stack from the arguments. The model has no knowledge of either.
- **Callback interface for the GUI.** The Swing views report user actions through `Features`, so `CalendarGuiController` can be tested against a mock view without opening a window.
- **One class per command.** `CalendarController` looks up `CreateCommand`, `EditCommand`, `CopyCommand` and others in a map. `InputSource` hides whether lines come from the console or a file.
- **Series splitting.** Changing the time of "this and following" events moves them into a new `SeriesMaster` and shortens the old series' rule (`CalendarModel.splitSeries`).
- **Time zone checks.** Changing a calendar's zone is refused if a recurring event would then cross midnight or land on a weekday outside its rule.

## Run it

Needs Java 11 to 24. The Gradle 8.14 wrapper is included, and it does not support Java 25. On macOS or Linux, use `sh gradlew` in place of `./gradlew`, because the script is not marked executable. In Windows Command Prompt, use `gradlew`.

```bash
# GUI: with no arguments the app opens with a default "Personal" calendar
./gradlew run

# Build the jar for the text modes
./gradlew jar

# Interactive command line; type "exit" to quit
java -jar build/libs/calendar-1.0.jar --mode interactive

# Run a script of commands; this sample writes its exports to the current folder
java -jar build/libs/calendar-1.0.jar --mode headless res/commands.txt
```

A short interactive session (weekday letters are `M T W R F S U`):

```
create calendar --name Work --timezone America/New_York
use calendar --name Work
create event "Stand-up" from 2025-12-01T09:00 to 2025-12-01T09:15 repeats MWF for 6 times
print events on 2025-12-03
export cal work.csv
exit
```

[USEME.md](USEME.md) covers the calendar and copy commands and walks through the GUI. [res/commands.txt](res/commands.txt) is a longer sample script.

## Tests

```bash
./gradlew test
```

There are 267 JUnit 4 tests covering the model, both controllers, the command parser, the exporters and the console view. All pass on Java 11 and 17. The build is configured not to fail on test failures, so check `build/reports/tests/test/index.html`. JaCoCo coverage is written to `build/reports/jacoco/test/html/index.html`.

## Limits

- Everything is held in memory. Closing the app discards it, and exported files cannot be imported back.
- Events can be edited but not deleted.
- The GUI has a month view only, with no export or copy actions.
- iCal export writes one entry per occurrence rather than a recurrence rule, and accepts only the `.ical` extension.
- `./gradlew build` fails because the Checkstyle config it expects is not in the repo. Use the `jar` and `test` tasks above.
