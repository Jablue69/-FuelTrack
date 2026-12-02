# 1. Project Title

**FuelTrack: A Smart Fuel Consumption Monitoring and Management System**

Monitoring fuel usage, computing efficiency, and managing expenses through an organized console and graphical (Swing) application.

---

# 2. Project Description

FuelTrack is a Java-based fuel consumption monitoring and management system (package `fueltrack`). It comes in **two versions that share the same code and the same data file**:

- **Console version** (`Main.java`): a text menu.
- **Graphical version** (`GuiMain.java`): a Swing window with tabs, a records table, and an add-record form.

It allows users to record each fuel-up with input validation and automatically computes fuel efficiency (km/L), cost per kilometer, and price per liter for every trip.

The system also generates reports with totals and averages, compares fuel types and gas stations, and summarizes distance, fuel, and cost per month. All records are stored in a CSV file (`fuel_data.csv`) so data is kept between uses, aiming to make fuel expense tracking more accurate, organized, and accessible.

---

# 3. Problem Being Addressed

Many Filipino motorists, commuters, and drivers spend a large part of their budget on fuel, and pump prices change often. Most of them track fuel by memory or by writing in a notebook, which makes it easy to lose records and make mistakes. Without clear numbers, they cannot tell how efficient their vehicle is, how much each kilometer costs, which station gives the best price, or which month was the most expensive.

### Who experiences this problem?

- Private vehicle and motorcycle owners who need to track each fill-up and check their km/L, spending, and monthly fuel costs.
- Drivers and delivery riders (tricycle, jeepney, and delivery services) who depend on fuel every day and need to track daily fuel expenses and compare stations.

### What are the current pain points or gaps?

- Difficulty telling how efficient a vehicle is (km/L) and how much each kilometer costs.
- Easy to lose records and make mistakes when tracking by memory or writing in a notebook.
- Lack of clear comparisons between fuel types and stations to find the cheapest or most efficient fuel.
- Difficulty knowing which station gives the best price or which month was the most expensive without clear numbers.

### Why is it worth solving?

Fuel is a major recurring expense, and knowing the real cost and efficiency helps people save money and notice problems with their vehicle early. FuelTrack solves this by recording each fuel-up and calculating the results automatically.

---

# 4. Project Objectives

### General Objective

To develop a Java-based application that records a vehicle's fuel usage and automatically computes its fuel efficiency and costs, so users can monitor and manage their fuel consumption.

### Specific Objectives

1. Record each fuel-up (date, distance, fuel used, cost, fuel type, and station) with input validation.
2. Compute fuel efficiency (km/L), cost per kilometer, and price per liter for each trip.
3. Generate a report with totals and averages, and compare fuel types and stations.
4. Summarize distance, fuel, and cost per month.
5. Store the records in a CSV file so the data is kept between uses, and let users delete records they no longer need.
6. Provide both a console menu and a graphical window (Swing) that use the same records and reports.
7. Apply object-oriented programming concepts in the design of the system.

---

# 5. Target Users

| Target User | How They Will Use the System |
| --- | --- |
| **Private vehicle and motorcycle owners** | Record each fill-up and check their km/L, spending, and monthly fuel costs. |
| **Drivers and delivery riders (tricycle, jeepney, delivery)** | Track daily fuel expenses and compare stations to find the cheapest or most efficient fuel. |

---

# 6. Main Features

| Feature | Console Version | Graphical Version |
| --- | --- | --- |
| **Add Fuel Record**: enter the date, distance, fuel used, cost, fuel type, and station. Input is validated and saved automatically to `fuel_data.csv`. | Menu option 1 | **Records** tab, "Add Record" form (fuel type and station are drop-downs, and you can also type your own) |
| **View Records**: show all records in date order. | Menu option 2 | **Records** tab, table (with a km/L column) |
| **Delete Records**: delete one record, a range, or several records after confirmation. | Menu option 7 (`3`, `1-3`, `1,3,6`, or `all`) | Select rows in the table (Ctrl/Shift+click, Ctrl+A for all), then **Delete Selected** |
| **Efficiency Calculation**: show km/L, cost per kilometer, and price per liter for every trip. | Menu option 3 | **Efficiency** tab |
| **Fuel Report**: show total distance, fuel, and cost, average efficiency, and a comparison by fuel type and station (lowest price per liter and best km/L). | Menu option 4 | **Report** tab |
| **Monthly Summary**: group records by month and show trips, distance, fuel, cost, and km/L, with the most and least expensive months. | Menu option 5 | **Monthly Summary** tab |
| **Load Sample Data**: add six sample records for testing. | Menu option 6 | **Load Sample Data** button |

Other highlights:

- Invalid lines in the CSV file are skipped (and counted) instead of crashing the program.
- The console and the graphical versions read and write the same `fuel_data.csv`.
- `SelfTest.java` runs automatic checks on the program.

---

# 7. Technologies Used

| Category | Technology |
| --- | --- |
| **Programming Language** | Java (Java 8 or newer) |
| **User Interface** | Console menu (`Scanner`) and Java Swing (`JFrame`, `JTabbedPane`, `JTable`, `JTextArea`) |
| **Data Storage** | CSV file (`fuel_data.csv`) |
| **Collections & Grouping** | ArrayList, TreeMap, TreeSet, and arrays (`String[]`, `Report[]`) |
| **Date Handling** | `java.time` (`LocalDate`, `YearMonth`) |
| **Version Control & Documentation** | GitHub repository |

---

# 8. Team Members and Roles

**Team Name:** Alagad ni Elle | **Section:** BSIT - 2111

| Name | SR-Code | GitHub Username | Assigned Task/Role |
| --- | --- | --- | --- |
| **Dimaano, Carl** | 25-02223 | 25-02223 | _(add role)_ |
| **Faderagao, Michelle** | 25-03698 | elleng24 | _(add role)_ |
| **Godoy, Roderick Jr.** | 25-05347 | Rodzein | _(add role)_ |
| **Maulion, John Jared** | 25-09602 | Jablue69 | _(add role)_ |

---

# 9. OOP Concepts Demonstrated

## Summary

| Concept | Where It Is Applied | Explanation |
| --- | --- | --- |
| **Classes and Objects** | `FuelRecord`, `FuelRepository`, `Stats`, `FuelApp`, `ConsoleInput`, `SelectionParser`, `InvalidRecordException`, `Report`, `EfficiencyReport`, `SummaryReport`, `MonthlyReport`, `FuelGui`, `Main`, `GuiMain` | Each fuel-up is a `FuelRecord` object, while repository management, statistics, menu flow, console input, selection parsing, exceptions, reports, the window, and program entry are organized into dedicated classes. |
| **Methods** | `efficiency()`, `costPerKm()`, `pricePerLiter()`, `toCsv()`, `fromCsv()`, `compareTo()`, `toString()`, `load()`, `add()`, `addAll()`, `removeAll()`, `getAll()`, `print()`, `getTitle()`, `build()`, `groupBy()`, `run()`, `addRecord()`, `viewRecords()`, `deleteRecord()`, `loadSampleData()`, `refreshAll()`, `deleteSelected()` | Each class has its own methods to perform specific calculations, CSV file handling, report building, input handling, user menu actions, and window updates. |
| **Encapsulation** | `FuelRecord`, `FuelRepository`, `Stats`, `FuelGui` | Fields are private and accessed through getters. `FuelRecord` validates its data in the constructor, and the record list is shared as a read-only view. |
| **Inheritance** | `EfficiencyReport`, `SummaryReport`, `MonthlyReport` extending `Report`; `InvalidRecordException` extending `Exception`; `FuelGui` extending `JFrame` | The three reports extend the abstract class `Report`, the custom exception extends `Exception`, and the window extends Swing's `JFrame`. |
| **Polymorphism** | `EfficiencyReport`, `SummaryReport`, `MonthlyReport`, `Report[]`, `FuelRecord` | Each report overrides `getTitle()` and `build()`, and the program calls the same `print()` on all of them (through one `Report[]` array in the console and `Report` variables in the GUI). `FuelRecord` overrides `toString()` and implements `Comparable` to sort by date. |
| **Abstraction** | `Report` | `Report` is an abstract class whose `print()` method follows the same steps for every report, while each child class supplies its own title and content. |
| **Exception Handling** | `InvalidRecordException`, try/catch in `ConsoleInput`, `FuelRepository`, `SelectionParser`, `FuelGui` | The custom `InvalidRecordException` rejects invalid records, and try/catch handles bad numbers, bad dates, invalid menu choices, invalid selections, and file errors so the program does not crash. The GUI shows these errors in message dialogs. |
| **Arrays / Data Handling** | `String[]`, `Report[]`, `ArrayList`, `TreeMap`, `TreeSet`, `fuel_data.csv` | `String[]` holds fuel types and stations, `Report[]` holds the reports, `ArrayList` stores the records, `TreeMap` and `TreeSet` handle grouping and selection, and data is saved in a CSV file. |

## The 4 Pillars of OOP, with the Code

### 1. Encapsulation

Data is hidden inside the class (`private final` fields), validated before it is stored, and only exposed through getters or a read-only view.

**`FuelRecord.java`: private fields, validation in the constructor, and getters**

```java
public class FuelRecord implements Comparable<FuelRecord> {
    private final LocalDate date;
    private final double distance;
    private final double fuel;
    private final double cost;
    private final String fuelType;
    private final String station;

    public FuelRecord(LocalDate date, double distance, double fuel, double cost,
                      String fuelType, String station) throws InvalidRecordException {
        if (date == null) {
            throw new InvalidRecordException("Date is required.");
        }
        if (!Double.isFinite(distance) || distance <= 0) {
            throw new InvalidRecordException("Distance must be greater than 0.");
        }
        // ... same kind of checks for fuel and cost ...
        this.date = date;
        this.distance = distance;
        // ...
    }

    public LocalDate getDate()  { return date; }
    public double getDistance() { return distance; }
    public double getFuel()     { return fuel; }
    public double getCost()     { return cost; }
}
```

**`FuelRepository.java`: the list is private and only a read-only view is shared**

```java
private final List<FuelRecord> records = new ArrayList<>();

/** Read-only view, so outside code cannot change the list directly. */
public List<FuelRecord> getAll()  { return Collections.unmodifiableList(records); }
```

**`Stats.java`: private totals that can only change through `add()`**

```java
public class Stats {
    private int trips;
    private double distance;
    private double fuel;
    private double cost;

    public void add(FuelRecord r) {
        trips++;
        distance += r.getDistance();
        fuel += r.getFuel();
        cost += r.getCost();
    }
}
```

### 2. Inheritance

A child class reuses the code of a parent class using `extends`.

**`SummaryReport.java`: extends the abstract `Report`** (`EfficiencyReport` and `MonthlyReport` do the same)

```java
public class SummaryReport extends Report {

    @Override
    protected String getTitle() {
        return "FUEL REPORT";
    }

    @Override
    protected void build(List<FuelRecord> records) {
        // uses the inherited helpers printf() and groupBy()
        printComparison("BY FUEL TYPE", groupBy(records, FuelRecord::getFuelType));
    }
}
```

**`InvalidRecordException.java`: extends `Exception`**

```java
public class InvalidRecordException extends Exception {
    public InvalidRecordException(String message) {
        super(message);
    }
}
```

**`FuelGui.java`: the window extends Swing's `JFrame`**

```java
public class FuelGui extends JFrame {
    public FuelGui() {
        super("Fuel Consumption Monitoring System");
        // ...
    }
}
```

### 3. Polymorphism

The same method call behaves differently depending on the object, and one variable type can hold many different objects.

**`FuelApp.java`: one `Report[]` array holds three different reports, and the same `print()` is called on each**

```java
private final Report[] reports = {
    new EfficiencyReport(),
    new SummaryReport(),
    new MonthlyReport()
};

// in the menu:
case "3": reports[0].print(repository.getAll()); break;   // efficiency
case "4": reports[1].print(repository.getAll()); break;   // summary
case "5": reports[2].print(repository.getAll()); break;   // monthly
```

**`FuelGui.java`: the same `show()` method works for every report**

```java
private final Report efficiencyReport = new EfficiencyReport();
private final Report summaryReport = new SummaryReport();
private final Report monthlyReport = new MonthlyReport();

show(efficiencyArea, efficiencyReport);
show(summaryArea, summaryReport);
show(monthlyArea, monthlyReport);
```

**Method overriding: each report supplies its own `getTitle()` and `build()`**

```java
// EfficiencyReport.java
@Override protected String getTitle() { return "EFFICIENCY PER TRIP"; }

// MonthlyReport.java
@Override protected String getTitle() { return "MONTHLY SUMMARY"; }
```

**`FuelRecord.java`: overrides `toString()` and `compareTo()`**

```java
@Override
public String toString() {
    return String.format(Locale.US,
            "Date: %s | Distance: %.2f km | Fuel: %.2f L | Cost: PHP %.2f | %s | %s",
            date, distance, fuel, cost, fuelType, station);
}

@Override
public int compareTo(FuelRecord other) {
    return this.date.compareTo(other.date);   // sorts records by date
}
```

### 4. Abstraction

The abstract class `Report` defines **what** every report must do, and the child classes decide **how**.

**`Report.java`: abstract methods plus a template method**

```java
public abstract class Report {

    /** Each child report provides its own title. */
    protected abstract String getTitle();

    /** Each child report provides its own content. */
    protected abstract void build(List<FuelRecord> records);

    /** Template method: the same steps for every report. */
    public final void print(List<FuelRecord> records) {
        System.out.println();
        if (records.isEmpty()) {
            System.out.println(getEmptyMessage());
            return;
        }
        System.out.println("===== " + getTitle() + " =====");
        build(records);
    }
}
```

---

# 10. Instructions for Running the Program

### Prerequisites

- JDK (Java Development Kit, Java 8 or newer) installed, so that `javac` and `java` work.
- The project folder structure below.

```
FuelTrack/
`-- src/
    `-- fueltrack/
        |-- Main.java          console version
        |-- GuiMain.java       graphical version
        |-- SelfTest.java      automatic checker
        |-- app/               FuelApp, ConsoleInput, SelectionParser
        |-- data/              FuelRepository
        |-- exception/         InvalidRecordException
        |-- model/             FuelRecord, Stats
        |-- report/            Report, EfficiencyReport, SummaryReport, MonthlyReport
        `-- gui/               FuelGui (the window)
```

### Option A: Visual Studio Code

1. Install a JDK and the **Extension Pack for Java** (Extensions tab, Ctrl+Shift+X).
2. File > Open Folder... and choose the `FuelTrack` folder.
3. Open `src/fueltrack/GuiMain.java` and click **Run** above `main`. The window may open behind VS Code, so check the taskbar.

`Main.java` (console) and `SelfTest.java` run the same way. The console version needs keyboard input, so if typing does not work when you press Run, use the terminal commands below.

### Option B: Terminal

Open the terminal inside the `FuelTrack` folder.

**Windows PowerShell**

```
javac -d bin (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp bin fueltrack.GuiMain
```

**Mac / Linux**

```
javac -d bin $(find src -name "*.java")
java -cp bin fueltrack.GuiMain
```

Replace `fueltrack.GuiMain` with:

- `fueltrack.Main` for the console menu
- `fueltrack.SelfTest` to run the automatic checks

### How to use

**Graphical version**

1. The window opens and loads the saved records from `fuel_data.csv`.
2. In the **Records** tab, fill in the form (date, distance, fuel used, cost, fuel type, station) and click **Add Record** (or press Enter in the Cost box).
3. To delete, select one or more rows in the table and click **Delete Selected**, then confirm.
4. Open the **Efficiency**, **Report**, and **Monthly Summary** tabs to see the results. They update automatically.
5. Click **Load Sample Data** to add six test records.

**Console version**

1. The program loads saved records from `fuel_data.csv` and opens the Main Menu (1. Add Record, 2. View Records, 3. Calculate Efficiency, 4. Generate Report, 5. Monthly Summary, 6. Load Sample Data, 7. Delete Record, 0. Exit).
2. Select an operation (0-7), enter the required information, follow the validation prompts if needed, and return to the Main Menu or choose 0 to Exit.

### Data file

Records are saved in `fuel_data.csv` in the folder you run the program from. The console and graphical versions use the same file, so run both from the `FuelTrack` folder if you want them to share the same data.

The graphical version needs a desktop screen. It will not work in online compilers.

---

# 11. Sample Screenshots

**Main Menu & Menu Validation (console):**

_[Add screenshot of the Main Menu and invalid choice prompt]_

**Add Fuel Record & Input Validation (console):**

_[Add screenshot of adding a record and date/input validation]_

**View & Delete Records (console):**

_[Add screenshot of viewing records and deleting by single, range, or list]_

**Efficiency, Fuel Report & Monthly Summary (console):**

_[Add screenshot of generated reports]_

**Graphical Version: Records tab (add form, table, delete):**

_[Add screenshot of the Records tab with the Add Record form and table]_

**Graphical Version: Efficiency, Report & Monthly Summary tabs:**

_[Add screenshot of the report tabs]_

---

# 12. Known Limitations

- Records can be added and deleted, but not edited.
- Supports one vehicle only.
- No charts or graphs (reports are shown as text, in the console and in the GUI).
- The graphical version needs a desktop screen and does not work in online compilers.
- No live fuel prices from the internet.
- No user accounts or login.

---

# 13. Future Improvements

- Add support for editing existing fuel records.
- Support multiple vehicles and profiles.
- Add visual charts (for example, efficiency or monthly cost graphs) to the graphical version.

---

# 14. Project Contributors

- Dimaano, Carl (25-02223)
- Faderagao, Michelle (25-03698)
- Godoy, Roderick Jr. (25-05347)
- Maulion, John Jared (25-09602)
