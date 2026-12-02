package fueltrack.model;

/**
 * Running totals for a group of records (all trips, one station, one month...).
 * OOP: Class/Object, Encapsulation.
 *
 * LOOK HERE IF: totals or averages in a report are wrong.
 */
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

    public int getTrips()       { return trips; }
    public double getDistance() { return distance; }
    public double getFuel()     { return fuel; }
    public double getCost()     { return cost; }

    public double efficiency()    { return fuel > 0 ? distance / fuel : 0; }
    public double costPerKm()     { return distance > 0 ? cost / distance : 0; }
    public double pricePerLiter() { return fuel > 0 ? cost / fuel : 0; }
}
