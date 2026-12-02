package fueltrack.gui;

import fueltrack.data.FuelRepository;
import fueltrack.exception.InvalidRecordException;
import fueltrack.model.FuelRecord;
import fueltrack.report.EfficiencyReport;
import fueltrack.report.MonthlyReport;
import fueltrack.report.Report;
import fueltrack.report.SummaryReport;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

/**
 * The graphical window (Swing). It does the same jobs as the console menu:
 *
 *   Console menu option          ->  Where it is in the window
 *   1. Add Record                ->  "Records" tab, form at the top
 *   2. View Records              ->  "Records" tab, table
 *   3. Calculate Efficiency      ->  "Efficiency" tab
 *   4. Generate Report           ->  "Report" tab
 *   5. Monthly Summary           ->  "Monthly Summary" tab
 *   6. Load Sample Data          ->  "Load Sample Data" button
 *   7. Delete Record             ->  select rows in the table, then "Delete Selected"
 *
 * It reuses FuelRepository, FuelRecord and the Report classes unchanged, and it uses the
 * same fuel_data.csv file, so the console version and the GUI version share the same data.
 * OOP: Class/Object, Encapsulation, Polymorphism (the same print() works for every Report).
 *
 * LOOK HERE IF: a button or tab in the window behaves wrongly, the table shows wrong values,
 *               or you want to add a fuel type / station to the drop-down lists.
 */
public class FuelGui extends JFrame {
    private static final long serialVersionUID = 1L;

    private static final String DATA_FILE = "fuel_data.csv";
    private static final String[] FUEL_TYPES = {"Unleaded", "Premium", "Diesel"};
    private static final String[] STATIONS = {"Petron", "Shell", "Caltex", "Phoenix", "Seaoil", "Other"};
    private static final String[] COLUMNS = {
        "No.", "Date", "Distance (km)", "Fuel (L)", "Cost (PHP)", "Fuel Type", "Station", "km/L"
    };

    private final FuelRepository repository = new FuelRepository(DATA_FILE);

    // Polymorphism: the same print() method is used for every report.
    private final Report efficiencyReport = new EfficiencyReport();
    private final Report summaryReport = new SummaryReport();
    private final Report monthlyReport = new MonthlyReport();

    // ----- "Add Record" form -----
    private final JTextField dateField = new JTextField(LocalDate.now().toString(), 10);
    private final JTextField distanceField = new JTextField(8);
    private final JTextField fuelField = new JTextField(8);
    private final JTextField costField = new JTextField(8);
    private final JComboBox<String> typeBox = new JComboBox<>(FUEL_TYPES);
    private final JComboBox<String> stationBox = new JComboBox<>(STATIONS);

    // ----- Records table (not editable) -----
    private final DefaultTableModel tableModel = new DefaultTableModel(COLUMNS, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    // ----- Report tabs (read-only text) -----
    private final JTextArea efficiencyArea = createReportArea();
    private final JTextArea summaryArea = createReportArea();
    private final JTextArea monthlyArea = createReportArea();

    private final JLabel statusLabel = new JLabel(" ");

    public FuelGui() {
        super("Fuel Consumption Monitoring System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        buildLayout();
        loadData();
        refreshAll();

        setSize(980, 620);
        setMinimumSize(new Dimension(820, 520));
        setLocationRelativeTo(null); // center on screen
    }

    // =====================================================================
    // Building the window
    // =====================================================================

    private void buildLayout() {
        typeBox.setEditable(true);    // the user may also type their own fuel type
        stationBox.setEditable(true); // ...or their own station

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Records", buildRecordsTab());
        tabs.addTab("Efficiency", new JScrollPane(efficiencyArea));
        tabs.addTab("Report", new JScrollPane(summaryArea));
        tabs.addTab("Monthly Summary", new JScrollPane(monthlyArea));

        statusLabel.setBorder(BorderFactory.createEmptyBorder(4, 10, 6, 10));

        add(tabs, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);
    }

    private JPanel buildRecordsTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(buildForm(), BorderLayout.NORTH);
        panel.add(buildTable(), BorderLayout.CENTER);
        panel.add(buildButtons(), BorderLayout.SOUTH);
        return panel;
    }

    /** The "Add Record" form: a label above each input box. */
    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Add Record"));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(2, 6, 4, 6);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;

        addField(form, c, 0, "Date (YYYY-MM-DD)", dateField);
        addField(form, c, 1, "Distance (km)", distanceField);
        addField(form, c, 2, "Fuel Used (L)", fuelField);
        addField(form, c, 3, "Cost (PHP)", costField);
        addField(form, c, 4, "Fuel Type", typeBox);
        addField(form, c, 5, "Station", stationBox);

        JButton addButton = new JButton("Add Record");
        addButton.addActionListener(e -> addRecord());
        c.gridx = 6;
        c.gridy = 1;
        c.weightx = 0;
        form.add(addButton, c);

        // Pressing Enter in the last text box also adds the record.
        costField.addActionListener(e -> addRecord());
        return form;
    }

    private void addField(JPanel form, GridBagConstraints c, int column,
                          String label, java.awt.Component field) {
        c.gridx = column;
        c.gridy = 0;
        form.add(new JLabel(label), c);
        c.gridy = 1;
        form.add(field, c);
    }

    private JScrollPane buildTable() {
        table.setRowHeight(24);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        table.getTableHeader().setReorderingAllowed(false); // keeps row numbers = repository numbers

        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(SwingConstants.RIGHT);
        for (int column : new int[] {2, 3, 4, 7}) {
            table.getColumnModel().getColumn(column).setCellRenderer(right);
        }

        // Numbers are right-aligned; No., Date, Fuel Type and Station are centered.
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        for (int column : new int[] {0, 1, 5, 6}) {
            table.getColumnModel().getColumn(column).setCellRenderer(center);
        }
        table.getColumnModel().getColumn(0).setMaxWidth(55);

        return new JScrollPane(table);
    }

    private JPanel buildButtons() {
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));

        JButton deleteButton = new JButton("Delete Selected");
        deleteButton.setToolTipText("Select rows first. Ctrl+click or Shift+click for several, Ctrl+A for all.");
        deleteButton.addActionListener(e -> deleteSelected());

        JButton sampleButton = new JButton("Load Sample Data");
        sampleButton.addActionListener(e -> loadSampleData());

        buttons.add(deleteButton);
        buttons.add(sampleButton);
        return buttons;
    }

    private static JTextArea createReportArea() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13)); // keeps the report columns aligned
        area.setMargin(new Insets(10, 12, 10, 12));
        return area;
    }

    // =====================================================================
    // Features (each one matches an option of the console menu)
    // =====================================================================

    /** Loads fuel_data.csv when the window opens. */
    private void loadData() {
        String notes = capture(repository::load);
        String message = "Loaded " + repository.size() + " record(s) from " + DATA_FILE + ".";
        if (repository.getSkippedLines() > 0) {
            message += " Warning: " + repository.getSkippedLines() + " invalid line(s) in the file were skipped.";
        }
        setStatus(notes.isEmpty() ? message : notes + " " + message);
    }

    /** Option 1: read the form, validate, and add the record. */
    private void addRecord() {
        try {
            LocalDate date = parseDate(dateField.getText());
            double distance = parseNumber(distanceField.getText(), "Distance");
            double fuel = parseNumber(fuelField.getText(), "Fuel Used");
            double cost = parseNumber(costField.getText(), "Cost");

            // FuelRecord checks the rules (distance > 0, fuel > 0, cost >= 0, text not empty).
            final FuelRecord record = new FuelRecord(
                    date, distance, fuel, cost, comboText(typeBox), comboText(stationBox));

            String notes = capture(() -> repository.add(record));
            distanceField.setText("");
            fuelField.setText("");
            costField.setText("");
            distanceField.requestFocusInWindow();

            refreshAll();
            setStatus("Record added successfully!");
            showNotes(notes);
        } catch (InvalidRecordException | IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    /** Option 7: delete the rows selected in the table (after asking to confirm). */
    private void deleteSelected() {
        int[] rows = table.getSelectedRows();
        if (rows.length == 0) {
            JOptionPane.showMessageDialog(this,
                    "Select one or more records in the table first.\n"
                            + "(Ctrl+click or Shift+click for several, Ctrl+A for all.)",
                    "Delete Record", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Row 0 in the table is record number 1 in the repository.
        final Set<Integer> numbers = new TreeSet<>();
        for (int row : rows) {
            numbers.add(row + 1);
        }

        int answer = JOptionPane.showConfirmDialog(this,
                "Delete " + numbers.size() + " selected record(s)?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) {
            setStatus("Delete cancelled.");
            return;
        }

        String notes = capture(() -> repository.removeAll(numbers));
        refreshAll();
        setStatus(numbers.size() + " record(s) deleted successfully!");
        showNotes(notes);
    }

    /** Option 6: add six sample records (handy for testing). */
    private void loadSampleData() {
        String[][] sample = {
            {"2026-09-05", "150", "11.5", "690", "Unleaded", "Petron"},
            {"2026-09-19", "180", "14.0", "840", "Unleaded", "Shell"},
            {"2026-10-03", "160", "12.0", "756", "Premium", "Shell"},
            {"2026-10-17", "200", "15.5", "1085", "Premium", "Caltex"},
            {"2026-11-02", "140", "10.0", "620", "Diesel", "Phoenix"},
            {"2026-11-20", "170", "13.0", "806", "Unleaded", "Petron"},
        };

        final List<FuelRecord> list = new ArrayList<>();
        try {
            for (String[] s : sample) {
                list.add(new FuelRecord(LocalDate.parse(s[0]), Double.parseDouble(s[1]),
                        Double.parseDouble(s[2]), Double.parseDouble(s[3]), s[4], s[5]));
            }
        } catch (InvalidRecordException ex) {
            showError(ex.getMessage());
            return;
        }

        String notes = capture(() -> repository.addAll(list));
        refreshAll();
        setStatus(list.size() + " sample records added.");
        showNotes(notes);
    }

    // =====================================================================
    // Showing data
    // =====================================================================

    /** Redraws the table and all three report tabs from the repository. */
    private void refreshAll() {
        tableModel.setRowCount(0);
        int number = 1;
        for (FuelRecord r : repository.getAll()) {
            tableModel.addRow(new Object[] {
                number++,
                r.getDate(),
                two(r.getDistance()),
                two(r.getFuel()),
                two(r.getCost()),
                r.getFuelType(),
                r.getStation(),
                two(r.efficiency())
            });
        }

        show(efficiencyArea, efficiencyReport);
        show(summaryArea, summaryReport);
        show(monthlyArea, monthlyReport);
    }

    /**
     * The reports print to the console (System.out). Here we catch that text
     * and put it in the window instead, so the Report classes need no changes.
     */
    private void show(JTextArea area, Report report) {
        String text = capture(() -> report.print(repository.getAll()));
        area.setText(text.trim());
        area.setCaretPosition(0); // scroll back to the top
    }

    // =====================================================================
    // Small helpers
    // =====================================================================

    /** Runs the action and returns everything it printed to System.out. */
    private static String capture(Runnable action) {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream temporary = new PrintStream(buffer, true);
        System.setOut(temporary);
        try {
            action.run();
        } finally {
            temporary.flush();
            System.setOut(original); // always put the console back
        }
        return buffer.toString().trim();
    }

    private static LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(text.trim());
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Enter a valid date in YYYY-MM-DD format.");
        }
    }

    private static double parseNumber(String text, String label) {
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(label + " must be a number.");
        }
    }

    /** Reads the text of a drop-down, including a name the user typed by hand. */
    private static String comboText(JComboBox<String> box) {
        Object item = box.getEditor().getItem();
        return item == null ? "" : item.toString().trim();
    }

    private static String two(double value) {
        return String.format(Locale.US, "%.2f", value);
    }

    private void setStatus(String message) {
        statusLabel.setText(message);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Input Error", JOptionPane.ERROR_MESSAGE);
    }

    /** Shows messages printed by the repository (for example "could not save to file"). */
    private void showNotes(String notes) {
        if (!notes.isEmpty()) {
            JOptionPane.showMessageDialog(this, notes, "Note", JOptionPane.WARNING_MESSAGE);
        }
    }
}
