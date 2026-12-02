package fueltrack.app;

import fueltrack.data.FuelRepository;
import fueltrack.exception.InvalidRecordException;
import fueltrack.model.FuelRecord;
import fueltrack.report.EfficiencyReport;
import fueltrack.report.MonthlyReport;
import fueltrack.report.Report;
import fueltrack.report.SummaryReport;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * The menu and the main program loop.
 * OOP: Class/Object, Polymorphism (Report[] array), Arrays.
 *
 * LOOK HERE IF: a menu option does the wrong thing, or you want to add a menu option,
 *               fuel type, or station to the choices.
 */
public class FuelApp {
    private static final String DATA_FILE = "fuel_data.csv";
    private static final String[] FUEL_TYPES = {"Unleaded", "Premium", "Diesel"};
    private static final String[] STATIONS = {"Petron", "Shell", "Caltex", "Phoenix", "Seaoil", "Other"};

    private final FuelRepository repository = new FuelRepository(DATA_FILE);
    private final ConsoleInput input = new ConsoleInput();

    // Polymorphism: one array holds different reports, and the same print() works for each.
    private final Report[] reports = {
        new EfficiencyReport(),
        new SummaryReport(),
        new MonthlyReport()
    };

    // ---------- main loop ----------

    public void run() {
        repository.load();
        if (repository.getSkippedLines() > 0) {
            System.out.println("Warning: " + repository.getSkippedLines()
                    + " invalid line(s) in the file were skipped.");
        }

        while (true) {
            printMenu();
            String choice = input.ask("Enter choice: ");
            if (choice == null) break; // input ended

            switch (choice) {
                case "1": addRecord(); break;
                case "2": viewRecords(); break;
                case "3": reports[0].print(repository.getAll()); break;
                case "4": reports[1].print(repository.getAll()); break;
                case "5": reports[2].print(repository.getAll()); break;
                case "6": loadSampleData(); break;
                case "7": deleteRecord(); break;
                case "0":
                    System.out.println("Goodbye!");
                    return;
                default:
                    System.out.println("Invalid choice. Please enter 0-7.");
            }
        }
        System.out.println("\nGoodbye!");
    }

    private void printMenu() {
        System.out.println("\n===== FUEL CONSUMPTION MONITORING SYSTEM =====");
        System.out.println("1. Add Record");
        System.out.println("2. View Records");
        System.out.println("3. Calculate Efficiency");
        System.out.println("4. Generate Report");
        System.out.println("5. Monthly Summary");
        System.out.println("6. Load Sample Data");
        System.out.println("7. Delete Record");
        System.out.println("0. Exit");
    }

    // ---------- features ----------

    private void addRecord() {
        System.out.println("\n--- ADD RECORD ---");
        LocalDate date = input.askDate();
        if (date == null) return;
        Double distance = input.askNumber("Distance (km)", true);
        if (distance == null) return;
        Double fuel = input.askNumber("Fuel Used (L)", true);
        if (fuel == null) return;
        Double cost = input.askNumber("Cost (PHP)", false);
        if (cost == null) return;
        String type = input.askChoice("Fuel Type", FUEL_TYPES);
        if (type == null) return;
        String station = input.askChoice("Station", STATIONS);
        if (station == null) return;

        try {
            repository.add(new FuelRecord(date, distance, fuel, cost, type, station));
            System.out.println("Record added successfully!");
        } catch (InvalidRecordException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }

    private void viewRecords() {
        System.out.println("\n--- ALL RECORDS ---");
        if (repository.isEmpty()) {
            System.out.println("No records found.");
            return;
        }
        for (int i = 1; i <= repository.size(); i++) {
            System.out.println(i + ". " + repository.get(i)); // uses FuelRecord.toString()
        }
    }

    private void deleteRecord() {
        System.out.println("\n--- DELETE RECORD ---");
        if (repository.isEmpty()) {
            System.out.println("No records to delete.");
            return;
        }

        viewRecords();
        System.out.println("\nExamples: 3  |  1-3  |  1,3,6  |  1-3,5  |  all");

        while (true) {
            String text = input.ask("Enter record number(s) to delete (0 to cancel): ");
            if (text == null) return;
            if (text.equals("0")) {
                System.out.println("Delete cancelled.");
                return;
            }

            Set<Integer> selected;
            try {
                selected = text.equalsIgnoreCase("all")
                        ? SelectionParser.all(repository.size())
                        : SelectionParser.parse(text, repository.size());
            } catch (IllegalArgumentException ex) {
                System.out.println("Error: " + ex.getMessage());
                continue;
            }

            System.out.println("\nYou selected " + selected.size() + " record(s):");
            for (int n : selected) {
                System.out.println(n + ". " + repository.get(n));
            }

            String confirm = input.ask("Delete " + selected.size() + " record(s)? (y/n): ");
            if (confirm == null) return;

            if (confirm.equalsIgnoreCase("y") || confirm.equalsIgnoreCase("yes")) {
                repository.removeAll(selected);
                System.out.println(selected.size() + " record(s) deleted successfully!");
            } else {
                System.out.println("Delete cancelled.");
            }
            return;
        }
    }

    /** Handy for testing, or for online compilers where files are not kept between runs. */
    private void loadSampleData() {
        String[][] sample = {
            {"2026-09-05", "150", "11.5", "690", "Unleaded", "Petron"},
            {"2026-09-19", "180", "14.0", "840", "Unleaded", "Shell"},
            {"2026-10-03", "160", "12.0", "756", "Premium", "Shell"},
            {"2026-10-17", "200", "15.5", "1085", "Premium", "Caltex"},
            {"2026-11-02", "140", "10.0", "620", "Diesel", "Phoenix"},
            {"2026-11-20", "170", "13.0", "806", "Unleaded", "Petron"},
        };

        List<FuelRecord> list = new ArrayList<>();
        try {
            for (String[] s : sample) {
                list.add(new FuelRecord(LocalDate.parse(s[0]), Double.parseDouble(s[1]),
                        Double.parseDouble(s[2]), Double.parseDouble(s[3]), s[4], s[5]));
            }
        } catch (InvalidRecordException ex) {
            System.out.println("Error: " + ex.getMessage());
            return;
        }
        repository.addAll(list);
        System.out.println(list.size() + " sample records added.");
    }
}
