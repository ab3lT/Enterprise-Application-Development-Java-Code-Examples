package com.abel.ead.ch2_oop.inheritance;

import java.util.ArrayList;
import java.util.List;

/**
 * ============================================================
 *  DEMO: Inheritance in action
 * ============================================================
 *
 *  This demo demonstrates:
 *    1. Superclass (Payment) cannot be instantiated directly
 *    2. Subclasses inherit fields and methods from Payment
 *    3. Each subclass provides its own processPayment()
 *    4. Inherited methods (printReceipt, isWithinDailyLimit)
 *       work on ALL payment types
 *    5. A List<Payment> can hold ANY subclass (polymorphism
 *       is previewed here – explained fully in next section)
 * ============================================================
 */
public class InheritanceDemo {

    public static void main(String[] args) {

        System.out.println("=== INHERITANCE DEMO ===\n");

        // ── Cannot instantiate abstract class ────────────────
        // Payment p = new Payment(...)  ← COMPILE ERROR
        // Abstract classes are templates only!

        // ── Creating subclass objects ─────────────────────────
        CreditCardPayment ccPay = new CreditCardPayment(
            150.00, "GBP", "TXN-001", "4111111111111234", "Abel Tadesse");

        BankTransferPayment btPay = new BankTransferPayment(
            2500.00, "EUR", "TXN-002", "DE89370400440532013000", "Deutsche Bank");

        // ── Calling the implemented abstract method ───────────
        System.out.println("--- Credit Card Payment ---");
        ccPay.processPayment();
        System.out.println();

        System.out.println("--- Bank Transfer Payment ---");
        btPay.processPayment();
        System.out.println();

        // ── Calling INHERITED methods (defined in Payment) ────
        System.out.println("--- Receipts (using inherited printReceipt()) ---");
        ccPay.printReceipt();
        System.out.println();

        // ── Calling the FINAL inherited method ───────────────
        double dailyLimit = 1000.00;
        System.out.printf("CC  payment within £%.0f limit? %b%n",
                dailyLimit, ccPay.isWithinDailyLimit(dailyLimit));
        System.out.printf("BT  payment within £%.0f limit? %b%n",
                dailyLimit, btPay.isWithinDailyLimit(dailyLimit));

        // ── instanceof – checking type at runtime ─────────────
        System.out.println();
        Payment unknown = ccPay;  // treat as parent type
        if (unknown instanceof CreditCardPayment card) {
            // Java 16+ pattern matching for instanceof
            System.out.println("Holder: " + card.getCardHolder());
        }

        // ── Polymorphic list (all subtypes stored as Payment) ─
        List<Payment> batch = new ArrayList<>();
        batch.add(ccPay);
        batch.add(btPay);

        System.out.println("\n--- Processing batch of payments ---");
        for (Payment payment : batch) {
            // At runtime Java decides which processPayment() to call
            payment.processPayment();
            System.out.println();
        }
    }
}
