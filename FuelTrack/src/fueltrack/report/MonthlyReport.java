package fueltrack.report;

import fueltrack.model.FuelRecord;
import fueltrack.model.Stats;

import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Menu option 5: totals per month, with the most and least expensive months.
 * OOP: Inheritance + Polymorphism.
 *
 * LOOK HERE IF: the monthly grouping or the monthly totals are wrong.
 */
public class MonthlyReport extends Report {

    @Override
    protected String getTitle() {
        return "MONTHLY SUMMARY";
    }

    @Override
    protected String getEmptyMessage() {
        return "No data for monthly summary.";
    }

    @Override
    protected void build(List<FuelRecord> records) {
        Map<YearMonth, Stats> months = new TreeMap<>();
        for (FuelRecord r : records) {
            months.computeIfAbsent(YearMonth.from(r.getDate()), k -> new Stats()).add(r);
        }

        printf("%-9s %6s %12s %10s %12s %8s %8s%n",
                "Month", "Trips", "Distance(km)", "Fuel(L)", "Cost(PHP)", "km/L", "PHP/L");

        YearMonth highest = null;
        YearMonth lowest = null;
        for (Map.Entry<YearMonth, Stats> e : months.entrySet()) {
            Stats s = e.getValue();
            printf("%-9s %6d %12.2f %10.2f %12.2f %8.2f %8.2f%n",
                    e.getKey(), s.getTrips(), s.getDistance(), s.getFuel(), s.getCost(),
                    s.efficiency(), s.pricePerLiter());

            if (highest == null || s.getCost() > months.get(highest).getCost()) highest = e.getKey();
            if (lowest == null || s.getCost() < months.get(lowest).getCost()) lowest = e.getKey();
        }

        if (months.size() > 1) {
            System.out.println();
            printf("Most expensive month:  %s (PHP %.2f)%n", highest, months.get(highest).getCost());
            printf("Cheapest month:        %s (PHP %.2f)%n", lowest, months.get(lowest).getCost());
        }
    }
}
