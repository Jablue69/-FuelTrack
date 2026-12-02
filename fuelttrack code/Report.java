package fueltrack.report;

import fueltrack.model.FuelRecord;
import fueltrack.model.Stats;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;

/**
 * Abstract parent of all reports.
 * OOP: Abstraction (abstract methods + template method print()).
 *
 * LOOK HERE IF: the title/empty-data message is missing, or a helper (groupBy, printf) misbehaves.
 * To ADD a new report: create a class that extends Report, then add it in app/FuelApp.java.
 */
public abstract class Report {

    /** Each child report provides its own title. */
    protected abstract String getTitle();

    /** Each child report provides its own content. */
    protected abstract void build(List<FuelRecord> records);

    /** Children may override this message (Polymorphism). */
    protected String getEmptyMessage() {
        return "No data available.";
    }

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

    // ---------- Helpers inherited by all reports ----------

    protected static void printf(String format, Object... args) {
        System.out.print(String.format(Locale.US, format, args));
    }

    protected static Map<String, Stats> groupBy(List<FuelRecord> records, Function<FuelRecord, String> keyFn) {
        Map<String, Stats> map = new TreeMap<>();
        for (FuelRecord r : records) {
            map.computeIfAbsent(keyFn.apply(r), k -> new Stats()).add(r);
        }
        return map;
    }

    protected static String shorten(String text, int max) {
        return text.length() <= max ? text : text.substring(0, max - 1) + "~";
    }
}
