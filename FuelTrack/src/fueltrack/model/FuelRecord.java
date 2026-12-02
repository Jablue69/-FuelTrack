package fueltrack.model;

import fueltrack.exception.InvalidRecordException;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/**
 * One fuel-up. All data is validated in the constructor, so an invalid record can never exist.
 * OOP: Class/Object, Encapsulation, Polymorphism (toString, compareTo).
 *
 * LOOK HERE IF: validation rules are wrong, calculations are wrong,
 *               a CSV line is read/written incorrectly, or the display text of a record is wrong.
 */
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
        if (!Double.isFinite(fuel) || fuel <= 0) {
            throw new InvalidRecordException("Fuel must be greater than 0.");
        }
        if (!Double.isFinite(cost) || cost < 0) {
            throw new InvalidRecordException("Cost cannot be negative.");
        }

        this.date = date;
        this.distance = distance;
        this.fuel = fuel;
        this.cost = cost;
        this.fuelType = clean(fuelType);
        this.station = clean(station);

        if (this.fuelType.isEmpty() || this.station.isEmpty()) {
            throw new InvalidRecordException("Fuel type and station are required.");
        }
    }

    // ---------- CSV conversion ----------

    /** Creates a record from one CSV line (supports old 4-column and new 6-column files). */
    public static FuelRecord fromCsv(String line) throws InvalidRecordException {
        try {
            String[] p = line.split(",", -1);
            if (p.length < 4) {
                throw new InvalidRecordException("Too few columns.");
            }
            String type = p.length > 4 && !p[4].trim().isEmpty() ? p[4] : "Unknown";
            String station = p.length > 5 && !p[5].trim().isEmpty() ? p[5] : "Unknown";
            return new FuelRecord(
                    LocalDate.parse(p[0].trim()),
                    Double.parseDouble(p[1].trim()),
                    Double.parseDouble(p[2].trim()),
                    Double.parseDouble(p[3].trim()),
                    type, station);
        } catch (DateTimeParseException | NumberFormatException ex) {
            throw new InvalidRecordException("Bad data in line: " + line);
        }
    }

    public String toCsv() {
        return date + "," + distance + "," + fuel + "," + cost + "," + fuelType + "," + station;
    }

    /** Removes commas and line breaks so text can never break the CSV format. */
    private static String clean(String text) {
        return text == null ? "" : text.replaceAll("[,\\r\\n]+", " ").trim();
    }

    // ---------- Getters (Encapsulation) ----------

    public LocalDate getDate()  { return date; }
    public double getDistance() { return distance; }
    public double getFuel()     { return fuel; }
    public double getCost()     { return cost; }
    public String getFuelType() { return fuelType; }
    public String getStation()  { return station; }

    // ---------- Calculations ----------

    public double efficiency()    { return distance / fuel; }   // km per liter
    public double costPerKm()     { return cost / distance; }   // PHP per km
    public double pricePerLiter() { return cost / fuel; }       // PHP per liter

    // ---------- Polymorphism ----------

    @Override
    public String toString() {
        return String.format(Locale.US,
                "Date: %s | Distance: %.2f km | Fuel: %.2f L | Cost: PHP %.2f | %s | %s",
                date, distance, fuel, cost, fuelType, station);
    }

    @Override
    public int compareTo(FuelRecord other) {
        return this.date.compareTo(other.date);
    }
}
