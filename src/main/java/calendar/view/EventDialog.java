package calendar.view;

import calendar.controller.Features;
import calendar.model.CalendarEvent;
import calendar.model.EventLocation;
import calendar.model.EventStatus;
import calendar.model.InterfaceCalendarModel.EditScope;
import calendar.model.RecurrenceRule;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;

/**
 * A modal dialog used for creating new events or editing existing ones.
 * This dialog provides a form for users to input event details such as subject,
 * start/end times, location, status, and description. It also supports defining
 * recurrence rules for repeating events.
 */
public class EventDialog extends JDialog {

  private final JTextField subjectField;
  private final JTextField startDateField;
  private final JTextField startTimeField;
  private final JTextField endDateField;
  private final JTextField endTimeField;
  private final JTextField descriptionField;
  private final JComboBox<EventLocation> locationCombo;
  private final JComboBox<EventStatus> statusCombo;
  private final JCheckBox recurringCheck;
  private final JPanel recurrencePanel;
  private final JCheckBox[] dayCheckBoxes;
  private final JRadioButton repeatsForRadio;
  private final JRadioButton repeatsUntilRadio;
  private final JTextField repeatsValueField;
  private final JButton saveButton;
  private final JButton cancelButton;

  private final Features features;
  private final CalendarEvent originalEvent;
  private final ZoneId zoneId;
  private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
  private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

  /**
   * Constructs a new EventDialog.
   *
   * @param owner         The parent Frame that owns this dialog.
   * @param features      The Features controller interface used to trigger create or edit actions.
   * @param zoneId        The specific ZoneId context in which the event is being created/edited.
   * @param originalEvent The existing event to be edited, or null if creating a new event.
   * @param defaultDate   The default date to populate the start/end fields with.
   */
  public EventDialog(Frame owner, Features features, ZoneId zoneId,
                     CalendarEvent originalEvent, LocalDate defaultDate) {
    super(owner, originalEvent == null ? "Create Event" : "Edit Event", true);
    this.features = features;
    this.zoneId = zoneId;
    this.originalEvent = originalEvent;

    setLayout(new BorderLayout(10, 10));
    JPanel formPanel = new JPanel(new GridLayout(0, 2, 5, 5));
    formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

    subjectField = new JTextField();
    startDateField = new JTextField(defaultDate != null ? defaultDate.format(dateFormatter) : "");
    startTimeField = new JTextField("08:00");
    endDateField = new JTextField(defaultDate != null ? defaultDate.format(dateFormatter) : "");
    endTimeField = new JTextField("17:00");
    descriptionField = new JTextField();
    locationCombo = new JComboBox<>(EventLocation.values());
    statusCombo = new JComboBox<>(EventStatus.values());

    formPanel.add(new JLabel("Subject:"));
    formPanel.add(subjectField);
    formPanel.add(new JLabel("Start Date (dd-mm-yyyy):"));
    formPanel.add(startDateField);
    formPanel.add(new JLabel("Start Time (HH:MM):"));
    formPanel.add(startTimeField);
    formPanel.add(new JLabel("End Date (dd-mm-yyyy):"));
    formPanel.add(endDateField);
    formPanel.add(new JLabel("End Time (HH:MM):"));
    formPanel.add(endTimeField);
    formPanel.add(new JLabel("Description:"));
    formPanel.add(descriptionField);
    formPanel.add(new JLabel("Location:"));
    formPanel.add(locationCombo);
    formPanel.add(new JLabel("Status:"));
    formPanel.add(statusCombo);

    recurringCheck = new JCheckBox("Is Recurring?");
    recurrencePanel = new JPanel(new GridLayout(0, 1));
    recurrencePanel.setBorder(BorderFactory.createTitledBorder("Recurrence Rules"));

    JPanel daysPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    dayCheckBoxes = new JCheckBox[7];
    DayOfWeek[] days = {DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
        DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY, DayOfWeek.SUNDAY};
    for (int i = 0; i < 7; i++) {
      dayCheckBoxes[i] = new JCheckBox(days[i].name().substring(0, 1));
      daysPanel.add(dayCheckBoxes[i]);
    }
    recurrencePanel.add(daysPanel);

    final JPanel limitPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    repeatsForRadio = new JRadioButton("For (count):");
    repeatsUntilRadio = new JRadioButton("Until (dd-mm-yyyy):");
    ButtonGroup bg = new ButtonGroup();
    bg.add(repeatsForRadio);
    bg.add(repeatsUntilRadio);
    repeatsForRadio.setSelected(true);

    repeatsValueField = new JTextField(10);
    limitPanel.add(repeatsForRadio);
    limitPanel.add(repeatsUntilRadio);
    limitPanel.add(repeatsValueField);
    recurrencePanel.add(limitPanel);

    recurrencePanel.setVisible(false);
    recurringCheck.addActionListener(e -> {
      recurrencePanel.setVisible(recurringCheck.isSelected());
      pack();
    });

    if (originalEvent == null) {
      formPanel.add(recurringCheck);
    } else {
      formPanel.add(new JLabel(""));
    }

    add(formPanel, BorderLayout.CENTER);
    if (originalEvent == null) {
      add(recurrencePanel, BorderLayout.EAST);
    }

    JPanel buttonPanel = new JPanel();
    saveButton = new JButton("Save");
    cancelButton = new JButton("Cancel");
    buttonPanel.add(saveButton);
    buttonPanel.add(cancelButton);
    add(buttonPanel, BorderLayout.SOUTH);

    if (originalEvent != null) {
      populateFields();
    }

    saveButton.addActionListener(e -> onSave());
    cancelButton.addActionListener(e -> dispose());

    pack();
    setLocationRelativeTo(owner);
  }

  private void populateFields() {
    ZonedDateTime start = originalEvent.getStart().withZoneSameInstant(zoneId);
    final ZonedDateTime end = originalEvent.getEnd().withZoneSameInstant(zoneId);
    subjectField.setText(originalEvent.getSubject());
    startDateField.setText(start.format(dateFormatter));
    startTimeField.setText(start.format(timeFormatter));
    endDateField.setText(end.format(dateFormatter));
    endTimeField.setText(end.format(timeFormatter));
    descriptionField.setText(originalEvent.getDescription());
    locationCombo.setSelectedItem(originalEvent.getLocation());
    statusCombo.setSelectedItem(originalEvent.getStatus());
  }

  private void onSave() {
    try {
      String sub = subjectField.getText();
      LocalDate startDate = LocalDate.parse(startDateField.getText(), dateFormatter);
      LocalTime startTime = LocalTime.parse(startTimeField.getText(), timeFormatter);
      LocalDate endDate = LocalDate.parse(endDateField.getText(), dateFormatter);
      LocalTime endTime = LocalTime.parse(endTimeField.getText(), timeFormatter);

      ZonedDateTime start = LocalDateTime.of(startDate, startTime).atZone(zoneId);
      ZonedDateTime end = LocalDateTime.of(endDate, endTime).atZone(zoneId);

      CalendarEvent.CalendarEventBuilder builder =
          new CalendarEvent.CalendarEventBuilder(sub, start)
              .withEnd(end)
              .withDescription(descriptionField.getText())
              .withLocation((EventLocation) locationCombo.getSelectedItem())
              .withStatus((EventStatus) statusCombo.getSelectedItem());

      if (originalEvent == null) {
        if (recurringCheck.isSelected()) {
          Set<DayOfWeek> days = new HashSet<>();
          DayOfWeek[] dows = {DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
              DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY, DayOfWeek.SUNDAY};
          for (int i = 0; i < 7; i++) {
            if (dayCheckBoxes[i].isSelected()) {
              days.add(dows[i]);
            }
          }
          RecurrenceRule.Builder rule = new RecurrenceRule.Builder(days);

          if (repeatsForRadio.isSelected()) {
            rule.repeatsFor(Integer.parseInt(repeatsValueField.getText()));
          } else {
            rule.repeatsUntil(LocalDate.parse(repeatsValueField.getText(), dateFormatter));
          }
          features.createEventSeries(builder.build(), rule.build());
        } else {
          features.createEvent(builder.build());
        }
      } else {
        CalendarEvent updatedTemplate = builder.build();
        EditScope scope = EditScope.SINGLE_INSTANCE;

        if (originalEvent.isRecurringEvent()) {
          Object[] options = {"Single Instance", "All Following", "Entire Series"};
          int n = JOptionPane.showOptionDialog(this,
              "Apply changes to:",
              "Edit Scope",
              JOptionPane.YES_NO_CANCEL_OPTION,
              JOptionPane.QUESTION_MESSAGE,
              null,
              options,
              options[0]);

          if (n == 0) {
            scope = EditScope.SINGLE_INSTANCE;
          } else if (n == 1) {
            scope = EditScope.ALL_FOLLOWING;
          } else if (n == 2) {
            scope = EditScope.ENTIRE_SERIES;
          } else {
            return;
          }
        }

        features.editEvent(originalEvent, updatedTemplate, scope);
      }
      dispose();
    } catch (Exception ex) {
      JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Input Error",
          JOptionPane.ERROR_MESSAGE);
    }
  }
}