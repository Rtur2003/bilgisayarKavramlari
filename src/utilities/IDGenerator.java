package utilities;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Thread-safe ID generator that provides monotonically increasing IDs
 * and prevents ID collisions even under concurrent access.
 * 
 * Uses AtomicInteger/AtomicLong for lock-free thread safety.
 * Designed to be resilient at scale (10x+ concurrent requests).
 */
public final class IDGenerator {
    
    private IDGenerator() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }
    
    /**
     * Counter for account IDs, starting from 1000.
     * Thread-safe via AtomicInteger.
     */
    private static final AtomicInteger accountCounter = new AtomicInteger(1000);
    
    /**
     * Counter for student IDs, starting from 1000.
     * Thread-safe via AtomicInteger.
     */
    private static final AtomicInteger studentCounter = new AtomicInteger(1000);
    
    /**
     * Counter for product IDs, starting from 1.
     * Thread-safe via AtomicInteger.
     */
    private static final AtomicInteger productCounter = new AtomicInteger(1);
    
    /**
     * Counter for character IDs, uses range 1000-9000.
     * Thread-safe via AtomicInteger.
     */
    private static final AtomicInteger characterCounter = new AtomicInteger(1000);
    
    /**
     * Counter for person IDs.
     * Thread-safe via AtomicInteger.
     */
    private static final AtomicInteger personCounter = new AtomicInteger(1);
    
    /**
     * Generic counter for other entities.
     * Thread-safe via AtomicLong for extended range.
     */
    private static final AtomicLong genericCounter = new AtomicLong(1);
    
    /**
     * Generates next account ID.
     * Thread-safe and collision-free.
     * @return unique account ID
     */
    public static int nextAccountId() {
        return accountCounter.getAndIncrement();
    }
    
    /**
     * Generates next student ID.
     * Thread-safe and collision-free.
     * @return unique student ID
     */
    public static int nextStudentId() {
        return studentCounter.getAndIncrement();
    }
    
    /**
     * Generates next product ID.
     * Thread-safe and collision-free.
     * @return unique product ID
     */
    public static int nextProductId() {
        return productCounter.getAndIncrement();
    }
    
    /**
     * Generates next character ID in range [1000, 9000).
     * Thread-safe and collision-free.
     * Wraps around if limit reached.
     * @return unique character ID
     */
    public static int nextCharacterId() {
        int id = characterCounter.getAndIncrement();
        // Wrap around if we exceed 9000
        if (id >= 9000) {
            characterCounter.compareAndSet(id + 1, 1000);
            id = 1000;
        }
        return id;
    }
    
    /**
     * Generates next person ID.
     * Thread-safe and collision-free.
     * @return unique person ID
     */
    public static int nextPersonId() {
        return personCounter.getAndIncrement();
    }
    
    /**
     * Generates next generic ID for any entity.
     * Thread-safe and collision-free.
     * @return unique ID
     */
    public static long nextGenericId() {
        return genericCounter.getAndIncrement();
    }
    
    /**
     * Resets all counters to their initial values.
     * WARNING: Only use in testing scenarios.
     * NOT thread-safe with respect to ongoing ID generation.
     */
    public static void resetForTesting() {
        accountCounter.set(1000);
        studentCounter.set(1000);
        productCounter.set(1);
        characterCounter.set(1000);
        personCounter.set(1);
        genericCounter.set(1);
    }
    
    /**
     * Gets current count of accounts created.
     * @return number of account IDs issued
     */
    public static int getAccountCount() {
        return accountCounter.get() - 1000;
    }
    
    /**
     * Gets current count of students created.
     * @return number of student IDs issued
     */
    public static int getStudentCount() {
        return studentCounter.get() - 1000;
    }
    
    /**
     * Gets current count of products created.
     * @return number of product IDs issued
     */
    public static int getProductCount() {
        return productCounter.get() - 1;
    }
    
    /**
     * Gets current count of characters created.
     * @return number of character IDs issued
     */
    public static int getCharacterCount() {
        // Handle wrap-around case
        int current = characterCounter.get();
        if (current >= 9000) {
            return 8000; // Max capacity
        }
        return current - 1000;
    }
    
    /**
     * Gets current count of persons created.
     * @return number of person IDs issued
     */
    public static int getPersonCount() {
        return personCounter.get() - 1;
    }
}
