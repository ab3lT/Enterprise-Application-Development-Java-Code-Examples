package com.abel.ead.ch2_oop.classes;

/**
 * ============================================================
 *  CHAPTER 2 – OOP CONCEPT 1: CLASSES AND OBJECTS
 * ============================================================
 *
 *  THEORY:
 *  -------
 *  A CLASS is a blueprint / template that defines:
 *    - Fields  (state  / data)
 *    - Methods (behaviour / actions)
 *
 *  An OBJECT is a specific runtime instance of a class.
 *  Each object has its OWN copy of the fields.
 *
 *  KEY TERMS:
 *    - Constructor : special method called when 'new' is used
 *    - 'this'      : refers to the current object instance
 *    - new         : allocates memory and calls the constructor
 *
 *  Prepared by : Abel Tadesse
 *  Course      : Enterprise Application Development (Year 5)
 * ============================================================
 */
public class BankAccount {

    // ── FIELDS (state) ──────────────────────────────────────
    // 'private' means only THIS class can access these directly
    private String accountNumber;
    private double balance;
    private String owner;

    // ── CONSTRUCTOR ─────────────────────────────────────────
    /**
     * A constructor has the same name as the class and no return type.
     * It is called automatically when you write: new BankAccount(...)
     *
     * @param accountNumber unique account identifier
     * @param owner         the account holder's name
     * @param initialBalance starting balance (must be >= 0)
     */
    public BankAccount(String accountNumber, String owner, double initialBalance) {
        // 'this.field' refers to the object's field
        // 'field'      refers to the parameter (they share the same name)
        this.accountNumber = accountNumber;
        this.owner         = owner;

        // Validate before assigning – never trust input blindly
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Initial balance cannot be negative");
        }
        this.balance = initialBalance;
    }

    // ── METHODS (behaviour) ─────────────────────────────────

    /**
     * Deposits money into the account.
     * Notice: we only change state through a method – not directly.
     * This is the beginning of ENCAPSULATION (next concept).
     */
    public void deposit(double amount) {
        if (amount <= 0) {
            System.out.println("Deposit amount must be positive. Ignored.");
            return;
        }
        balance += amount;
        System.out.printf("[DEPOSIT] £%.2f deposited. New balance: £%.2f%n", amount, balance);
    }

    /**
     * Withdraws money if sufficient balance exists.
     * Returns true if successful, false otherwise.
     */
    public boolean withdraw(double amount) {
        if (amount <= 0) {
            System.out.println("Withdrawal amount must be positive.");
            return false;
        }
        if (amount > balance) {
            System.out.println("Insufficient funds.");
            return false;
        }
        balance -= amount;
        System.out.printf("[WITHDRAW] £%.2f withdrawn. New balance: £%.2f%n", amount, balance);
        return true;
    }

    /**
     * Returns a formatted summary of the account.
     * toString() is a special method – called automatically when you print an object.
     */
    @Override
    public String toString() {
        return String.format("Account[%s | Owner: %s | Balance: £%.2f]",
                accountNumber, owner, balance);
    }

    // ── GETTERS (read-only access to private fields) ─────────
    public String getAccountNumber() { return accountNumber; }
    public String getOwner()         { return owner; }
    public double getBalance()       { return balance; }
}
