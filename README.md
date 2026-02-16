# Java Calendar System

A robust, multi-interface calendar application built using the Model-View-Controller (MVC) architectural pattern. This project was developed as part of the Programming Design Paradigms coursework to demonstrate clean code principles and design patterns.

## Features

### Core Functionality

* **Event Management**: Create, edit, and delete calendar events with specific titles, times, and locations.
* **Recurrence Engine**: Support for recurring event series (daily, weekly, monthly, yearly) using customizable recurrence rules.
* **Conflict Detection**: Built-in logic to identify and prevent overlapping events.
* **Persistence**: Create and manage multiple distinct calendars within the system.

### Interfaces

* **Graphical User Interface (GUI)**: A Java Swing-based desktop application providing a monthly view, event dialogs, and interactive scheduling.
* **Command Line Interface (CLI)**: A text-based interface for managing the calendar via a structured command language.
* **Batch Processing**: Ability to execute calendar commands from input files.

### Data Portability

* **CSV Export**: Export calendar data to a standard comma-separated format.
* **iCal Integration**: Generate `.ics` files for compatibility with external platforms like Google Calendar or Outlook.

## Tech Stack

* **Language**: Java
* **Framework**: Java Swing (GUI)
* **Build Tool**: Gradle
* **Testing**: JUnit 5
* **Design Pattern**: Model-View-Controller (MVC)

## Project Structure

* `src/main/java/calendar/model`: Core business logic, event entities, and recurrence rules.
* `src/main/java/calendar/view`: GUI components (Swing) and console output handlers.
* `src/main/java/calendar/controller`: Command parsing logic and synchronization between model and view.
* `src/main/java/calendar/export`: Implementation of CSV and iCal exporters.

## Setup and Usage

### Prerequisites

* Java 11 or higher
* Gradle

### Running the Application

To launch the calendar (defaults to GUI mode):

```bash
./gradlew run

```

### Running Tests

```bash
./gradlew test

```

## Architecture Notes

The project strictly adheres to the MVC pattern to ensure a clean separation of concerns. The Model remains agnostic of the display logic, allowing the application to toggle seamlessly between the Graphical and Console views through the Controller.
