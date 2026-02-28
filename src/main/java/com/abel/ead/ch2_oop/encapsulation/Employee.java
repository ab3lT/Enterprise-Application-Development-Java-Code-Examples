package com.abel.ead.ch2_oop.encapsulation;

/**
 * ============================================================
 *  CHAPTER 2 – OOP CONCEPT 2: ENCAPSULATION
 * ============================================================
 *
 *  THEORY:
 *  -------
 *  Encapsulation = bundling data + methods in one unit,
 *  AND restricting direct access to internal state.
 *
 *  WHY IT MATTERS:
 *    - Protects object integrity (prevents invalid state)
 *    - Allows internal implementation to change without
 *      breaking external code (loose coupling)
 *    - Forces state changes to go through validated methods
 *
 *  HOW WE ACHIEVE IT IN JAVA:
 *    1. Declare fields as PRIVATE
 *    2. Provide PUBLIC getters (read access)
 *    3. Provide PUBLIC setters WITH VALIDATION (write access)
 *    4. Or use constructor-only assignment (immutable objects)
 *
 *  Prepared by : Abel Tadesse
 *  Course      : Enterprise Application Development (Year 5)
 * ============================================================
 */
public class Employee {

    // ── PRIVATE fields – no direct access from outside ───────
    // Bad external code like: emp.salary = -9999 is IMPOSSIBLE
    private String name;
    private double salary;
    private String department;
    private int    age;

    // ── CONSTRUCTOR ──────────────────────────────────────────
    /**
     * We use the setter inside the constructor so that
     * validation runs even during object creation.
     * This ensures the object is ALWAYS in a valid state.
     */
    public Employee(String name, double salary, String department, int age) {
        this.name = name;
        setSalary(salary);           // validation applied on construction
        setDepartment(department);   // validation applied on construction
        setAge(age);                 // validation applied on construction
    }

    // ── GETTERS (READ access) ─────────────────────────────────
    // Public read access is fine – we're just exposing a value

    public String getName()       { return name; }
    public double getSalary()     { return salary; }
    public String getDepartment() { return department; }
    public int    getAge()        { return age; }

    // ── SETTERS (WRITE access WITH validation) ────────────────
    // Validation inside setters enforces BUSINESS RULES

    /**
     * Salary must be positive and at most 500,000.
     * Without encapsulation, nothing stops: emp.salary = -999
     */
    public void setSalary(double salary) {
        if (salary < 0) {
            throw new IllegalArgumentException(
                "Salary cannot be negative. Provided: " + salary);
        }
        if (salary > 500_000) {
            throw new IllegalArgumentException(
                "Salary exceeds maximum allowed (500,000). Provided: " + salary);
        }
        this.salary = salary;
    }

    /**
     * Department cannot be null or blank.
     */
    public void setDepartment(String department) {
        if (department == null || department.isBlank()) {
            throw new IllegalArgumentException("Department cannot be empty.");
        }
        this.department = department.trim();
    }

    /**
     * Age must be between 18 and 70 for an employee.
     */
    public void setAge(int age) {
        if (age < 18 || age > 70) {
            throw new IllegalArgumentException(
                "Employee age must be between 18 and 70. Provided: " + age);
        }
        this.age = age;
    }

    /**
     * Name field – no setter provided intentionally.
     * Name is set once at construction and cannot be changed.
     * This makes the 'name' field EFFECTIVELY IMMUTABLE.
     */

    // ── BEHAVIOUR METHODS ────────────────────────────────────

    /**
     * A raise is a controlled, validated state change.
     * Percentage must be between 1% and 50%.
     */
    public void giveRaise(double percentageIncrease) {
        if (percentageIncrease <= 0 || percentageIncrease > 50) {
            throw new IllegalArgumentException(
                "Raise must be between 1% and 50%. Provided: " + percentageIncrease);
        }
        double increase = salary * (percentageIncrease / 100.0);
        salary += increase;
        System.out.printf("[RAISE] %s received a %.1f%% raise. New salary: £%.2f%n",
                name, percentageIncrease, salary);
    }

    @Override
    public String toString() {
        return String.format("Employee[Name: %s | Dept: %s | Age: %d | Salary: £%.2f]",
                name, department, age, salary);
    }
}
