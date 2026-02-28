package com.abel.ead.ch4_solid.lsp;

/**
 * ============================================================
 *  CHAPTER 4 – SOLID PRINCIPLE 3: LISKOV SUBSTITUTION (LSP)
 * ============================================================
 *
 *  "Objects of a subclass should be SUBSTITUTABLE for objects
 *   of the superclass without altering program correctness."
 *                                      – Barbara Liskov, 1987
 *
 *  MEANING:
 *  If you have code that works with a Shape, it must work
 *  correctly with ANY subclass of Shape (Circle, Rectangle…)
 *  without needing to know which subclass it is.
 *
 *  LSP IS VIOLATED WHEN:
 *   - A subclass throws an unexpected exception
 *   - A subclass weakens post-conditions (returns less than promised)
 *   - A subclass strengthens pre-conditions (demands more than parent)
 *   - You need instanceof checks to handle subclasses specially
 *
 *  Prepared by : Abel Tadesse
 *  Course      : Enterprise Application Development (Year 5)
 * ============================================================
 */
public class LspDemo {

    // ═══════════════════════════════════════════════════════
    // ❌ VIOLATION – Square extends Rectangle but breaks the contract
    // ═══════════════════════════════════════════════════════

    static class BadRectangle {
        protected int width;
        protected int height;

        public void setWidth(int w)  { this.width  = w; }
        public void setHeight(int h) { this.height = h; }
        public int  getArea()        { return width * height; }
    }

    /**
     * A Square IS-A Rectangle mathematically.
     * But in code, Square VIOLATES the Rectangle contract:
     * Rectangle says: "setting width leaves height unchanged"
     * Square says:    "setting width ALSO changes height"
     *
     * Code that relies on the Rectangle contract will BREAK
     * when given a Square.
     */
    static class BadSquare extends BadRectangle {
        @Override
        public void setWidth(int w) {
            // ❌ Breaks contract: also changes height!
            this.width  = w;
            this.height = w;
        }

        @Override
        public void setHeight(int h) {
            // ❌ Breaks contract: also changes width!
            this.width  = h;
            this.height = h;
        }
    }

    /** This function works for Rectangle but BREAKS for BadSquare */
    static void testRectangleContract(BadRectangle r) {
        r.setWidth(4);
        r.setHeight(5);
        int area = r.getArea();
        System.out.println("  setWidth(4), setHeight(5) → area = " + area +
                           (area == 20 ? " ✓" : " ✗ (expected 20!)"));
    }


    // ═══════════════════════════════════════════════════════
    // ✅ LSP COMPLIANT – use a common abstraction, not inheritance
    // ═══════════════════════════════════════════════════════

    interface Shape {
        double area();
        String describe();
    }

    static class GoodRectangle implements Shape {
        private final double width;
        private final double height;

        public GoodRectangle(double width, double height) {
            this.width  = width;
            this.height = height;
        }

        @Override
        public double area()     { return width * height; }

        @Override
        public String describe() {
            return String.format("Rectangle(%.0fx%.0f) area=%.2f", width, height, area());
        }
    }

    static class GoodSquare implements Shape {
        private final double side;

        public GoodSquare(double side) { this.side = side; }

        @Override
        public double area()     { return side * side; }

        @Override
        public String describe() {
            return String.format("Square(side=%.0f) area=%.2f", side, area());
        }
    }

    static class Circle implements Shape {
        private final double radius;

        public Circle(double radius) { this.radius = radius; }

        @Override
        public double area()     { return Math.PI * radius * radius; }

        @Override
        public String describe() {
            return String.format("Circle(r=%.0f) area=%.2f", radius, area());
        }
    }

    /**
     * ✅ This function works correctly for ALL Shape implementations.
     * No surprises, no exceptions, no instanceof checks needed.
     */
    static void printShapeInfo(Shape shape) {
        System.out.println("  " + shape.describe());
    }


    // ═══════════════════════════════════════════════════════
    // MAIN
    // ═══════════════════════════════════════════════════════
    public static void main(String[] args) {

        System.out.println("=== LSP DEMO ===\n");

        System.out.println("--- BAD: Square breaking Rectangle contract ---");
        BadRectangle rect   = new BadRectangle();
        BadRectangle square = new BadSquare();   // stored as parent type

        System.out.print("  With BadRectangle: ");
        testRectangleContract(rect);

        System.out.print("  With BadSquare   : ");
        testRectangleContract(square);  // ← BREAKS the contract!
        System.out.println();

        System.out.println("--- GOOD: LSP-compliant Shape hierarchy ---");
        Shape[] shapes = {
            new GoodRectangle(4, 5),
            new GoodSquare(4),
            new Circle(7)
        };

        // All shapes are substitutable without any surprises
        for (Shape s : shapes) {
            printShapeInfo(s);   // works correctly for ALL
        }
    }
}
