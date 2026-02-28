package com.abel.ead.ch2_oop.abstraction;

/**
 * ============================================================
 *  CHAPTER 2 – OOP CONCEPT 5: ABSTRACTION
 * ============================================================
 *
 *  THEORY:
 *  -------
 *  Abstraction = hiding HOW something works,
 *                exposing WHAT it can do.
 *
 *  Example: When you drive a car, you don't know how the
 *  engine works internally. You just press the accelerator.
 *  The internal complexity is ABSTRACTED away from you.
 *
 *  IN JAVA:
 *    - abstract classes  – partial abstraction
 *    - interfaces        – full abstraction (no implementation state)
 *
 *  TEMPLATE METHOD PATTERN (here):
 *  --------------------------------
 *  Define the SKELETON of an algorithm in the base class.
 *  Let subclasses fill in the specific steps.
 *  The FLOW is fixed; the DETAILS vary by subclass.
 *
 *  Prepared by : Abel Tadesse
 *  Course      : Enterprise Application Development (Year 5)
 * ============================================================
 */
public abstract class ReportGenerator {

    // ── TEMPLATE METHOD – final so subclasses cannot reorder steps
    /**
     * This method defines the FIXED ALGORITHM SKELETON.
     * It is 'final' so no subclass can change the overall flow.
     * The individual steps are abstract – subclasses customise them.
     */
    public final void generateReport(String title) {
        System.out.println("=== Generating Report: " + title + " ===");
        fetchData();       // Step 1 – subclass provides
        validateData();    // Step 2 – shared default (can override)
        formatData();      // Step 3 – subclass provides
        applyBranding();   // Step 4 – shared, non-overridable
        exportReport();    // Step 5 – subclass provides
        System.out.println("=== Report Complete ===\n");
    }

    // ── ABSTRACT STEPS – subclasses MUST implement ───────────
    protected abstract void fetchData();
    protected abstract void formatData();
    protected abstract void exportReport();

    // ── HOOK METHODS – subclasses MAY override ────────────────
    /**
     * Hook method: has a default implementation but subclasses
     * can override to customise validation behaviour.
     */
    protected void validateData() {
        System.out.println("  [DEFAULT] Validating data integrity...");
    }

    // ── INVARIANT STEP – fixed behaviour, no override allowed ─
    private void applyBranding() {
        System.out.println("  [BRANDING] Applying company logo and footer...");
    }
}
