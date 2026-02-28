package com.abel.ead.ch2_oop.inheritance;

/**
 * Subclass 2 of Payment – Bank Transfer.
 */
public class BankTransferPayment extends Payment {

    private String iban;
    private String bankName;

    public BankTransferPayment(double amount, String currency,
                                String reference, String iban, String bankName) {
        super(amount, currency, reference);
        this.iban     = iban;
        this.bankName = bankName;
    }

    @Override
    public void processPayment() {
        System.out.println("[BANK TRANSFER] Processing payment...");
        System.out.println("  IBAN    : " + maskIban(iban));
        System.out.println("  Bank    : " + bankName);
        System.out.println("  Amount  : " + getFormattedAmount());
        System.out.println("  Status  : PENDING (1-3 business days)");
    }

    private String maskIban(String iban) {
        if (iban == null || iban.length() < 8) return "****";
        // Show only first 4 and last 4 characters
        return iban.substring(0, 4) + "***" + iban.substring(iban.length() - 4);
    }
}
