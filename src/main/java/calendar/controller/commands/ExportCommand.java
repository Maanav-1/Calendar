package calendar.controller.commands;

import calendar.export.CalendarExporter;
import calendar.export.ExporterFactory;
import calendar.model.CalendarEvent;
import calendar.model.InterfaceCalendarModel;
import calendar.view.InterfaceCalendarView;
import java.nio.file.Path;
import java.util.List;

/**
 * Command to handle exporting the calendar.
 */
public class ExportCommand implements CommandInterface {

  @Override
  public void execute(InterfaceCalendarModel model, InterfaceCalendarView view, List<String> args)
      throws Exception {
    if (args.size() != 2 || !args.get(0).equals("cal")) {
      throw new Exception("Usage: export cal <fileName.csv|fileName.ical>");
    }

    String fileName = args.get(1);


    CalendarExporter exporter = ExporterFactory.getExporter(fileName);

    List<CalendarEvent> allEvents = model.getAllEvents();


    Path absolutePath = exporter.export(allEvents, model, fileName);

    view.displayExportConfirmation(absolutePath.toString());
  }
}