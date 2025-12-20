package validation;

/**
 * Defensive validation utilities designed to fail fast with clear messages
 * and prevent null references, invalid ranges, and malformed data from
 * propagating through the system.
 * 
 * All methods throw IllegalArgumentException with descriptive messages
 * rather than allowing silent corruption or NullPointerException.
 */
public final class Validators {
    
    private Validators() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }
    
    /**
     * Validates that an object is not null.
     * @param obj the object to check
     * @param fieldName the name of the field for error messages
     * @return the object if non-null
     * @throws IllegalArgumentException if obj is null
     */
    public static <T> T requireNonNull(T obj, String fieldName) {
        if (obj == null) {
            throw new IllegalArgumentException(fieldName + " cannot be null");
        }
        return obj;
    }
    
    /**
     * Validates that a string is not null and not empty/whitespace.
     * @param str the string to check
     * @param fieldName the name of the field for error messages
     * @return the trimmed string if valid
     * @throws IllegalArgumentException if str is null or empty
     */
    public static String requireNonEmpty(String str, String fieldName) {
        requireNonNull(str, fieldName);
        String trimmed = str.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty");
        }
        return trimmed;
    }
    
    /**
     * Validates that a number is positive (> 0).
     * @param value the value to check
     * @param fieldName the name of the field for error messages
     * @return the value if positive
     * @throws IllegalArgumentException if value <= 0
     */
    public static double requirePositive(double value, String fieldName) {
        if (value <= 0) {
            throw new IllegalArgumentException(fieldName + " must be positive, got: " + value);
        }
        return value;
    }
    
    /**
     * Validates that a number is non-negative (>= 0).
     * @param value the value to check
     * @param fieldName the name of the field for error messages
     * @return the value if non-negative
     * @throws IllegalArgumentException if value < 0
     */
    public static double requireNonNegative(double value, String fieldName) {
        if (value < 0) {
            throw new IllegalArgumentException(fieldName + " cannot be negative, got: " + value);
        }
        return value;
    }
    
    /**
     * Validates that an integer is positive (> 0).
     */
    public static int requirePositive(int value, String fieldName) {
        if (value <= 0) {
            throw new IllegalArgumentException(fieldName + " must be positive, got: " + value);
        }
        return value;
    }
    
    /**
     * Validates that an integer is non-negative (>= 0).
     */
    public static int requireNonNegative(int value, String fieldName) {
        if (value < 0) {
            throw new IllegalArgumentException(fieldName + " cannot be negative, got: " + value);
        }
        return value;
    }
    
    /**
     * Validates that a value is within an inclusive range.
     * @param value the value to check
     * @param min minimum allowed value (inclusive)
     * @param max maximum allowed value (inclusive)
     * @param fieldName the name of the field for error messages
     * @return the value if in range
     * @throws IllegalArgumentException if value is out of range
     */
    public static int requireInRange(int value, int min, int max, String fieldName) {
        if (value < min || value > max) {
            throw new IllegalArgumentException(
                fieldName + " must be between " + min + " and " + max + ", got: " + value
            );
        }
        return value;
    }
    
    /**
     * Validates that a value is within an inclusive range.
     */
    public static double requireInRange(double value, double min, double max, String fieldName) {
        if (value < min || value > max) {
            throw new IllegalArgumentException(
                fieldName + " must be between " + min + " and " + max + ", got: " + value
            );
        }
        return value;
    }
    
    /**
     * Validates array bounds for safe access.
     * @param index the index to check
     * @param length the length of the array
     * @throws IndexOutOfBoundsException if index is out of bounds
     */
    public static void requireValidIndex(int index, int length) {
        if (index < 0 || index >= length) {
            throw new IndexOutOfBoundsException(
                "Index " + index + " out of bounds for length " + length
            );
        }
    }
    
    /**
     * Validates that a value is finite (not NaN or infinite).
     * @param value the value to check
     * @param fieldName the name of the field for error messages
     * @return the value if finite
     * @throws IllegalArgumentException if value is NaN or infinite
     */
    public static double requireFinite(double value, String fieldName) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException(fieldName + " must be a finite number, got: " + value);
        }
        return value;
    }
}
