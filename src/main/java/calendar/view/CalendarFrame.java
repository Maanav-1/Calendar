package calendar.view;

import calendar.controller.Features;
import calendar.model.CalendarEvent;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * Main GUI Frame for the Calendar Application.
 */
public class CalendarFrame extends JFrame implements CalendarGuiView {

  private Features features;
  private final JLabel monthLabel;
  private final JPanel gridPanel;
  private final JComboBox<String> calendarSelector;
  private ZoneId currentZone = ZoneId.systemDefault();

  /**
   * Constructs the main Calendar window.
   */
  public CalendarFrame() {
    setTitle("Calendar Application");
    setSize(1000, 700);
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setLayout(new BorderLayout());


    final JPanel headerPanel = new JPanel(new BorderLayout());


    JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    controlPanel.add(new JLabel("Calendar:"));
    calendarSelector = new JComboBox<>();
    calendarSelector.addActionListener(e -> {
      if (features != null && calendarSelector.getSelectedItem() != null) {
        features.selectCalendar((String) calendarSelector.getSelectedItem());
      }
    });
    controlPanel.add(calendarSelector);

    JButton createCalBtn = new JButton("New Calendar");
    createCalBtn.addActionListener(e -> showCreateCalendarDialog());
    controlPanel.add(createCalBtn);

    JButton createEventBtn = new JButton("Create Event");
    createEventBtn.setBackground(new Color(100, 200, 100));
    createEventBtn.addActionListener(e -> {
      if (features != null) {

        new EventDialog(this, features, currentZone, null, LocalDate.now()).setVisible(true);
      }
    });
    controlPanel.add(createEventBtn);

    headerPanel.add(controlPanel, BorderLayout.WEST);


    final JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
    JButton prevBtn = new JButton("< Prev");
    prevBtn.addActionListener(e -> features.previousMonth());

    monthLabel = new JLabel("Month Year");
    monthLabel.setFont(monthLabel.getFont().deriveFont(20.0f));
    monthLabel.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));

    JButton nextBtn = new JButton("Next >");
    nextBtn.addActionListener(e -> features.nextMonth());

    navPanel.add(prevBtn);
    navPanel.add(monthLabel);
    navPanel.add(nextBtn);
    headerPanel.add(navPanel, BorderLayout.CENTER);

    add(headerPanel, BorderLayout.NORTH);


    gridPanel = new JPanel(new GridLayout(0, 7));
    add(new JScrollPane(gridPanel), BorderLayout.CENTER);


    JMenuBar menuBar = new JMenuBar();
    JMenu fileMenu = new JMenu("File");
    JMenuItem exitItem = new JMenuItem("Exit");
    exitItem.addActionListener(e -> System.exit(0));
    fileMenu.add(exitItem);
    menuBar.add(fileMenu);
    setJMenuBar(menuBar);
  }

  @Override
  public void addFeatures(Features features) {
    this.features = features;
  }

  @Override
  public void displayMonth(List<CalendarEvent> events, YearMonth yearMonth) {
    this.monthLabel.setText(yearMonth.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH)
        + " " + yearMonth.getYear());

    gridPanel.removeAll();


    String[] days = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
    for (String d : days) {
      JLabel header = new JLabel(d, SwingConstants.CENTER);
      header.setBorder(BorderFactory.createEtchedBorder());
      gridPanel.add(header);
    }

    LocalDate firstOfMonth = yearMonth.atDay(1);
    int dayOfWeek = firstOfMonth.getDayOfWeek().getValue();


    for (int i = 1; i < dayOfWeek; i++) {
      gridPanel.add(new JPanel());
    }

    int daysInMonth = yearMonth.lengthOfMonth();
    for (int day = 1; day <= daysInMonth; day++) {
      LocalDate currentDate = yearMonth.atDay(day);


      List<CalendarEvent> dayEvents = events.stream()
          .filter(e -> {

            LocalDate start = e.getStart().withZoneSameInstant(currentZone).toLocalDate();
            LocalDate end = e.getEnd().withZoneSameInstant(currentZone).toLocalDate();
            return !currentDate.isBefore(start) && !currentDate.isAfter(end);
          })
          .collect(Collectors.toList());

      DayPanel dayPanel = new DayPanel(currentDate, dayEvents);
      gridPanel.add(dayPanel);
    }

    gridPanel.revalidate();
    gridPanel.repaint();
  }

  public void setZoneId(ZoneId zone) {
    this.currentZone = zone;
  }

  @Override
  public void updateCalendarList(List<String> calendarNames, String activeCalendar) {
    calendarSelector.removeAllItems();
    for (String name : calendarNames) {
      calendarSelector.addItem(name);
    }
    calendarSelector.setSelectedItem(activeCalendar);
  }

  @Override
  public void displayError(String message) {
    JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
  }

  @Override
  public void makeVisible() {
    setVisible(true);
  }

  @Override
  public void refresh() {

    repaint();
  }

  private void showCreateCalendarDialog() {
    JTextField nameField = new JTextField();
    JTextField zoneField = new JTextField(ZoneId.systemDefault().toString());
    Object[] message = {
        "Name:", nameField,
        "Timezone:", zoneField
    };

    int option = JOptionPane.showConfirmDialog(null, message, "Create New Calendar",
        JOptionPane.OK_CANCEL_OPTION);
    if (option == JOptionPane.OK_OPTION) {
      try {
        features.createCalendar(nameField.getText(), ZoneId.of(zoneField.getText()));
      } catch (Exception e) {
        displayError(e.getMessage());
      }
    }
  }


  private class DayPanel extends JPanel {
    public DayPanel(LocalDate date, List<CalendarEvent> events) {
      setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
      setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
      setBackground(Color.WHITE);

      JLabel dateLabel = new JLabel(String.valueOf(date.getDayOfMonth()));
      dateLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
      add(dateLabel);

      for (CalendarEvent e : events) {
        JLabel eventLabel = new JLabel(e.getSubject());
        eventLabel.setOpaque(true);
        eventLabel.setBackground(new Color(220, 230, 255));
        eventLabel.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
        eventLabel.setAlignmentX(Component.LEFT_ALIGNMENT);


        eventLabel.addMouseListener(new MouseAdapter() {
          @Override
          public void mouseClicked(MouseEvent me) {
            new EventDialog(CalendarFrame.this, features, currentZone, e, null).setVisible(true);
          }
        });

        add(eventLabel);
      }


      addMouseListener(new MouseAdapter() {
        @Override
        public void mouseClicked(MouseEvent e) {
          if (e.getClickCount() == 2) {
            new EventDialog(CalendarFrame.this, features, currentZone, null, date).setVisible(true);
          }
        }
      });
    }
  }
}