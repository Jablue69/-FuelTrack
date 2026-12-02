package fueltrack.data;

import fueltrack.exception.InvalidRecordException;
import fueltrack.model.FuelRecord;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * Owns the list of records and the CSV file.
 * OOP: Encapsulation, Exception Handling, Data Handling.
 *
 * LOOK HERE IF: records are not saved, not loaded, not sorted,
 *               the wrong record is deleted, or the CSV file has the wrong format.
 */
public class FuelRepository {
    private static final String HEADER = "date,distance,fuel,cost,fuelType,station";

    private final Path filePath;
    private final List<FuelRecord> records = new ArrayList<>();
    private int skippedLines = 0;

    public FuelRepository(String fileName) {
        this.filePath = Paths.get(fileName);
    }

    /** Loads records from the CSV file. Invalid lines are skipped, never crash. */
    public void load() {
        if (!Files.exists(filePath)) return;

        try {
            List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
            for (int i = 1; i < lines.size(); i++) { // skip header
                String line = lines.get(i).trim();
                if (line.isEmpty()) continue;
                try {
                    records.add(FuelRecord.fromCsv(line));
                } catch (InvalidRecordException ex) {
                    skippedLines++;
                }
            }
            Collections.sort(records);
        } catch (IOException | RuntimeException ex) {
            System.out.println("Note: could not read " + filePath + " (" + ex.getMessage() + ").");
        }
    }

    /** Saves safely. Some online compilers block file writing, so failure is handled gracefully. */
    private void save() {
        List<String> lines = new ArrayList<>(records.size() + 1);
        lines.add(HEADER);
        for (FuelRecord r : records) {
            lines.add(r.toCsv());
        }

        try {
            Path tmp = Paths.get(filePath + ".tmp");
            Files.write(tmp, lines, StandardCharsets.UTF_8);
            try {
                Files.move(tmp, filePath, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(tmp, filePath, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException | RuntimeException ex) {
            System.out.println("Note: could not save to file (" + ex.getMessage()
                    + "). Records are kept in memory for this session only.");
        }
    }

    public void add(FuelRecord record) {
        addAll(Collections.singletonList(record));
    }

    public void addAll(List<FuelRecord> newRecords) {
        records.addAll(newRecords);
        Collections.sort(records); // keeps records in date order
        save();
    }

    /** Removes records by their 1-based numbers (as shown in the list), then saves. */
    public void removeAll(Set<Integer> numbers) {
        // remove from the highest number down so positions don't shift
        for (int number : new TreeSet<>(numbers).descendingSet()) {
            records.remove(number - 1);
        }
        save();
    }

    /** Read-only view, so outside code cannot change the list directly. */
    public List<FuelRecord> getAll()  { return Collections.unmodifiableList(records); }
    public FuelRecord get(int number) { return records.get(number - 1); }
    public int size()                 { return records.size(); }
    public boolean isEmpty()          { return records.isEmpty(); }
    public int getSkippedLines()      { return skippedLines; }
}
