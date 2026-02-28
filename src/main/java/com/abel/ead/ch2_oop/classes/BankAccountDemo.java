package com.abel.ead.ch2_oop.classes;

/**
 * ============================================================
 *  DEMO: Creating and using BankAccount objects
 * ============================================================
 *
 *  Run this class to see how multiple objects (instances)
 *  can exist independently from the same class blueprint.
 *
 *  KEY OBSERVATIONS:
 *    1. acc1 and acc2 are TWO separate objects in memory.
 *    2. Changing acc1's balance does NOT affect acc2.
 *    3. Both share the same CLASS (blueprint) but hold
 *       their own independent STATE (data).
 * ============================================================
 */
public class BankAccountDemo {

    public static void main(String[] args) {

        System.out.println("=== CLASSES AND OBJECTS DEMO ===\n");

        // ── Creating objects using 'new' keyword ─────────────
        // Each call to 'new' creates a SEPARATE object in memory
        BankAccount acc1 = new BankAccount("ACC001", "Abel Tadesse", 1000.00);
        BankAccount acc2 = new BankAccount("ACC002", "Bob Smith",     500.00);

        // ── Printing objects (calls toString() automatically) ─
        System.out.println("Initial state:");
        System.out.println(acc1);   // calls acc1.toString()
        System.out.println(acc2);   // calls acc2.toString()
        System.out.println();

        // ── Calling methods on objects ────────────────────────
        System.out.println("Performing transactions on acc1 only:");
        acc1.deposit(200.00);
        acc1.withdraw(50.00);
        System.out.println();

        // ── Prove objects are independent ─────────────────────
        System.out.println("Final state – notice acc2 is UNCHANGED:");
        System.out.println(acc1);   // acc1 was modified
        System.out.println(acc2);   // acc2 is untouched

        // ── Accessing fields via getters ───────────────────────
        System.out.printf("%nAcc1 owner : %s%n", acc1.getOwner());
        System.out.printf("Acc1 balance: £%.2f%n", acc1.getBalance());
    }
}
