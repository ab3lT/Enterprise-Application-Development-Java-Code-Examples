package com.abel.ead.ch2_oop.abstraction;

/**
 * Concrete subclass 1 – Sales Report.
 * Provides implementations for all abstract steps.
 */
class SalesReportGenerator extends ReportGenerator {

    @Override
    protected void fetchData() {
        System.out.println("  [SALES] Querying sales database for Q4 data...");
    }

    @Override
    protected void formatData() {
        System.out.println("  [SALES] Formatting data as bar chart and summary table...");
    }

    @Override
    protected void exportReport() {
        System.out.println("  [SALES] Exporting to PDF and emailing to management...");
    }

    // Overrides the hook method with custom validation
    @Override
    protected void validateData() {
        System.out.println("  [SALES] Validating: checking for null values and duplicates...");
    }
}


/**
 * Concrete subclass 2 – Inventory Report.
 * Different implementation of the same abstract steps.
 */
class InventoryReportGenerator extends ReportGenerator {

    @Override
    protected void fetchData() {
        System.out.println("  [INVENTORY] Fetching stock levels from warehouse API...");
    }

    @Override
    protected void formatData() {
        System.out.println("  [INVENTORY] Formatting as table with low-stock highlights...");
    }

    @Override
    protected void exportReport() {
        System.out.println("  [INVENTORY] Exporting to Excel spreadsheet...");
    }
    // Does NOT override validateData() → uses the default hook
}


/**
 * ============================================================
 *  DEMO: Abstraction with Template Method Pattern
 * ============================================================
 */
class AbstractionDemo {

    public static void main(String[] args) {

        System.out.println("=== ABSTRACTION DEMO ===\n");

        // ── Cannot instantiate abstract class ────────────────
        // ReportGenerator gen = new ReportGenerator(); ← COMPILE ERROR
        // Abstract classes hide the implementation – they are templates only.

        // ── Using concrete subclasses ─────────────────────────
        ReportGenerator salesReport = new SalesReportGenerator();
        ReportGenerator invReport   = new InventoryReportGenerator();

        /*
         * KEY OBSERVATION:
         * We call generateReport() on both.
         * The ALGORITHM FLOW is IDENTICAL (defined in abstract class).
         * But the STEPS behave differently in each subclass.
         * The caller (this code) doesn't need to know HOW each
         * step works – that detail is ABSTRACTED away.
         */
        salesReport.generateReport("Q4 Sales Summary");
        invReport.generateReport("Warehouse Inventory");

        /*
         * REAL-WORLD MAPPING (Spring Boot):
         * ─────────────────────────────────
         * Spring Data's SimpleJpaRepository is an abstract-like base
         * that provides default CRUD implementations.
         * Your repository interfaces extend it and optionally
         * override methods – exactly the Template Method pattern.
         */
    }
}
