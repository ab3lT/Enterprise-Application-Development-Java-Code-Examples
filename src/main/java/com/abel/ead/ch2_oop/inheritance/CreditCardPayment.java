package com.abel.ead.ch2_oop.inheritance;

/**
 * Subclass 1 of Payment.
 *
 * CreditCardPayment IS-A Payment.
 * It INHERITS: amount, currency, reference, getFormattedAmount(),
 *              printReceipt(), isWithinDailyLimit()
 * It ADDS:     cardNumber, cardHolder (credit-card-specific state)
 * It PROVIDES: processPayment() (mandatory abstract method)
 */
public class CreditCardPayment extends Payment {

    // ── Fields specific to credit card payments ───────────────
    private String cardNumber;   // masked e.g. **** **** **** 1234
    private String cardHolder;

    // ── Constructor ───────────────────────────────────────────
    /**
     * We MUST call super() as the FIRST statement.
     * This initialises the shared Payment fields.
     */
    public CreditCardPayment(double amount, String currency,
                             String reference, String cardNumber,
                             String cardHolder) {
        super(amount, currency, reference);   // calls Payment constructor
        this.cardNumber = maskCardNumber(cardNumber);
        this.cardHolder = cardHolder;
    }

    // ── Mandatory: implement the abstract method ──────────────
    @Override
    public void processPayment() {
        System.out.println("[CREDIT CARD] Processing payment...");
        System.out.println("  Card    : " + cardNumber);
        System.out.println("  Holder  : " + cardHolder);
        System.out.println("  Amount  : " + getFormattedAmount()); // inherited method
        System.out.println("  Status  : APPROVED");
    }

    // ── Override an inherited method ──────────────────────────
    /**
     * We extend the parent's printReceipt() with extra card details.
     * super.printReceipt() calls the PARENT version first.
     */
    @Override
    public void printReceipt() {
        super.printReceipt();                       // reuse parent logic
        System.out.println("  Card    : " + cardNumber); // add extra line
        System.out.println("==============================");
    }

    // ── Private helper method ─────────────────────────────────
    /** Masks all but the last 4 digits of the card number. */
    private String maskCardNumber(String raw) {
        if (raw == null || raw.length() < 4) return "****";
        return "**** **** **** " + raw.substring(raw.length() - 4);
    }

    public String getCardHolder() { return cardHolder; }
}
