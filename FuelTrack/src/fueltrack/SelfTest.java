package fueltrack;

import fueltrack.data.FuelRepository;
import fueltrack.exception.InvalidRecordException;
import fueltrack.app.SelectionParser;
import fueltrack.model.FuelRecord;
import fueltrack.model.Stats;
import fueltrack.report.EfficiencyReport;
import fueltrack.report.MonthlyReport;
import fueltrack.report.Report;
import fueltrack.report.SummaryReport;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * Automatic checker. Run it after changing any code:
 *
 *     java -cp out fueltrack.SelfTest
 *
 * Every test prints PASS or FAIL. A FAIL also tells you WHICH FILE to open.
 */
public class SelfTest {

    private static int passed = 0;
    private static int failed = 0;

    private interface Check {
        void run() throws Exception;
    }

    // ---------- tiny test framework ----------

    private static void test(String name, String lookIn, Check check) {
        try {
            check.run();
            passed++;
            System.out.println("[PASS] " + name);
        } catch (Throwable t) {
            failed++;
            String why = t.getMessage() != null ? t.getMessage() : t.getClass().getSimpleName();
            System.out.println("[FAIL] " + name);
            System.out.println("       Problem : " + why);
            System.out.println("       Look in : " + lookIn);
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static void assertEquals(double expected, double actual, String what) {
        if (Math.abs(expected - actual) > 0.0001) {
            throw new AssertionError(what + ": expected " + expected + " but got " + actual);
        }
    }

    private static void assertEquals(Object expected, Object actual, String what) {
        if (!expected.equals(actual)) {
            throw new AssertionError(what + ": expected " + expected + " but got " + actual);
        }
    }

    /** Passes only if the code throws the given exception type. */
    private static void expectThrows(Class<? extends Throwable> type, Check check, String what) {
        try {
            check.run();
        } catch (Throwable t) {
            if (type.isInstance(t)) return;
            throw new AssertionError(what + ": expected " + type.getSimpleName()
                    + " but got " + t.getClass().getSimpleName());
        }
        throw new AssertionError(what + ": expected " + type.getSimpleName() + " but nothing was thrown");
    }

    private static FuelRecord rec(String date, double km, double liters, double cost,
                                  String type, String station) throws InvalidRecordException {
        return new FuelRecord(LocalDate.parse(date), km, liters, cost, type, station);
    }

    private static List<FuelRecord> sample() throws InvalidRecordException {
        List<FuelRecord> list = new ArrayList<>();
        list.add(rec("2026-09-05", 150, 10, 600, "Unleaded", "Petron"));
        list.add(rec("2026-09-19", 180, 12, 780, "Premium", "Shell"));
        list.add(rec("2026-10-03", 200, 10, 700, "Diesel", "Shell"));
        return list;
    }

    private static String capture(Runnable action) {
        PrintStream old = System.out;
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        System.setOut(new PrintStream(bytes, true));
        try {
            action.run();
        } finally {
            System.setOut(old);
        }
        return new String(bytes.toByteArray(), StandardCharsets.UTF_8);
    }

    // ---------- the tests ----------

    public static void main(String[] args) throws Exception {
        final String model = "model/FuelRecord.java";
        final String stats = "model/Stats.java";
        final String repo = "data/FuelRepository.java";
        final String parser = "app/SelectionParser.java";

        System.out.println("===== FUELTRACK SELF-TEST =====");

        System.out.println("\n-- FuelRecord (model) --");
        test("Calculations: km/L, cost per km, price per liter", model, () -> {
            FuelRecord r = rec("2026-01-01", 150, 10, 600, "Unleaded", "Petron");
            assertEquals(15.0, r.efficiency(), "efficiency");
            assertEquals(4.0, r.costPerKm(), "cost per km");
            assertEquals(60.0, r.pricePerLiter(), "price per liter");
        });
        test("Rejects distance = 0", model, () ->
                expectThrows(InvalidRecordException.class, () -> rec("2026-01-01", 0, 10, 600, "A", "B"), "distance 0"));
        test("Rejects fuel = 0", model, () ->
                expectThrows(InvalidRecordException.class, () -> rec("2026-01-01", 10, 0, 600, "A", "B"), "fuel 0"));
        test("Rejects negative cost", model, () ->
                expectThrows(InvalidRecordException.class, () -> rec("2026-01-01", 10, 5, -1, "A", "B"), "negative cost"));
        test("Rejects NaN / infinite numbers", model, () -> {
            expectThrows(InvalidRecordException.class, () -> rec("2026-01-01", Double.NaN, 5, 1, "A", "B"), "NaN");
            expectThrows(InvalidRecordException.class, () -> rec("2026-01-01", 10, Double.POSITIVE_INFINITY, 1, "A", "B"), "infinity");
        });
        test("Rejects empty fuel type / station", model, () -> {
            expectThrows(InvalidRecordException.class, () -> rec("2026-01-01", 10, 5, 1, "", "B"), "empty type");
            expectThrows(InvalidRecordException.class, () -> rec("2026-01-01", 10, 5, 1, "A", "  "), "blank station");
        });
        test("Commas in station name are removed (keeps CSV safe)", model, () ->
                assertEquals("My Station", rec("2026-01-01", 10, 5, 1, "A", "My,Station").getStation(), "station"));
        test("CSV: reads a 6-column line", model, () -> {
            FuelRecord r = FuelRecord.fromCsv("2026-02-03,100.0,8.0,500.0,Premium,Shell");
            assertEquals("Premium", r.getFuelType(), "fuel type");
            assertEquals("Shell", r.getStation(), "station");
            assertEquals(100.0, r.getDistance(), "distance");
        });
        test("CSV: reads an old 4-column line (type/station = Unknown)", model, () -> {
            FuelRecord r = FuelRecord.fromCsv("2026-02-03,100,8,500");
            assertEquals("Unknown", r.getFuelType(), "fuel type");
            assertEquals("Unknown", r.getStation(), "station");
        });
        test("CSV: rejects bad lines", model, () -> {
            expectThrows(InvalidRecordException.class, () -> FuelRecord.fromCsv("abc,1,2,3"), "bad date");
            expectThrows(InvalidRecordException.class, () -> FuelRecord.fromCsv("2026-01-01,x,2,3"), "bad number");
            expectThrows(InvalidRecordException.class, () -> FuelRecord.fromCsv("2026-01-01,1"), "too few columns");
        });
        test("CSV: toCsv() then fromCsv() gives the same record", model, () -> {
            FuelRecord a = rec("2026-05-06", 123.5, 9.25, 560.75, "Diesel", "Seaoil");
            FuelRecord b = FuelRecord.fromCsv(a.toCsv());
            assertEquals(a.toString(), b.toString(), "round trip");
        });
        test("Records sort by date (compareTo)", model, () -> {
            List<FuelRecord> list = new ArrayList<>();
            list.add(rec("2026-03-01", 1, 1, 1, "A", "B"));
            list.add(rec("2026-01-01", 1, 1, 1, "A", "B"));
            list.add(rec("2026-02-01", 1, 1, 1, "A", "B"));
            Collections.sort(list);
            assertEquals("2026-01-01", list.get(0).getDate().toString(), "first date");
            assertEquals("2026-03-01", list.get(2).getDate().toString(), "last date");
        });

        System.out.println("\n-- Stats (model) --");
        test("Totals and averages", stats, () -> {
            Stats s = new Stats();
            for (FuelRecord r : sample()) s.add(r);
            assertEquals(3.0, s.getTrips(), "trips");
            assertEquals(530.0, s.getDistance(), "distance");
            assertEquals(32.0, s.getFuel(), "fuel");
            assertEquals(2080.0, s.getCost(), "cost");
            assertEquals(530.0 / 32.0, s.efficiency(), "efficiency");
            assertEquals(2080.0 / 530.0, s.costPerKm(), "cost per km");
            assertEquals(2080.0 / 32.0, s.pricePerLiter(), "price per liter");
        });
        test("Empty Stats does not divide by zero", stats, () -> {
            Stats s = new Stats();
            assertEquals(0.0, s.efficiency(), "efficiency");
            assertEquals(0.0, s.costPerKm(), "cost per km");
            assertEquals(0.0, s.pricePerLiter(), "price per liter");
        });

        System.out.println("\n-- FuelRepository (data) --");
        final String testFile = "selftest_fuel.csv";
        Path testPath = Paths.get(testFile);
        Files.deleteIfExists(testPath);

        test("Add saves to file, and a new repository loads it back", repo, () -> {
            Files.deleteIfExists(testPath);
            FuelRepository a = new FuelRepository(testFile);
            a.add(rec("2026-01-01", 100, 8, 500, "Unleaded", "Petron"));
            FuelRepository b = new FuelRepository(testFile);
            b.load();
            assertEquals(1.0, b.size(), "records after reload");
        });
        test("Records stay in date order after add", repo, () -> {
            Files.deleteIfExists(testPath);
            FuelRepository a = new FuelRepository(testFile);
            a.add(rec("2026-03-01", 1, 1, 1, "A", "B"));
            a.add(rec("2026-01-01", 1, 1, 1, "A", "B"));
            assertEquals("2026-01-01", a.get(1).getDate().toString(), "first record");
        });
        test("removeAll deletes the correct records (e.g. 1 and 3)", repo, () -> {
            Files.deleteIfExists(testPath);
            FuelRepository a = new FuelRepository(testFile);
            a.addAll(Arrays.asList(
                    rec("2026-01-01", 1, 1, 1, "A", "B"),
                    rec("2026-02-01", 1, 1, 1, "A", "B"),
                    rec("2026-03-01", 1, 1, 1, "A", "B"),
                    rec("2026-04-01", 1, 1, 1, "A", "B")));
            a.removeAll(new TreeSet<>(Arrays.asList(1, 3)));
            assertEquals(2.0, a.size(), "records left");
            assertEquals("2026-02-01", a.get(1).getDate().toString(), "first left");
            assertEquals("2026-04-01", a.get(2).getDate().toString(), "second left");
        });
        test("Load skips invalid lines and counts them", repo, () -> {
            List<String> lines = Arrays.asList(
                    "date,distance,fuel,cost,fuelType,station",
                    "2026-01-01,100,8,500,Unleaded,Petron",
                    "garbage line",
                    "2026-02-01,0,5,100,Diesel,Shell");
            Files.write(testPath, lines, StandardCharsets.UTF_8);
            FuelRepository a = new FuelRepository(testFile);
            a.load();
            assertEquals(1.0, a.size(), "valid records");
            assertEquals(2.0, a.getSkippedLines(), "skipped lines");
        });
        test("getAll() is read-only", repo, () ->
                expectThrows(UnsupportedOperationException.class,
                        () -> new FuelRepository(testFile).getAll().add(null), "modifying getAll()"));
        Files.deleteIfExists(testPath);
        Files.deleteIfExists(Paths.get(testFile + ".tmp"));

        System.out.println("\n-- SelectionParser (delete input) --");
        test("\"3\" selects record 3", parser, () ->
                assertEquals(set(3), SelectionParser.parse("3", 6), "selection"));
        test("\"1-3\" selects 1, 2, 3", parser, () ->
                assertEquals(set(1, 2, 3), SelectionParser.parse("1-3", 6), "selection"));
        test("\"1,3,6\" and \"1, 3, 6\" select 1, 3, 6", parser, () -> {
            assertEquals(set(1, 3, 6), SelectionParser.parse("1,3,6", 6), "no spaces");
            assertEquals(set(1, 3, 6), SelectionParser.parse("1, 3, 6", 6), "with spaces");
        });
        test("\"1 - 2, 5\" (mixed) selects 1, 2, 5", parser, () ->
                assertEquals(set(1, 2, 5), SelectionParser.parse("1 - 2, 5", 6), "selection"));
        test("\"3-1\" (reversed) selects 1, 2, 3", parser, () ->
                assertEquals(set(1, 2, 3), SelectionParser.parse("3-1", 6), "selection"));
        test("Duplicates are counted once (\"1-3,2\")", parser, () ->
                assertEquals(set(1, 2, 3), SelectionParser.parse("1-3,2", 6), "selection"));
        test("all(4) selects 1 to 4", parser, () ->
                assertEquals(set(1, 2, 3, 4), SelectionParser.all(4), "selection"));
        test("Rejects out-of-range, text, zero, huge numbers, empty", parser, () -> {
            expectThrows(IllegalArgumentException.class, () -> SelectionParser.parse("7", 6), "7 of 6");
            expectThrows(IllegalArgumentException.class, () -> SelectionParser.parse("0", 6), "zero");
            expectThrows(IllegalArgumentException.class, () -> SelectionParser.parse("abc", 6), "text");
            expectThrows(IllegalArgumentException.class, () -> SelectionParser.parse("1--3", 6), "double dash");
            expectThrows(IllegalArgumentException.class, () -> SelectionParser.parse("99999999999", 6), "huge");
            expectThrows(IllegalArgumentException.class, () -> SelectionParser.parse("  ", 6), "empty");
        });

        System.out.println("\n-- Reports (report) --");
        test("EfficiencyReport prints km/L for each trip", "report/EfficiencyReport.java", () -> {
            String out = capture(() -> { try { new EfficiencyReport().print(sample()); } catch (InvalidRecordException e) { throw new IllegalStateException(e); } });
            assertTrue(out.contains("EFFICIENCY PER TRIP"), "title missing");
            assertTrue(out.contains("15.00 km/L"), "first trip should be 15.00 km/L");
            assertTrue(out.contains("2026-10-03"), "last trip missing");
        });
        test("SummaryReport prints totals and comparisons", "report/SummaryReport.java", () -> {
            String out = capture(() -> { try { new SummaryReport().print(sample()); } catch (InvalidRecordException e) { throw new IllegalStateException(e); } });
            assertTrue(out.contains("FUEL REPORT"), "title missing");
            assertTrue(out.contains("Total Distance:          530.00 km"), "total distance wrong");
            assertTrue(out.contains("BY FUEL TYPE"), "fuel type section missing");
            assertTrue(out.contains("BY STATION"), "station section missing");
            assertTrue(out.contains("Lowest price per liter"), "best price line missing");
        });
        test("MonthlyReport groups by month", "report/MonthlyReport.java", () -> {
            String out = capture(() -> { try { new MonthlyReport().print(sample()); } catch (InvalidRecordException e) { throw new IllegalStateException(e); } });
            assertTrue(out.contains("MONTHLY SUMMARY"), "title missing");
            assertTrue(out.contains("2026-09"), "September row missing");
            assertTrue(out.contains("2026-10"), "October row missing");
            assertTrue(out.contains("Most expensive month:  2026-09"), "most expensive month wrong");
        });
        test("Empty data shows a message (no crash)", "report/Report.java", () -> {
            String out = capture(() -> new SummaryReport().print(new ArrayList<FuelRecord>()));
            assertTrue(out.contains("No data"), "expected a 'No data' message");
        });
        test("Polymorphism: Report[] array prints every report", "report/Report.java", () -> {
            Report[] reports = {new EfficiencyReport(), new SummaryReport(), new MonthlyReport()};
            String out = capture(() -> {
                try {
                    for (Report r : reports) r.print(sample());
                } catch (InvalidRecordException e) {
                    throw new IllegalStateException(e);
                }
            });
            assertTrue(out.contains("EFFICIENCY PER TRIP") && out.contains("FUEL REPORT") && out.contains("MONTHLY SUMMARY"),
                    "one of the three reports did not print");
        });

        // ---------- result ----------
        System.out.println("\n===============================");
        System.out.println("Passed: " + passed + "   Failed: " + failed);
        if (failed == 0) {
            System.out.println("All tests passed. No problems found.");
        } else {
            System.out.println("Some tests failed. Open the file shown under 'Look in' for each [FAIL].");
            System.exit(1);
        }
    }

    private static Set<Integer> set(Integer... values) {
        return new TreeSet<>(Arrays.asList(values));
    }
}
