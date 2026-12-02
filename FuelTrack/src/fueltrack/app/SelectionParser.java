package fueltrack.app;

import java.util.Set;
import java.util.TreeSet;

/**
 * Turns text like "3", "1-3", "1,3,6" or "1-3,5,8-9" into a sorted set of record numbers.
 * Throws IllegalArgumentException (with a friendly message) for invalid input.
 * OOP: Exception Handling. Kept separate so it is easy to test and fix.
 *
 * LOOK HERE IF: the delete menu accepts/rejects the wrong numbers.
 */
public final class SelectionParser {

    private SelectionParser() { }

    public static Set<Integer> parse(String text, int max) {
        String cleaned = text.trim().replaceAll("\\s*-\\s*", "-");
        if (cleaned.isEmpty()) {
            throw new IllegalArgumentException("enter record numbers, for example 3 or 1-3 or 1,3,6.");
        }

        Set<Integer> selected = new TreeSet<>();
        for (String token : cleaned.split("[,\\s]+")) {
            if (token.isEmpty()) continue;

            int from;
            int to;
            try {
                if (token.matches("\\d+")) {
                    from = Integer.parseInt(token);
                    to = from;
                } else if (token.matches("\\d+-\\d+")) {
                    String[] parts = token.split("-");
                    from = Integer.parseInt(parts[0]);
                    to = Integer.parseInt(parts[1]);
                    if (from > to) { int t = from; from = to; to = t; } // allow 3-1
                } else {
                    throw new IllegalArgumentException(
                            "\"" + token + "\" is not valid. Use numbers like 3, 1-3 or 1,3,6.");
                }
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("\"" + token + "\" is too large.");
            }

            if (from < 1 || to > max) {
                throw new IllegalArgumentException(
                        "\"" + token + "\" is out of range. Choose from 1 to " + max + ".");
            }
            for (int n = from; n <= to; n++) {
                selected.add(n);
            }
        }

        if (selected.isEmpty()) {
            throw new IllegalArgumentException("no record numbers found.");
        }
        return selected;
    }

    /** Selects every record number from 1 to max. */
    public static Set<Integer> all(int max) {
        Set<Integer> selected = new TreeSet<>();
        for (int n = 1; n <= max; n++) {
            selected.add(n);
        }
        return selected;
    }
}
