# Architecture Documentation

## System Overview

The bilgisayarKavramlari project demonstrates defensive software architecture principles through a Java-based educational codebase. The system is designed to resist common failure modes including null references, numeric overflow, race conditions, and invalid inputs.

## Architectural Layers

```
┌─────────────────────────────────────────────┐
│         Application Layer                   │
│  (Domain Classes: Product, Person, etc.)    │
└─────────────────────────────────────────────┘
                    ↓ uses
┌─────────────────────────────────────────────┐
│         Utility Layer                       │
│  - IDGenerator (thread-safe IDs)           │
│  - SafeInput (robust user input)           │
└─────────────────────────────────────────────┘
                    ↓ uses
┌─────────────────────────────────────────────┐
│         Validation Layer                     │
│  - Validators (fail-fast validation)        │
│  - ValidationResult (composable validation) │
└─────────────────────────────────────────────┘
```

## Design Principles

### 1. Fail-Fast Validation

**Principle**: Reject invalid inputs immediately at system boundaries.

**Implementation**:
- All constructor parameters validated
- All setter methods validated
- Clear, actionable error messages

**Example**:
```java
public Product(String name, int quality, double price) {
    this.name = Validators.requireNonNull(name, "name");
    this.quality = Validators.requireNonNegative(quality, "quality");
    this.price = Validators.requirePositive(price, "price");
}
```

**Benefits**:
- Bugs caught at entry point
- No propagation of invalid state
- Clear error context

### 2. Immutable Identifiers

**Principle**: Identity should never change after creation.

**Implementation**:
- IDs are `final` fields
- Generated once at construction
- Thread-safe generation via `AtomicInteger`

**Example**:
```java
public class Product {
    private final int productId;  // Immutable
    
    public Product(...) {
        this.productId = IDGenerator.nextProductId();
    }
}
```

**Benefits**:
- Prevents ID collisions
- Thread-safe without synchronization
- Predictable identity semantics

### 3. Defensive Arithmetic

**Principle**: Protect against numeric overflow and underflow.

**Implementation**:
- Bounds checking before operations
- Saturation arithmetic (clamp at MAX/MIN)
- Validation of results

**Example**:
```java
public void heal(int amount) {
    Validators.requireNonNegative(amount, "heal amount");
    if (health > Integer.MAX_VALUE - amount) {
        health = Integer.MAX_VALUE;  // Saturate at max
    } else {
        health += amount;
    }
}
```

**Benefits**:
- No silent overflow
- Predictable behavior at limits
- Explicit handling of edge cases

### 4. Proper Encapsulation

**Principle**: Hide internal state and enforce invariants.

**Implementation**:
- Private mutable fields
- Public accessors/mutators
- Validation in setters

**Example**:
```java
public class Cat {
    private int x;          // Private state
    private String name;
    
    public int getX() { return x; }
    
    public void setName(String name) {
        this.name = Validators.requireNonEmpty(name, "name");
    }
}
```

**Benefits**:
- Invariants maintained
- Controlled state changes
- Future-proof API

### 5. Thread Safety by Design

**Principle**: Shared state must be thread-safe.

**Implementation**:
- `AtomicInteger` for counters
- No static mutable state without synchronization
- Immutable objects where possible

**Example**:
```java
public class IDGenerator {
    private static final AtomicInteger productCounter 
        = new AtomicInteger(1);
    
    public static int nextProductId() {
        return productCounter.getAndIncrement();  // Thread-safe
    }
}
```

**Benefits**:
- No race conditions
- Lock-free performance
- Scalable under concurrency

## Component Architecture

### Validation Framework

**Purpose**: Centralized input validation.

**Components**:
- `Validators`: Static validation methods
- `ValidationResult`: Composable validation results

**Usage Pattern**:
```java
// Single validation
String name = Validators.requireNonEmpty(input, "name");

// Composed validation
ValidationResult result = ValidationResult.combine(
    validateName(name),
    validateAge(age),
    validateEmail(email)
);
```

### ID Generation System

**Purpose**: Thread-safe unique identifier generation.

**Design**:
- Separate counter per entity type
- Atomic operations for thread safety
- Configurable starting values
- Query support for analytics

**Counters**:
- `nextAccountId()` - Bank accounts [1000, ∞)
- `nextStudentId()` - Students [1000, ∞)
- `nextProductId()` - Products [1, ∞)
- `nextCharacterId()` - Game characters [1000, 9000)
- `nextPersonId()` - Persons [1, ∞)

### Safe Input Handling

**Purpose**: Robust user input with graceful degradation.

**Features**:
- Optional-based returns (no exceptions on invalid input)
- Type-safe parsing (int, double, boolean)
- Range validation
- Retry with prompts
- Automatic resource cleanup

**Usage Pattern**:
```java
try (SafeInput input = new SafeInput()) {
    Optional<Integer> age = input.readPositiveInt();
    age.ifPresentOrElse(
        a -> System.out.println("Age: " + a),
        () -> System.out.println("Invalid age")
    );
}
```

## Error Handling Strategy

### Categories

1. **Invalid Input**: `IllegalArgumentException` with field name
2. **Invalid State**: `IllegalStateException` with context
3. **Bounds Violations**: `IndexOutOfBoundsException` with details
4. **Arithmetic Issues**: `ArithmeticException` with explanation

### Message Format

```
<field-name> <constraint-type>, got: <actual-value>
```

**Examples**:
- `"name cannot be null"`
- `"price cannot be negative, got: -5.0"`
- `"age must be between 0 and 120, got: 150"`

### Handling Philosophy

- **Fail Fast**: Don't propagate invalid state
- **Clear Messages**: Include field name and value
- **No Silent Failures**: Always throw or return Optional
- **Contextual**: Provide enough info to diagnose

## Build System Architecture

### Python Build Tool (`build.py`)

**Responsibilities**:
- Dependency discovery (Java files)
- Compilation orchestration
- Artifact validation
- Build logging
- Environment checking

**Features**:
- Clean builds (remove artifacts)
- Incremental builds (only changed files)
- Colored terminal output
- Detailed error reporting
- Cross-platform support

### Quality Analyzer (`quality.py`)

**Checks**:
- Null safety violations
- Resource leaks (Scanner, streams)
- Exception handling anti-patterns
- Thread safety issues
- Numeric overflow risks
- Hardcoded secrets
- Encapsulation violations

**Output**:
- Grouped by severity
- File/line references
- Code snippets
- Category classification

## Testing Strategy

### Test Categories

1. **Defensive Tests**: Validate rejection of invalid inputs
2. **Positive Tests**: Validate correct behavior
3. **Edge Cases**: Boundary values, empty states
4. **Integration Tests**: Component interactions

### Test Organization

```
src/
  DefensiveTest.java      - Validation testing
  TestProduct.java        - Product functionality
  TestPerson.java         - Person functionality
  TestCylinder.java       - Geometric calculations
  ...
```

## Performance Considerations

### ID Generation

- **Lock-free**: Uses `AtomicInteger` (CAS operations)
- **O(1)**: Constant time per ID
- **Scalable**: No contention under concurrency

### Validation

- **Cheap Checks First**: Null check before expensive operations
- **Lazy Evaluation**: Only validate what's needed
- **No Reflection**: Direct field access

### Memory

- **Immutable IDs**: No additional copies
- **Small Validators**: Static methods, no instances
- **No Caching**: Avoid memory overhead for simple operations

## Extension Points

### Adding New Validators

```java
public class Validators {
    public static Email requireValidEmail(String email, String fieldName) {
        requireNonEmpty(email, fieldName);
        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new IllegalArgumentException(
                fieldName + " must be a valid email"
            );
        }
        return new Email(email);
    }
}
```

### Adding New Entity Types

```java
// 1. Add counter to IDGenerator
private static final AtomicInteger orderCounter = new AtomicInteger(1);

public static int nextOrderId() {
    return orderCounter.getAndIncrement();
}

// 2. Use in entity
public class Order {
    private final int orderId;
    
    public Order(...) {
        this.orderId = IDGenerator.nextOrderId();
    }
}
```

## Security Considerations

### Input Validation

- All user inputs validated at entry points
- No string concatenation in error messages (prevent injection)
- Bounds checking on array access

### Resource Management

- Auto-closeable wrappers (SafeInput)
- Try-with-resources recommended
- Explicit cleanup paths

### Information Disclosure

- Error messages don't reveal internal structure
- No stack traces in production logs
- Sanitized user-facing messages

## Future Enhancements

### Potential Additions

1. **Logging Framework**: Structured logging with levels
2. **Configuration System**: External config files
3. **Serialization**: JSON/XML import/export
4. **Persistence**: Database integration
5. **REST API**: HTTP interface
6. **Metrics**: Performance monitoring

### Architectural Debt

1. Static counters in legacy classes (migrate to IDGenerator)
2. Some main() methods in domain classes (extract to test package)
3. Hard-coded messages (externalize to properties)

## References

- [Effective Java](https://www.pearson.com/store/p/effective-java/P100000111708) by Joshua Bloch
- [Java Concurrency in Practice](https://jcip.net/) by Brian Goetz
- [Clean Code](https://www.oreilly.com/library/view/clean-code-a/9780136083238/) by Robert C. Martin

---

**Last Updated**: 2025-12-20  
**Version**: 1.0.0  
**Maintainer**: Rtur2003
