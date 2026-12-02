package fueltrack.app;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Reads and validates user input from the console.
 * Every method returns null if the input ends (important for online compilers).
 * OOP: Class/Object, Exception Handling.
 *
 * LOOK HERE IF: a prompt behaves wrongly, accepts bad input, or loops forever.
 */
public class ConsoleInput {
    private final Scanner scanner = new Scanner(System.in);

    public String ask(String prompt) {
        System.out.print(prompt);
        System.out.flush();
        return scanner.hasNextLine() ? scanner.nextLine().trim() : null;
    }

    public LocalDate askDate() {
        while (true) {
            String text = ask("Date (YYYY-MM-DD): ");
            if (text == null) return null;
            try {
                return LocalDate.parse(text);
            } catch (DateTimeParseException ex) {
                System.out.println("Error: enter a valid date in YYYY-MM-DD format.");
            }
        }
    }

    public Double askNumber(String label, boolean mustBePositive) {
        while (true) {
            String text = ask(label + ": ");
            if (text == null) return null;
            try {
                double v = Double.parseDouble(text);
                if (!Double.isFinite(v)) throw new NumberFormatException();
                if (v < 0 || (mustBePositive && v == 0)) {
                    System.out.println(mustBePositive
                            ? "Error: must be greater than 0."
                            : "Error: cannot be negative.");
                    continue;
                }
                return v;
            } catch (NumberFormatException ex) {
                System.out.println("Error: must be a number!");
            }
        }
    }

    /** Lets the user type a number from the list or type their own name. */
    public String askChoice(String label, String[] options) {
        StringBuilder sb = new StringBuilder(label).append(": ");
        for (int i = 0; i < options.length; i++) {
            sb.append(i + 1).append("=").append(options[i]).append(i < options.length - 1 ? ", " : "");
        }
        System.out.println(sb);

        while (true) {
            String text = ask("Choose number or type a name: ");
            if (text == null) return null;
            text = text.replaceAll("[,\\r\\n]+", " ").trim();
            if (text.isEmpty()) {
                System.out.println("Error: this field is required!");
                continue;
            }
            if (text.matches("\\d+")) {
                try {
                    int n = Integer.parseInt(text);
                    if (n >= 1 && n <= options.length) return options[n - 1];
                } catch (NumberFormatException ignored) {
                    // fall through to the error message
                }
                System.out.println("Error: choose a number from 1 to " + options.length + ".");
                continue;
            }
            return text;
        }
    }
}
