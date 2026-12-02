package fueltrack.report;

import fueltrack.model.FuelRecord;
import fueltrack.model.Stats;

import java.util.List;
import java.util.Map;

/**
 * Menu option 4: totals, averages, and comparison by fuel type and station.
 * OOP: Inheritance + Polymorphism.
 *
 * LOOK HERE IF: totals, averages, or the "lowest price / best efficiency" lines are wrong.
 */
public class SummaryReport extends Report {

    @Override
    protected String getTitle() {
        return "FUEL REPORT";
    }

    @Override
    protected String getEmptyMessage() {
        return "No data for report.";
    }

    @Override
    protected void build(List<FuelRecord> records) {
        Stats total = new Stats();
        for (FuelRecord r : records) {
            total.add(r);
        }

        printf("Total Trips:             %d%n", total.getTrips());
        printf("Total Distance:          %.2f km%n", total.getDistance());
        printf("Total Fuel Used:         %.2f L%n", total.getFuel());
        printf("Total Cost:              PHP %.2f%n", total.getCost());
        printf("Average Efficiency:      %.2f km/L%n", total.efficiency());
        printf("Average Cost per km:     PHP %.2f/km%n", total.costPerKm());
        printf("Average Price per Liter: PHP %.2f/L%n", total.pricePerLiter());

        printComparison("BY FUEL TYPE", groupBy(records, FuelRecord::getFuelType));
        printComparison("BY STATION", groupBy(records, FuelRecord::getStation));
    }

    private void printComparison(String title, Map<String, Stats> groups) {
        System.out.println();
        System.out.println("--- " + title + " ---");
        printf("%-14s %6s %10s %10s %10s%n", "Name", "Trips", "km/L", "PHP/L", "PHP/km");

        String cheapest = null;
        String mostEfficient = null;
        for (Map.Entry<String, Stats> e : groups.entrySet()) {
            Stats s = e.getValue();
            printf("%-14s %6d %10.2f %10.2f %10.2f%n",
                    shorten(e.getKey(), 14), s.getTrips(), s.efficiency(), s.pricePerLiter(), s.costPerKm());

            if (cheapest == null || s.pricePerLiter() < groups.get(cheapest).pricePerLiter()) {
                cheapest = e.getKey();
            }
            if (mostEfficient == null || s.efficiency() > groups.get(mostEfficient).efficiency()) {
                mostEfficient = e.getKey();
            }
        }

        if (groups.size() > 1) {
            printf("Lowest price per liter: %s (PHP %.2f/L)%n", cheapest, groups.get(cheapest).pricePerLiter());
            printf("Best efficiency:        %s (%.2f km/L)%n", mostEfficient, groups.get(mostEfficient).efficiency());
        }
    }
}
