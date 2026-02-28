package com.abel.ead.ch2_oop.inheritance;

/**
 * ============================================================
 *  CHAPTER 2 – OOP CONCEPT 3: INHERITANCE
 * ============================================================
 *
 *  THEORY:
 *  -------
 *  Inheritance lets a SUBCLASS acquire the fields and methods
 *  of a SUPERCLASS.  It models an "IS-A" relationship:
 *    - CreditCardPayment IS-A Payment
 *    - BankTransferPayment IS-A Payment
 *
 *  KEY KEYWORDS:
 *    extends   – creates a subclass
 *    super(…)  – calls the parent constructor
 *    super.m() – calls the parent version of method m()
 *    @Override – signals we are replacing a parent method
 *    abstract  – must be implemented by every subclass
 *    final     – cannot be overridden in subclasses
 *
 *  ABSTRACT CLASS RULES:
 *    - Cannot be instantiated directly (no 'new Payment()')
 *    - Can have constructors (called via super())
 *    - Can mix concrete + abstract methods
 *    - Subclass MUST implement all abstract methods
 *      (or itself be declared abstract)
 *
 *  Prepared by : Abel Tadesse
 *  Course      : Enterprise Application Development (Year 5)
 * ============================================================
 */
public abstract class Payment {

    // ── Fields shared by ALL payment types ───────────────────
    protected double amount;    // 'protected' = visible to subclasses
    protected String currency;
    protected String reference; // unique transaction reference

    // ── Constructor (called by subclasses via super()) ────────
    /**
     * Because this is abstract, subclasses MUST call super()
     * to properly initialise the shared state.
     */
    public Payment(double amount, String currency, String reference) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Payment amount must be positive.");
        }
        this.amount    = amount;
        this.currency  = currency;
        this.reference = reference;
    }

    // ── ABSTRACT method – every subclass MUST implement this ──
    /**
     * Each payment type processes differently.
     * We declare the CONTRACT here; subclasses provide the BODY.
     */
    public abstract void processPayment();

    // ── CONCRETE methods – inherited by ALL subclasses ────────
    /**
     * Returns a formatted amount string.
     * All subclasses inherit this for free.
     */
    public String getFormattedAmount() {
        return String.format("%s %.2f", currency, amount);
    }

    /**
     * Prints a receipt header – shared logic, no duplication.
     * Subclasses can call this then add their own details.
     */
    public void printReceipt() {
        System.out.println("==============================");
        System.out.println("  PAYMENT RECEIPT");
        System.out.println("  Ref      : " + reference);
        System.out.println("  Amount   : " + getFormattedAmount());
        System.out.println("  Type     : " + getClass().getSimpleName());
        System.out.println("==============================");
    }

    // ── FINAL method – cannot be overridden by subclasses ─────
    /**
     * Validates that the payment amount is within daily limits.
     * Marked 'final' so subclasses cannot bypass the check.
     */
    public final boolean isWithinDailyLimit(double dailyLimit) {
        return amount <= dailyLimit;
    }

    // ── Getters ───────────────────────────────────────────────
    public double getAmount()    { return amount; }
    public String getCurrency()  { return currency; }
    public String getReference() { return reference; }

    @Override
    public String toString() {
        return String.format("%s[ref=%s, amount=%s]",
                getClass().getSimpleName(), reference, getFormattedAmount());
    }
}
