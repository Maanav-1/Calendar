# Project Design Changes 

## Design Changes

The following changes were made to the original text-based design to support the Graphical User Interface:

* **Dedicated GUI Controller (`CalendarGuiController`)**
    * **Justification:** We created a separate controller for the GUI instead of reusing the existing `CalendarController`. The original controller relies on parsing text streams, whereas the GUI operates on event listeners and object data. Separating them adheres to the Single Responsibility Principle and avoids cluttering the text controller with Swing logic.

* **Bypassing Command Classes for GUI Actions**
    * **Justification:** The text-based system uses specific Command classes (e.g., `EditCommand`, `CreateCommand`) that parse string arguments. For the GUI, we chose to have the `CalendarGuiController` call Model methods directly (e.g., `model.addEvent()`). Reusing the Command classes would have required converting GUI objects back into "command strings" to be parsed again, which is inefficient.

* **Implementation of the `Features` Interface**
    * **Justification:** To implement a clean Callback pattern. The View does not call the Controller directly; instead, it calls methods on a `Features` interface. This decouples the View from the specific Controller implementation, allowing the View to report user actions (like "save event") without knowing how they are processed.

* **Model Data Exposure (`getCalendarNames`)**
    * **Justification:** The text interface allowed users to type any calendar name. The GUI requires a `JComboBox` (dropdown) to let users select existing calendars. We extended the `InterfaceCalendarManager` to expose `getCalendarNames()`, allowing the View to populate these selection lists dynamically.

* **Runtime Strategy in `CalendarRunner`**
    * **Justification:** The entry point (`main`) was modified to detect command-line arguments. It now acts as a Strategy selector, instantiating either the GUI stack or the Text/Headless stack at runtime, allowing a single JAR file to support all modes of operation.

## Feature Status

### Working Features
* **Calendar Management:** Creating new calendars and switching between them using the GUI dropdown.
* **Event Creation:** Creating single events and recurring series (Weekly patterns).
* **Timezone Support:**  Full support for creating calendars in different time zones.
* **Editing:** Full support for `Single Instance`, `All Following`, and `Entire Series` edit scopes.
* **Conflict Detection:** The system correctly identifies overlapping events and prevents invalid edits with a popup error.

### Features Not Implemented 
* **GUI Export Trigger:** While the export logic exists in the backend (`ExportCommand`), there is no button on the GUI toolbar to trigger an export.
* **Alternative Views:** The GUI supports **Month View** only; Weekly and Daily views are not implemented.