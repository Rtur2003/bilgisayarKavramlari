package utilities;

import java.util.InputMismatchException;
import java.util.Optional;
import java.util.Scanner;
import java.util.function.Predicate;

/**
 * Defensive wrapper around Scanner that handles edge cases:
 * - Empty input
 * - Type mismatches  
 * - EOF conditions
 * - Resource cleanup (implements AutoCloseable)
 * 
 * Designed to fail gracefully rather than crash on unexpected input.
 * All methods return Optional to explicitly handle missing/invalid data.
 */
public final class SafeInput implements AutoCloseable {
    
    private final Scanner scanner;
    private final String source;
    
    /**
     * Creates a SafeInput from standard input.
     */
    public SafeInput() {
        this.scanner = new Scanner(System.in);
        this.source = "stdin";
    }
    
    /**
     * Creates a SafeInput from a specific Scanner.
     * Takes ownership of the scanner and will close it.
     */
    public SafeInput(Scanner scanner, String source) {
        this.scanner = scanner;
        this.source = source;
    }
    
    /**
     * Reads a line of text, handling empty/EOF gracefully.
     * @return Optional containing the line, or empty if none available
     */
    public Optional<String> readLine() {
        try {
            if (scanner.hasNextLine()) {
                return Optional.of(scanner.nextLine());
            }
            return Optional.empty();
        } catch (Exception e) {
            System.err.println("Error reading from " + source + ": " + e.getMessage());
            return Optional.empty();
        }
    }
    
    /**
     * Reads a non-empty line, rejecting whitespace-only input.
     * @return Optional containing trimmed line, or empty if invalid
     */
    public Optional<String> readNonEmptyLine() {
        return readLine()
            .map(String::trim)
            .filter(s -> !s.isEmpty());
    }
    
    /**
     * Reads an integer with validation and error recovery.
     * @return Optional containing the integer, or empty if invalid
     */
    public Optional<Integer> readInt() {
        try {
            if (scanner.hasNextInt()) {
                int value = scanner.nextInt();
                scanner.nextLine(); // Consume remaining newline
                return Optional.of(value);
            } else {
                scanner.nextLine(); // Clear invalid input
                return Optional.empty();
            }
        } catch (InputMismatchException | IllegalStateException e) {
            scanner.nextLine(); // Clear bad input
            return Optional.empty();
        }
    }
    
    /**
     * Reads an integer within a specified range.
     * @param min minimum allowed value (inclusive)
     * @param max maximum allowed value (inclusive)
     * @return Optional containing the integer if in range, empty otherwise
     */
    public Optional<Integer> readIntInRange(int min, int max) {
        return readInt().filter(i -> i >= min && i <= max);
    }
    
    /**
     * Reads a positive integer (> 0).
     * @return Optional containing the integer if positive, empty otherwise
     */
    public Optional<Integer> readPositiveInt() {
        return readInt().filter(i -> i > 0);
    }
    
    /**
     * Reads a non-negative integer (>= 0).
     * @return Optional containing the integer if non-negative, empty otherwise
     */
    public Optional<Integer> readNonNegativeInt() {
        return readInt().filter(i -> i >= 0);
    }
    
    /**
     * Reads a double with validation and error recovery.
     * @return Optional containing the double, or empty if invalid
     */
    public Optional<Double> readDouble() {
        try {
            if (scanner.hasNextDouble()) {
                double value = scanner.nextDouble();
                scanner.nextLine(); // Consume remaining newline
                return Optional.of(value);
            } else {
                scanner.nextLine(); // Clear invalid input
                return Optional.empty();
            }
        } catch (InputMismatchException | IllegalStateException e) {
            scanner.nextLine(); // Clear bad input
            return Optional.empty();
        }
    }
    
    /**
     * Reads a positive double (> 0).
     * @return Optional containing the double if positive, empty otherwise
     */
    public Optional<Double> readPositiveDouble() {
        return readDouble().filter(d -> d > 0);
    }
    
    /**
     * Reads a non-negative double (>= 0).
     * @return Optional containing the double if non-negative, empty otherwise
     */
    public Optional<Double> readNonNegativeDouble() {
        return readDouble().filter(d -> d >= 0);
    }
    
    /**
     * Reads input with retry capability and user prompts.
     * @param prompt message to show user
     * @param parser function to parse input
     * @param validator function to validate parsed value
     * @param maxAttempts maximum number of attempts
     * @return Optional containing valid value, or empty if all attempts failed
     */
    public <T> Optional<T> readWithRetry(
        String prompt,
        java.util.function.Function<String, Optional<T>> parser,
        Predicate<T> validator,
        int maxAttempts
    ) {
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            System.out.print(prompt);
            Optional<String> line = readLine();
            
            if (line.isEmpty()) {
                System.err.println("No input received. Please try again.");
                continue;
            }
            
            Optional<T> parsed = parser.apply(line.get());
            if (parsed.isEmpty()) {
                System.err.println("Invalid format. Please try again.");
                continue;
            }
            
            if (validator.test(parsed.get())) {
                return parsed;
            } else {
                System.err.println("Invalid value. Please try again.");
            }
        }
        
        System.err.println("Maximum attempts exceeded.");
        return Optional.empty();
    }
    
    /**
     * Reads a boolean value (yes/no, true/false, y/n, t/f, 1/0).
     * Case-insensitive.
     * @return Optional containing the boolean, or empty if invalid
     */
    public Optional<Boolean> readBoolean() {
        return readNonEmptyLine().map(s -> {
            String lower = s.toLowerCase();
            if (lower.equals("yes") || lower.equals("y") || lower.equals("true") || 
                lower.equals("t") || lower.equals("1")) {
                return true;
            } else if (lower.equals("no") || lower.equals("n") || lower.equals("false") || 
                       lower.equals("f") || lower.equals("0")) {
                return false;
            }
            return null;
        }).map(Optional::ofNullable).orElse(Optional.empty());
    }
    
    /**
     * Checks if more input is available.
     * @return true if more data can be read
     */
    public boolean hasNext() {
        return scanner.hasNext();
    }
    
    @Override
    public void close() {
        try {
            scanner.close();
        } catch (Exception e) {
            System.err.println("Error closing " + source + ": " + e.getMessage());
        }
    }
}
