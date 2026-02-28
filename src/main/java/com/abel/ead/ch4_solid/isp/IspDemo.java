package com.abel.ead.ch4_solid.isp;

/**
 * ============================================================
 *  CHAPTER 4 – SOLID PRINCIPLE 4: INTERFACE SEGREGATION (ISP)
 * ============================================================
 *
 *  "Clients should not be forced to depend on interfaces
 *   they do not use."
 *                                      – Robert C. Martin
 *
 *  MEANING:
 *  Many small, focused interfaces are better than one
 *  large, fat interface.  A class should only implement
 *  the methods it actually needs.
 *
 *  HOW TO SPOT A VIOLATION:
 *   - A class implements an interface but throws
 *     UnsupportedOperationException in some methods
 *   - An interface has methods from multiple domains
 *   - Adding a method to an interface forces updates
 *     in many unrelated classes
 *
 *  Prepared by : Abel Tadesse
 *  Course      : Enterprise Application Development (Year 5)
 * ============================================================
 */
public class IspDemo {

    // ═══════════════════════════════════════════════════════
    // ❌ VIOLATION – Fat interface forces useless implementations
    // ═══════════════════════════════════════════════════════

    interface BadMultiFunctionDevice {
        void print(String content);
        void scan(String destination);
        void fax(String number, String content);
        void photocopy(int copies);
        void staple();         // Not all printers staple!
        void printInColour();  // Not all printers have colour!
    }

    /**
     * ❌ OldPrinter only prints, but is FORCED to implement
     * every method in the fat interface.
     * The UnsupportedOperationException is a classic LSP + ISP warning sign.
     */
    static class BadOldPrinter implements BadMultiFunctionDevice {
        @Override
        public void print(String content) {
            System.out.println("  [OLD PRINTER] Printing: " + content);
        }
        // Forced to implement things it can't do:
        @Override public void scan(String d)              { throw new UnsupportedOperationException("Cannot scan");        }
        @Override public void fax(String n, String c)     { throw new UnsupportedOperationException("Cannot fax");         }
        @Override public void photocopy(int c)            { throw new UnsupportedOperationException("Cannot photocopy");   }
        @Override public void staple()                    { throw new UnsupportedOperationException("Cannot staple");      }
        @Override public void printInColour()             { throw new UnsupportedOperationException("Cannot print colour");}
    }


    // ═══════════════════════════════════════════════════════
    // ✅ ISP COMPLIANT – small, focused interfaces
    // ═══════════════════════════════════════════════════════

    // Each interface represents ONE capability

    interface Printable {
        void print(String content);
    }

    interface Scannable {
        void scan(String destination);
    }

    interface Faxable {
        void fax(String number, String content);
    }

    interface Photocopiable {
        void photocopy(int numberOfCopies);
    }

    interface ColourPrintable extends Printable {
        void printInColour(String content, String colour);
    }

    // ── Each device implements ONLY what it supports ─────────

    /** Basic printer: only print */
    static class BasicPrinter implements Printable {
        @Override
        public void print(String content) {
            System.out.println("  [BASIC PRINTER] " + content);
        }
    }

    /** Office printer: print, scan, photocopy */
    static class OfficePrinter implements Printable, Scannable, Photocopiable {
        @Override
        public void print(String content) {
            System.out.println("  [OFFICE PRINTER] Printing: " + content);
        }
        @Override
        public void scan(String destination) {
            System.out.println("  [OFFICE PRINTER] Scanning to: " + destination);
        }
        @Override
        public void photocopy(int copies) {
            System.out.println("  [OFFICE PRINTER] Photocopying " + copies + " copies");
        }
    }

    /** Enterprise all-in-one: everything */
    static class EnterpriseDevice
            implements ColourPrintable, Scannable, Faxable, Photocopiable {

        @Override
        public void print(String content) {
            System.out.println("  [ENTERPRISE] B&W Print: " + content);
        }
        @Override
        public void printInColour(String content, String colour) {
            System.out.println("  [ENTERPRISE] Colour (" + colour + ") Print: " + content);
        }
        @Override
        public void scan(String destination) {
            System.out.println("  [ENTERPRISE] Scanning to: " + destination);
        }
        @Override
        public void fax(String number, String content) {
            System.out.println("  [ENTERPRISE] Faxing to " + number + ": " + content);
        }
        @Override
        public void photocopy(int copies) {
            System.out.println("  [ENTERPRISE] Photocopying " + copies + " copies");
        }
    }

    /** Service that only needs printing – depends on Printable, not the fat interface */
    static class DocumentService {
        private final Printable printer;  // ← depends only on what it needs

        public DocumentService(Printable printer) {
            this.printer = printer;
        }

        public void generateInvoice(String invoiceText) {
            System.out.println("  [DOC SERVICE] Generating invoice...");
            printer.print(invoiceText);
        }
    }


    // ═══════════════════════════════════════════════════════
    // MAIN
    // ═══════════════════════════════════════════════════════
    public static void main(String[] args) {

        System.out.println("=== ISP DEMO ===\n");

        System.out.println("--- BAD: Fat interface forces unused methods ---");
        BadOldPrinter bad = new BadOldPrinter();
        bad.print("Hello");
        try {
            bad.scan("USB");
        } catch (UnsupportedOperationException e) {
            System.out.println("  [RUNTIME ERROR] " + e.getMessage());
        }
        System.out.println();

        System.out.println("--- GOOD: ISP-compliant segregated interfaces ---");

        BasicPrinter basic  = new BasicPrinter();
        OfficePrinter office = new OfficePrinter();
        EnterpriseDevice ent = new EnterpriseDevice();

        // DocumentService accepts ANY Printable device
        DocumentService svc1 = new DocumentService(basic);
        DocumentService svc2 = new DocumentService(office);
        DocumentService svc3 = new DocumentService(ent);    // enterprise also satisfies Printable

        svc1.generateInvoice("INVOICE-001: £150.00");
        svc2.generateInvoice("INVOICE-002: £300.00");
        svc3.generateInvoice("INVOICE-003: £750.00");
        System.out.println();

        // Office printer capabilities
        System.out.println("--- Office printer scanning and copying ---");
        office.scan("/network/scans");
        office.photocopy(3);
        System.out.println();

        // Enterprise full capabilities
        System.out.println("--- Enterprise all-in-one device ---");
        ent.printInColour("ANNUAL REPORT", "blue");
        ent.fax("+44 20 7946 0958", "Signed contract attached");
        ent.photocopy(10);

        /*
         * SPRING BOOT CONNECTION:
         * ─────────────────────────────────────────────────
         * Spring Data follows ISP with layered repository interfaces:
         *
         *   Repository                (marker only)
         *     └── CrudRepository      (basic CRUD)
         *           └── PagingAndSortingRepository  (+ paging)
         *                 └── JpaRepository          (+ JPA-specific)
         *
         * You pick the interface with ONLY the features you need.
         * This is ISP applied to a framework design.
         */
    }
}
