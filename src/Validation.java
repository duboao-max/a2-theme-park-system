/**
 * Small collection of reusable validation helpers.
 *
 * <p>Every domain class in the park has the same problem: an object must never be
 * created in an invalid state. Rather than repeating the same {@code if} checks in
 * every constructor and setter, the rules live here in one place so they can be
 * reused and changed consistently.</p>
 *
 * <p>This class is a utility class: it is {@code final} and has a private
 * constructor so that it can never be instantiated or extended.</p>
 *
 * @author Boao Du
 * @version 1.0
 */
public final class Validation {

    /**
     * Private constructor - prevents instantiation of this utility class.
     */
    private Validation() {
        // no instance state, nothing to initialise
    }

    /**
     * Ensures that a value is present and is made up of digits only.
     *
     * @param value     the value to check
     * @param fieldName the name of the field, used in the error message
     * @return the same value, so the call can be used inline
     * @throws IllegalArgumentException if the value is null, empty, or contains
     *                                  anything other than the digits 0-9
     */
    public static String requireDigits(String value, String fieldName) {
        if (value == null || value.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be empty");
        }
        for (int i = 0; i < value.length(); i++) {
            if (!Character.isDigit(value.charAt(i))) {
                throw new IllegalArgumentException(
                        fieldName + " must contain digits only but was '" + value + "'");
            }
        }
        return value;
    }

    /**
     * Ensures that a text value is present and is not only whitespace.
     *
     * @param value     the value to check
     * @param fieldName the name of the field, used in the error message
     * @return the trimmed value
     * @throws IllegalArgumentException if the value is null or blank
     */
    public static String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be empty");
        }
        return value.trim();
    }

    /**
     * Ensures that a whole number lies inside an inclusive range.
     *
     * @param value     the value to check
     * @param minimum   the smallest allowed value
     * @param maximum   the largest allowed value
     * @param fieldName the name of the field, used in the error message
     * @return the same value, so the call can be used inline
     * @throws IllegalArgumentException if the value is outside the range
     */
    public static int requireRange(int value, int minimum, int maximum, String fieldName) {
        if (value < minimum || value > maximum) {
            throw new IllegalArgumentException(fieldName + " must be between " + minimum
                    + " and " + maximum + " but was " + value);
        }
        return value;
    }
}
