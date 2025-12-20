# Contributing to bilgisayarKavramlari

Thank you for your interest in contributing! This document provides guidelines and best practices for contributing to this project.

## 📋 Table of Contents

- [Code of Conduct](#code-of-conduct)
- [Getting Started](#getting-started)
- [Development Workflow](#development-workflow)
- [Commit Guidelines](#commit-guidelines)
- [Code Standards](#code-standards)
- [Testing](#testing)
- [Pull Request Process](#pull-request-process)

## 🤝 Code of Conduct

- Be respectful and inclusive
- Provide constructive feedback
- Focus on the code, not the person
- Help others learn and grow

## 🚀 Getting Started

### Prerequisites

- Java JDK 17 or higher
- Python 3.7+ (for build tools)
- Git
- Text editor or IDE

### Setup

1. Fork the repository
2. Clone your fork:
   ```bash
   git clone https://github.com/YOUR_USERNAME/bilgisayarKavramlari.git
   cd bilgisayarKavramlari
   ```
3. Build the project:
   ```bash
   python3 build.py --clean
   ```
4. Run quality checks:
   ```bash
   python3 quality.py
   ```

## 🔄 Development Workflow

### Branch Naming

Use descriptive branch names following this pattern:

```
<type>/<short-description>
```

**Types:**
- `feature/` - New functionality
- `fix/` - Bug fixes
- `refactor/` - Code refactoring
- `docs/` - Documentation updates
- `test/` - Test additions or changes
- `security/` - Security improvements
- `perf/` - Performance improvements

**Examples:**
```
feature/add-shopping-cart
fix/null-pointer-in-product
refactor/extract-validation-logic
docs/update-readme
security/add-input-sanitization
```

### Development Process

1. **Create a branch** from `main`:
   ```bash
   git checkout -b feature/your-feature
   ```

2. **Make your changes** following code standards

3. **Test your changes**:
   ```bash
   python3 build.py --clean
   python3 quality.py
   # Run relevant test classes
   ```

4. **Commit your changes** (see commit guidelines)

5. **Push to your fork**:
   ```bash
   git push origin feature/your-feature
   ```

6. **Open a Pull Request**

## 📝 Commit Guidelines

We follow a modified **Conventional Commits** specification for clear, semantic commit messages.

### Commit Message Format

```
<type>(<scope>): <subject>

<body>

<footer>
```

### Types

- `feat`: New feature
- `fix`: Bug fix
- `refactor`: Code refactoring (no functional change)
- `docs`: Documentation changes
- `style`: Code style changes (formatting, etc.)
- `test`: Adding or modifying tests
- `perf`: Performance improvements
- `build`: Build system changes
- `ci`: CI/CD changes
- `chore`: Maintenance tasks
- `security`: Security improvements
- `validation`: Input validation additions

### Scope

The scope should indicate the area of change:

- `product` - Product class
- `person` - Person class
- `validation` - Validation framework
- `utilities` - Utility classes
- `build` - Build scripts
- `docs` - Documentation
- `test` - Test files

### Subject

- Use imperative mood ("add" not "added")
- Don't capitalize first letter
- No period at the end
- Limit to 50 characters

### Body (Optional)

- Explain the **what** and **why**, not the **how**
- Wrap at 72 characters
- Separate from subject with blank line

### Footer (Optional)

- Reference issues: `Fixes #123` or `Closes #456`
- Breaking changes: `BREAKING CHANGE: description`

### Examples

```
feat(product): add discount calculation method

Adds calculateDiscount() method that applies percentage-based
discounts with validation to prevent negative prices.

Closes #42
```

```
fix(queue): prevent dequeue from empty queue

Changed dequeue() to throw IllegalStateException instead of
returning -1 when queue is empty. This makes the error explicit
and prevents silent failures.

BREAKING CHANGE: dequeue() now throws exception on empty queue
```

```
refactor(validation): extract common null checking logic

Consolidated duplicate null checks into Validators.requireNonNull()
for better maintainability and consistency.
```

```
docs(readme): add installation instructions

Added step-by-step setup guide for new contributors.
```

## 💻 Code Standards

### Java Style Guidelines

#### 1. Defensive Programming

**Always validate inputs:**

```java
public class Product {
    public Product(String name, double price) {
        this.name = Validators.requireNonEmpty(name, "name");
        this.price = Validators.requirePositive(price, "price");
    }
}
```

#### 2. Immutable IDs

**Use IDGenerator for all identifiers:**

```java
public class MyClass {
    private final int id;  // Final - never changes
    
    public MyClass() {
        this.id = IDGenerator.nextGenericId();
    }
}
```

#### 3. Validation in Setters

**Validate in both constructors AND setters:**

```java
public void setName(String name) {
    this.name = Validators.requireNonEmpty(name, "name");
}
```

#### 4. Proper Encapsulation

**No public mutable fields:**

```java
// BAD
public class Cat {
    public int x;  // Public mutable field
}

// GOOD
public class Cat {
    private int x;  // Private field
    
    public int getX() { return x; }
    public void setX(int x) { this.x = x; }
}
```

#### 5. Clear toString()

**Override toString() for debugging:**

```java
@Override
public String toString() {
    return String.format("Product [ID: %d, Name: %s, Price: $%.2f]",
        id, name, price);
}
```

#### 6. Thread Safety

**Use atomic operations for shared state:**

```java
// Use IDGenerator for thread-safe counters
int id = IDGenerator.nextProductId();

// Don't create your own static counters
```

#### 7. Overflow Protection

**Check for overflow in arithmetic:**

```java
public void heal(int amount) {
    if (health > Integer.MAX_VALUE - amount) {
        health = Integer.MAX_VALUE;
    } else {
        health += amount;
    }
}
```

### Naming Conventions

- **Classes**: `PascalCase` (e.g., `BankAccount`, `GameCharacter`)
- **Methods**: `camelCase` (e.g., `calculateTotal`, `addCourse`)
- **Variables**: `camelCase` (e.g., `productId`, `userName`)
- **Constants**: `UPPER_SNAKE_CASE` (e.g., `MAX_CAPACITY`, `MIN_BALANCE`)
- **Packages**: `lowercase` (e.g., `validation`, `utilities`)

### Documentation

**Add JavaDoc for public APIs:**

```java
/**
 * Calculates the total cost of the bouquet.
 * 
 * @return the total cost (unit price × quantity)
 * @throws ArithmeticException if overflow occurs
 */
public double getCost() {
    // ...
}
```

## 🧪 Testing

### Running Tests

```bash
# Build first
python3 build.py --clean

# Run test classes
java -cp out DefensiveTest
java -cp out TestProduct
java -cp out TestPerson
```

### Writing Tests

1. **Test validation logic**:
   ```java
   // Test that null is rejected
   try {
       new Product(null, 10, 50.0);
       fail("Should throw exception");
   } catch (IllegalArgumentException e) {
       // Expected
   }
   ```

2. **Test edge cases**:
   - Null inputs
   - Negative values
   - Zero values
   - Maximum values
   - Empty collections

3. **Test positive cases**:
   ```java
   Product p = new Product("Laptop", 95, 999.99);
   assertEquals(94999.05, p.getItemValue(), 0.01);
   ```

## 📤 Pull Request Process

### Before Submitting

1. **Ensure code compiles**:
   ```bash
   python3 build.py --clean
   ```

2. **Run quality checks**:
   ```bash
   python3 quality.py
   ```

3. **Test your changes**:
   ```bash
   java -cp out RelevantTestClass
   ```

4. **Update documentation** if needed

### PR Description Template

```markdown
## Description
Brief description of changes.

## Type of Change
- [ ] Bug fix
- [ ] New feature
- [ ] Refactoring
- [ ] Documentation
- [ ] Security fix

## Changes Made
- List key changes
- Be specific

## Testing
Describe testing done:
- [ ] Compiled successfully
- [ ] Ran quality checks
- [ ] Manual testing performed

## Checklist
- [ ] Code follows style guidelines
- [ ] Added/updated tests
- [ ] Updated documentation
- [ ] No new quality violations
- [ ] Commit messages follow convention
```

### Review Process

1. Automated checks must pass
2. Code review by maintainer
3. Address feedback
4. Approval and merge

### After Merge

- Delete your feature branch
- Pull latest changes:
  ```bash
  git checkout main
  git pull origin main
  ```

## 🐛 Reporting Bugs

### Before Reporting

1. Check if bug already reported
2. Try to reproduce with minimal example
3. Gather system information

### Bug Report Template

```markdown
**Describe the bug**
Clear description of the issue.

**To Reproduce**
Steps to reproduce:
1. Run command '...'
2. Enter input '...'
3. See error

**Expected behavior**
What you expected to happen.

**Actual behavior**
What actually happened.

**Environment**
- Java version: [e.g., 17.0.17]
- OS: [e.g., Ubuntu 22.04]
- Python version: [e.g., 3.9.7]

**Additional context**
Any other relevant information.
```

## 💡 Feature Requests

### Template

```markdown
**Is your feature request related to a problem?**
Description of the problem.

**Describe the solution you'd like**
Clear description of desired behavior.

**Describe alternatives considered**
Other approaches you've considered.

**Additional context**
Mockups, examples, or other info.
```

## 📖 Resources

- [Java Documentation](https://docs.oracle.com/en/java/)
- [Conventional Commits](https://www.conventionalcommits.org/)
- [Git Best Practices](https://git-scm.com/book/en/v2)

## ❓ Questions?

Feel free to:
- Open an issue with questions
- Check existing documentation
- Review closed issues/PRs

---

**Thank you for contributing! Your efforts help make this project better for everyone.** 🎉
