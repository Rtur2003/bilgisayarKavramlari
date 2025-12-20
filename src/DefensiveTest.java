public class DefensiveTest {
    public static void main(String[] args) {
        System.out.println("=== DEFENSIVE VALIDATION TEST ===\n");
        
        // Test 1: Null validation
        System.out.println("Test 1: Null Product Name");
        try {
            Product p = new Product(null, 10, 50.0);
            System.out.println("  FAIL: Should have thrown exception");
        } catch (IllegalArgumentException e) {
            System.out.println("  PASS: " + e.getMessage());
        }
        
        // Test 2: Negative price
        System.out.println("\nTest 2: Negative Price");
        try {
            Product p = new Product("Widget", 10, -5.0);
            System.out.println("  FAIL: Should have thrown exception");
        } catch (IllegalArgumentException e) {
            System.out.println("  PASS: " + e.getMessage());
        }
        
        // Test 3: Negative quality
        System.out.println("\nTest 3: Negative Quality");
        try {
            Product p = new Product("Widget", -1, 50.0);
            System.out.println("  FAIL: Should have thrown exception");
        } catch (IllegalArgumentException e) {
            System.out.println("  PASS: " + e.getMessage());
        }
        
        // Test 4: NaN price
        System.out.println("\nTest 4: NaN Price");
        try {
            Product p = new Product("Widget", 10, Double.NaN);
            System.out.println("  FAIL: Should have thrown exception");
        } catch (IllegalArgumentException e) {
            System.out.println("  PASS: " + e.getMessage());
        }
        
        // Test 5: Null flower in Bouquet
        System.out.println("\nTest 5: Null Flower in Bouquet");
        try {
            Bouquet b = new Bouquet("Wedding", null, 12);
            System.out.println("  FAIL: Should have thrown exception");
        } catch (IllegalArgumentException e) {
            System.out.println("  PASS: " + e.getMessage());
        }
        
        // Test 6: Valid product
        System.out.println("\nTest 6: Valid Product");
        try {
            Product p = new Product("Laptop", 95, 999.99);
            System.out.println("  PASS: " + p);
            System.out.println("  Item Value: $" + p.getItemValue());
        } catch (Exception e) {
            System.out.println("  FAIL: " + e.getMessage());
        }
        
        // Test 7: Valid Bouquet
        System.out.println("\nTest 7: Valid Bouquet");
        try {
            Flower rose = new Flower("Red", "Rose", 2.50);
            Bouquet bouquet = new Bouquet("Anniversary", rose, 24);
            System.out.println("  PASS: " + bouquet);
            System.out.println("  Total Cost: $" + bouquet.getCost());
        } catch (Exception e) {
            System.out.println("  FAIL: " + e.getMessage());
        }
        
        // Test 8: Empty queue dequeue
        System.out.println("\nTest 8: Dequeue from Empty Queue");
        try {
            Queue q = new Queue();
            q.dequeue();
            System.out.println("  FAIL: Should have thrown exception");
        } catch (IllegalStateException e) {
            System.out.println("  PASS: " + e.getMessage());
        }
        
        // Test 9: Thread-safe ID generation
        System.out.println("\nTest 9: ID Generation");
        try {
            Product p1 = new Product("A", 1, 1.0);
            Product p2 = new Product("B", 1, 1.0);
            Product p3 = new Product("C", 1, 1.0);
            System.out.println("  PASS: IDs are " + p1.getProductId() + ", " + 
                p2.getProductId() + ", " + p3.getProductId());
            if (p1.getProductId() != p2.getProductId() && 
                p2.getProductId() != p3.getProductId()) {
                System.out.println("  PASS: All IDs are unique");
            } else {
                System.out.println("  FAIL: ID collision detected!");
            }
        } catch (Exception e) {
            System.out.println("  FAIL: " + e.getMessage());
        }
        
        System.out.println("\n=== TEST COMPLETE ===");
    }
}
