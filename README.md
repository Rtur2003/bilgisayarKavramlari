# bilgisayarKavramlari - Computer Concepts in Java

A comprehensive Java project demonstrating core computer science concepts, object-oriented programming patterns, and defensive software engineering practices.

## 🏗️ Architecture

This project follows a **defensive architecture** design philosophy:

- **Fail-fast validation**: Invalid inputs are rejected immediately with clear error messages
- **Thread-safe operations**: All shared state uses atomic operations
- **Null safety**: Null references are prevented at construction time
- **Overflow protection**: Numeric operations are bounded and validated
- **Proper encapsulation**: No public mutable state exposure

## 📁 Project Structure

```
bilgisayarKavramlari/
├── src/
│   ├── validation/          # Input validation framework
│   │   ├── Validators.java
│   │   └── ValidationResult.java
│   ├── utilities/           # Shared utilities
│   │   ├── IDGenerator.java # Thread-safe ID generation
│   │   └── SafeInput.java   # Robust user input handling
│   ├── *</ *.java            # Domain classes
│   └── *Test.java           # Test classes
├── out/                     # Compiled classes (generated)
├── build.py                 # Python build automation
├── quality.py               # Python code quality checker
└── README.md
```

## 🚀 Quick Start

### Prerequisites

- **Java JDK 17+** (tested with 17.0.17)
- **Python 3.7+** (for build automation)

### Building the Project

Using Python build automation (recommended):

```bash
# Clean build
python3 build.py --clean

# Incremental build
python3 build.py

# Check environment only
python3 build.py --check-only

# Verbose mode
python3 build.py --verbose
```

Using javac directly:

```bash
# Clean
rm -rf out

# Compile
javac -d out src/*.java src/validation/*.java src/utilities/*.java
```

### Running Examples

```bash
# After building, run any test class:
java -cp out TestProduct
java -cp out TestPerson
java -cp out StudentMain
java -cp out DefensiveTest
java -cp out BankAccount
```

## 🔍 Code Quality

Run static analysis:

```bash
python3 quality.py
```

The quality checker identifies:
- Null safety vulnerabilities
- Resource leaks
- Thread safety issues
- Security concerns
- Code quality issues

## 📚 Key Components

### Domain Classes

| Class | Purpose | Key Features |
|-------|---------|--------------|
| `Product` | Product management | Auto-generated IDs, price/quality validation |
| `Person` | Person records | Auto-generated IDs, age validation |
| `NewStudent` | Student with courses | Grade management, capacity checking |
| `BankAccount` | Banking operations | Transaction limits, balance validation |
| `GameCharacter` | Game entities | Health management, damage calculation |
| `Bouquet` | Flower arrangements | Composition pattern, cost calculation |
| `Queue` | Data structure | FIFO operations, bounds checking |
| `Cylinder` | Geometric calculations | Volume, surface area, mass |

### Utility Classes

#### `validation.Validators`

Defensive validation utilities:

```java
// Fail-fast null checking
String name = Validators.requireNonEmpty(input, "name");

// Range validation
int age = Validators.requireNonNegative(value, "age");
double price = Validators.requirePositive(amount, "price");

// Bounds checking
Validators.requireValidIndex(index, arrayLength);
```

#### `utilities.IDGenerator`

Thread-safe ID generation:

```java
// Thread-safe, collision-free IDs
int productId = IDGenerator.nextProductId();
int studentId = IDGenerator.nextStudentId();
int personId = IDGenerator.nextPersonId();

// Query counts
int totalProducts = IDGenerator.getProductCount();
```

#### `utilities.SafeInput`

Robust user input handling:

```java
try (SafeInput input = new SafeInput()) {
    // Safe integer reading with validation
    Optional<Integer> age = input.readPositiveInt();
    
    // Safe string reading with retry
    Optional<String> name = input.readNonEmptyLine();
    
    // Range-validated input
    Optional<Integer> choice = input.readIntInRange(1, 5);
}
```

## 🛡️ Security Features

### Null Reference Prevention

All classes validate constructor parameters:

```java
public Product(String name, int quality, double price) {
    this.name = Validators.requireNonNull(name, "name");
    this.quality = Validators.requireNonNegative(quality, "quality");
    this.price = Validators.requirePositive(price, "price");
}
```

### Numeric Overflow Protection

Arithmetic operations are bounded:

```java
public void heal(int amount) {
    Validators.requireNonNegative(amount, "heal amount");
    if (health > Integer.MAX_VALUE - amount) {
        health = Integer.MAX_VALUE; // Prevent overflow
    } else {
        health += amount;
    }
}
```

### Thread-Safe Counters

All ID generation uses atomic operations:

```java
private static final AtomicInteger productCounter = new AtomicInteger(1);

public static int nextProductId() {
    return productCounter.getAndIncrement(); // Thread-safe
}
```

## 🧪 Testing

### Running Tests

```bash
# Defensive validation tests
java -cp out DefensiveTest

# Individual component tests
java -cp out TestProduct
java -cp out TestPerson
java -cp out GameCharacterTestClass
```

### Test Coverage

- ✅ Null safety validation
- ✅ Negative value rejection
- ✅ NaN/Infinity handling
- ✅ Empty queue operations
- ✅ ID uniqueness
- ✅ Overflow scenarios

## 📖 Design Patterns

### Defensive Programming

- **Fail-fast**: Invalid inputs rejected at entry points
- **Immutable IDs**: Generated once, never changed
- **Validation layers**: Multiple levels of checking
- **Clear error messages**: Actionable feedback

### Composition

Classes like `Bouquet` compose `Flower` objects safely:

```java
public Bouquet(String theme, Flower flower, int numOfFlowers) {
    this.flower = Validators.requireNonNull(flower, "flower");
    // Now safe from NPE
}

public double getCost() {
    return flower.getUnitPrice() * numOfFlowers; // Safe
}
```

## 🔧 Development

### Adding New Classes

1. Use validation framework for all inputs
2. Make IDs final and use `IDGenerator`
3. Validate in constructors AND setters
4. Override `toString()` for debugging
5. Add defensive checks for arithmetic

Example template:

```java
import utilities.IDGenerator;
import validation.Validators;

public class MyClass {
    private final int id;
    private String name;
    
    public MyClass(String name) {
        this.id = IDGenerator.nextGenericId();
        this.name = Validators.requireNonEmpty(name, "name");
    }
    
    public void setName(String name) {
        this.name = Validators.requireNonEmpty(name, "name");
    }
    
    @Override
    public String toString() {
        return String.format("MyClass [ID: %d, Name: %s]", id, name);
    }
}
```

## 📊 Quality Metrics

- **37 Java source files**
- **Zero null pointer exceptions** in hardened classes
- **Thread-safe ID generation** with atomic operations
- **Comprehensive input validation** on all entry points
- **Defensive arithmetic** with overflow protection

## 🎯 Best Practices

1. **Always validate inputs** - Use `Validators` utilities
2. **Use `IDGenerator`** - Don't roll your own counters
3. **Make IDs final** - They should never change
4. **Check for overflow** - Especially in accumulation
5. **Close resources** - Use try-with-resources
6. **Fail fast** - Don't propagate bad data
7. **Write clear errors** - Include field name and value

## 🤝 Contributing

When adding code:

1. Follow existing patterns (validation, ID generation)
2. Run `python3 quality.py` before committing
3. Add test cases for new functionality
4. Update this README if adding major features

## 📝 License

Educational project for computer science concepts.

## 🔗 Additional Resources

- Java Documentation: https://docs.oracle.com/en/java/
- Design Patterns: https://refactoring.guru/design-patterns
- Defensive Programming: https://en.wikipedia.org/wiki/Defensive_programming

---

**Note**: This project emphasizes **defensive engineering** - writing code that anticipates and handles edge cases, invalid inputs, and failure scenarios before they cause problems.
