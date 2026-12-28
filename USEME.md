# USEME.md

## Overview

This document details the commands for calendar management and event copying.

---

## Build

From the project root run:

```
./gradlew clean jar
````

This will compile the project and produce jars in `build/libs/`. Run the tests with `./gradlew test`.

-----

## Run

The program supports three modes: **Interactive** , **File** and **GUI**. You must specify the mode using the `--mode` flag for the text/CLI based modes.

*(Note: Replace `<JARNAME>.jar` with the actual name of your compiled JAR file, e.g., `calendar-1.0.jar`)*

### 1\. Interactive Mode

This mode allows you to type commands directly into your console one by one.

**Command:**

```
java -jar build/libs/<JARNAME>.jar --mode interactive
```

**How it works:**
The application will start and wait for you to type a command. You can continue to enter commands until you type `exit`.

### 2\. File Mode

This mode reads a list of commands from a text file and executes them in order.

**Command:**

```
java -jar build/libs/<JARNAME>.jar --mode headless <path/to/command_file.txt>
```

**Example:**

```
java -jar build/libs/calendar-1.0.jar --mode headless commands.txt
```

**Note on `exit`:** The command file should end with an `exit` command. If the file finishes without an `exit` command, the program will display an error message (`Error: Input file ended without an 'exit' command.`) and then terminate.

### 3\. GUI Mode

This mode offers a simple interactive GUI for using the calendar by adding calendars, events and event series through user actions. This is the default mode while building the project when no arguments are mentioned.

**Command:**

```
java -jar build/libs/calendar-1.0.jar
```

**Example:**

```
java -jar build/libs/calendar-1.0.jar
```

-----


# Calendar Management Commands for Text/CLI Inputs

## Calendar Management
* `create calendar --name <calName> --timezone area/location`
    * Creates a new calendar with a unique name and IANA timezone (e.g., "America/New_York").
* `edit calendar --name <name> --property <name|timezone> <new-value>`
    * Changes the `name` or `timezone` of an existing calendar.
* `use calendar --name <name>`
    * Sets the active calendar context. **Must be run before any event commands.**

## Event Copying
* `copy event <eventName> on <start> --target <calName> to <newStart>`
    * Copies one event from the active calendar to a target calendar at a new start time (in the target's timezone).
* `copy events on <date> --target <calName> to <newDate>`
    * Copies all events on a specific date to a new date on the target calendar, automatically converting timezones.
* `copy events between <date> and <date> --target <calName> to <newDate>`
    * Copies all events in an inclusive date range to a new start date on the target calendar.

## Notes
* If copying events from a recurring series, only the instances within the specified range are copied, and they retain their series status in the new calendar.
* If a copied event conflicts with an existing event in the target calendar (same subject, start, and end), it will be skipped and a warning will be displayed.

----

# Understanding the GUI Mode


## Using the GUI

Below is a bullet-point guide describing how to perform each required operation via the GUI.

## 1. Navigating the Calendar
* The main view shows a month grid (1–31) and the current month.
* Use ```Next Month``` and ```Previous Month``` buttons to navigate.

## 2. Working With Calendars
* A dropdown displays all available calendars.
* Selecting a calendar switches the active calendar.
* A ```New Calendar``` option allows creating a new calendar:
    * Provide a name
    * Provide a IANA timezone (e.g., America/New_York) where default is America/New_York
* The currently active calendar is always visible through the dropdown selection

## 3. Viewing Events
* Events are visible on the calendar date.
* Click on an event to view/edit its timings.
* Events are shown in the calendar's timezone.

## 4. Creating Events
* Click ```Create Event```.
* Enter:
    * Event name
    * Start time
    * End time
    * Optional:
        * Recurrence weekdays (checkboxes)
        * Recurrence limit:
            * fixed number of repetitions
            * OR end date
* Click ```Save``` to add the event to the active calendar.

## 5. Editing Events
* Click on an event to open the editable event dialog box.
* Modify any event fields.
* For recurring events, choose:
    * Edit this instance only
    * Edit all future occurrences
    * Edit all occurrences in the series
* Save changes.

## 6. Error Handling
The GUI will show clear messages for invalid times, end time before start time, missing event names, invalid timezone, editing a non-existent event, and attempting actions with no active calendar. Messages are user-friendly and do not expose implementation details.

---

## GUI Features Summary

* Create calendars with a timezone.
* Select active calendar.
* Default calendar is provided automatically using system timezone.
* Month view with date selection.
* Create single or recurring events.
* Edit single or multiple events.
* Navigate months forward/backward.
* Display errors gracefully.

-------------------------------------------------------------

## Sample Walkthrough for Calendar and Event Creation using GUI

![](res/Calendar_GUI_Monthly_View.png "Monthly View")

![](res/Calendar_GUI_New_Calendar_Dialog.png "New_Cal_Dialog_Box")

![](res/Calendar_GUI_Event_Series_Dialog.png "Event_Series_Dialog")

![](res/Calendar_GUI_Event_Dialog_Box.png "Single_Event_Dialog")

![](res/Calendar_GUI_Final_Events_Added_View.png "Events_Added_View")

-------------------------------------------------------------
