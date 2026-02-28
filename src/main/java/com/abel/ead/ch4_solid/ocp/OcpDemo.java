package com.abel.ead.ch4_solid.ocp;

import java.util.List;

/**
 * ============================================================
 *  CHAPTER 4 – SOLID PRINCIPLE 2: OPEN/CLOSED PRINCIPLE (OCP)
 * ============================================================
 *
 *  "Software entities should be OPEN for extension
 *   but CLOSED for modification."
 *                                      – Bertrand Meyer
 *
 *  MEANING:
 *  When adding new behaviour, you should ADD new code (extend),
 *  NOT change existing, tested code (modify).
 *
 *  HOW TO SPOT A VIOLATION:
 *   - A long if-else or switch-case on a type field
 *   - Adding a new feature requires editing multiple existing files
 *   - Every new requirement breaks existing tests
 *
 *  HOW TO FIX:
 *   - Extract an interface for the varying behaviour
 *   - Create a new class implementing that interface
 *   - The original class never needs to change
 *
 *  Prepared by : Abel Tadesse
 *  Course      : Enterprise Application Development (Year 5)
 * ============================================================
 */
public class OcpDemo {

    // ═══════════════════════════════════════════════════════
    // ❌ VIOLATION – adding a new discount type requires
    //   modifying the existing OrderPricer class
    // ═══════════════════════════════════════════════════════

    static class BadOrderPricer {
        /**
         * Every time a new discount type is added (VIP, Flash, Coupon)
         * we have to come back and MODIFY this method.
         * This risks breaking the existing STUDENT and EMPLOYEE branches.
         */
        public double calculatePrice(double price, String discountType) {
            if ("STUDENT".equals(discountType)) {
                return price * 0.80;           // 20% off
            } else if ("EMPLOYEE".equals(discountType)) {
                return price * 0.70;           // 30% off
            } else if ("SEASONAL".equals(discountType)) {
                return price * 0.85;           // 15% off
            }
            // ← Every new discount type means editing HERE
            return price;                      // no discount
        }
    }


    // ═══════════════════════════════════════════════════════
    // ✅ OCP COMPLIANT – add new discounts by adding new classes
    // ═══════════════════════════════════════════════════════

    /**
     * The ABSTRACTION: DiscountStrategy is the extension point.
     * OrderPricer depends on this – it never changes.
     */
    interface DiscountStrategy {
        double applyDiscount(double price);
        String getDescription();
    }

    // ── Each discount type is a separate, focused class ──────

    static class NoDiscount implements DiscountStrategy {
        @Override
        public double applyDiscount(double price) { return price; }
        @Override
        public String getDescription() { return "No discount applied"; }
    }

    static class StudentDiscount implements DiscountStrategy {
        private static final double RATE = 0.20;  // 20% off

        @Override
        public double applyDiscount(double price) {
            return price * (1 - RATE);
        }
        @Override
        public String getDescription() {
            return String.format("Student discount (%.0f%% off)", RATE * 100);
        }
    }

    static class EmployeeDiscount implements DiscountStrategy {
        @Override
        public double applyDiscount(double price) { return price * 0.70; }
        @Override
        public String getDescription() { return "Employee discount (30% off)"; }
    }

    static class SeasonalDiscount implements DiscountStrategy {
        @Override
        public double applyDiscount(double price) { return price * 0.85; }
        @Override
        public String getDescription() { return "Seasonal sale (15% off)"; }
    }

    // ── Adding a NEW discount requires only a NEW CLASS ──────
    // We do NOT touch OrderPricer, NoDiscount, StudentDiscount, etc.
    static class VipDiscount implements DiscountStrategy {
        private final double flatDeduction;

        public VipDiscount(double flatDeduction) {
            this.flatDeduction = flatDeduction;
        }

        @Override
        public double applyDiscount(double price) {
            return Math.max(0, price - flatDeduction);
        }
        @Override
        public String getDescription() {
            return String.format("VIP flat deduction (£%.2f off)", flatDeduction);
        }
    }

    /**
     * ✅ OrderPricer is CLOSED for modification.
     * It delegates to DiscountStrategy – it doesn't know or care
     * which concrete strategy is used.
     * It will never need to change when new discounts are added.
     */
    static class OrderPricer {
        private final DiscountStrategy discountStrategy;

        public OrderPricer(DiscountStrategy discountStrategy) {
            this.discountStrategy = discountStrategy;
        }

        public double calculateTotal(double basePrice) {
            double finalPrice = discountStrategy.applyDiscount(basePrice);
            System.out.printf("  Base: £%.2f | %s | Final: £%.2f%n",
                    basePrice, discountStrategy.getDescription(), finalPrice);
            return finalPrice;
        }
    }


    // ═══════════════════════════════════════════════════════
    // MAIN
    // ═══════════════════════════════════════════════════════
    public static void main(String[] args) {

        System.out.println("=== OCP DEMO ===\n");

        double productPrice = 100.00;

        System.out.println("--- BAD: switch-case in a single method ---");
        BadOrderPricer bad = new BadOrderPricer();
        System.out.printf("STUDENT  : £%.2f%n", bad.calculatePrice(productPrice, "STUDENT"));
        System.out.printf("EMPLOYEE : £%.2f%n", bad.calculatePrice(productPrice, "EMPLOYEE"));
        System.out.printf("SEASONAL : £%.2f%n", bad.calculatePrice(productPrice, "SEASONAL"));
        System.out.println();

        System.out.println("--- GOOD: OCP-compliant with Strategy pattern ---");
        List<DiscountStrategy> strategies = List.of(
            new NoDiscount(),
            new StudentDiscount(),
            new EmployeeDiscount(),
            new SeasonalDiscount(),
            new VipDiscount(25.00)   // ← NEW discount, zero changes to OrderPricer
        );

        for (DiscountStrategy strategy : strategies) {
            OrderPricer pricer = new OrderPricer(strategy);
            pricer.calculateTotal(productPrice);
        }

        /*
         * SPRING BOOT CONNECTION:
         * ─────────────────────────────────────────────────
         * Spring Boot itself follows OCP:
         * - You add new @Component/@Service classes
         * - Spring auto-detects them (via component scanning)
         * - You never modify the ApplicationContext source code
         *
         * Similarly, Spring Security's filter chain is open for
         * extension (add new filters) but closed for modification
         * (you don't edit the existing filter classes).
         */
    }
}
