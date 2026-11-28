package donor;

/**
 * Custom Exception class - demonstrates Exception Handling concept.
 * OOP Concepts: Custom Exception, Inheritance from Exception
 */
public class InvalidBloodGroupException extends Exception {

    private String invalidValue;

    public InvalidBloodGroupException(String message) {
        super(message);
    }

    public InvalidBloodGroupException(String message, String invalidValue) {
        super(message);
        this.invalidValue = invalidValue;
    }

    public String getInvalidValue() {
        return invalidValue;
    }

    @Override
    public String toString() {
        return "InvalidBloodGroupException: " + getMessage() +
               (invalidValue != null ? " [Value: " + invalidValue + "]" : "");
    }
}
