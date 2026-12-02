package fueltrack.exception;

/**
 * Thrown when a fuel record has invalid data (bad number, bad date, empty field...).
 * OOP: Inheritance (extends Exception) + Exception Handling.
 */
public class InvalidRecordException extends Exception {
    private static final long serialVersionUID = 1L;

    public InvalidRecordException(String message) {
        super(message);
    }
}
