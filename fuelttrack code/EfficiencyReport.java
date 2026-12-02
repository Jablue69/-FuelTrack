package fueltrack.report;

import fueltrack.model.FuelRecord;

import java.util.List;

/**
 * Menu option 3: km/L, cost per km and price per liter for every trip.
 * OOP: Inheritance + Polymorphism.
 *
 * LOOK HERE IF: the per-trip efficiency lines are wrong.
 */
public class EfficiencyReport extends Report {

    @Override
    protected String getTitle() {
        return "EFFICIENCY PER TRIP";
    }

    @Override
    protected void build(List<FuelRecord> records) {
        for (FuelRecord r : records) {
            printf("%s -> %.2f km/L | Cost per km: PHP %.2f | Price per liter: PHP %.2f | %s, %s%n",
                    r.getDate(), r.efficiency(), r.costPerKm(), r.pricePerLiter(),
                    r.getFuelType(), r.getStation());
        }
    }
}
