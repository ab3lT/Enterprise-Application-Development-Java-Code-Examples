package com.abel.ead.ch2_oop.encapsulation;

/**
 * ============================================================
 *  DEMO: Encapsulation in action
 * ============================================================
 *
 *  This demo shows:
 *    1. How encapsulation protects state from invalid values
 *    2. How validation runs automatically through setters
 *    3. How attempting to bypass encapsulation fails
 * ============================================================
 */
public class EncapsulationDemo {

    public static void main(String[] args) {

        System.out.println("=== ENCAPSULATION DEMO ===\n");

        // ── Valid object creation ─────────────────────────────
        Employee emp = new Employee("Abel Tadesse", 45000.00, "Engineering", 25);
        System.out.println("Created: " + emp);
        System.out.println();

        // ── Valid salary update via setter ────────────────────
        System.out.println("Updating salary to 55000:");
        emp.setSalary(55000.00);
        System.out.println("After update: " + emp);
        System.out.println();

        // ── Giving a raise through a business method ──────────
        emp.giveRaise(10.0); // 10% raise
        System.out.println("After raise: " + emp);
        System.out.println();

        // ── Demonstrating protection with invalid values ──────
        System.out.println("--- Attempting invalid operations ---");

        // Attempt 1: negative salary
        try {
            emp.setSalary(-5000);
        } catch (IllegalArgumentException e) {
            System.out.println("[BLOCKED] Negative salary: " + e.getMessage());
        }

        // Attempt 2: excessive salary
        try {
            emp.setSalary(999_999);
        } catch (IllegalArgumentException e) {
            System.out.println("[BLOCKED] Excessive salary: " + e.getMessage());
        }

        // Attempt 3: invalid age
        try {
            Employee invalid = new Employee("Test User", 30000, "HR", 15);
        } catch (IllegalArgumentException e) {
            System.out.println("[BLOCKED] Invalid age: " + e.getMessage());
        }

        // Attempt 4: blank department
        try {
            emp.setDepartment("   ");
        } catch (IllegalArgumentException e) {
            System.out.println("[BLOCKED] Blank department: " + e.getMessage());
        }

        System.out.println("\nFinal (unchanged after failed attempts): " + emp);

        /*
         * NOTE ON DIRECT FIELD ACCESS:
         * Without encapsulation you could write: emp.salary = -999
         * But since salary is PRIVATE, this line would not compile:
         *
         *   emp.salary = -5000;  // COMPILE ERROR: salary has private access
         *
         * This is the power of encapsulation – invalid state is
         * STRUCTURALLY IMPOSSIBLE, not just a convention.
         */
    }
}
