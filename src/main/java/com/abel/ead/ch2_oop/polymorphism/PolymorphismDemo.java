package com.abel.ead.ch2_oop.polymorphism;

import java.util.ArrayList;
import java.util.List;

/**
 * ============================================================
 *  CHAPTER 2 – OOP CONCEPT 4: POLYMORPHISM
 * ============================================================
 *
 *  THEORY:
 *  -------
 *  Polymorphism = "many forms".
 *  One interface / method name behaves differently
 *  depending on the context.
 *
 *  TWO TYPES:
 *  ──────────
 *  1. COMPILE-TIME (Static) Polymorphism – METHOD OVERLOADING
 *     - Multiple methods with the SAME NAME but DIFFERENT signatures
 *     - Compiler decides which method to call at COMPILE TIME
 *     - Based on: number/type of parameters
 *
 *  2. RUNTIME (Dynamic) Polymorphism – METHOD OVERRIDING
 *     - Subclass provides a different body for a parent method
 *     - JVM decides which method to call at RUNTIME
 *     - Based on: actual type of the object (not the reference type)
 *     - This is called DYNAMIC DISPATCH
 *
 *  Prepared by : Abel Tadesse
 *  Course      : Enterprise Application Development (Year 5)
 * ============================================================
 */
public class PolymorphismDemo {

    // ════════════════════════════════════════════════════════
    // PART 1 – COMPILE-TIME POLYMORPHISM (Method Overloading)
    // ════════════════════════════════════════════════════════

    /**
     * Calculator class demonstrating method OVERLOADING.
     * The compiler uses the parameter types to decide
     * which add() to call – this decision is made at
     * compile time, hence "compile-time polymorphism".
     */
    static class Calculator {

        // Overload 1: two ints
        public int add(int a, int b) {
            System.out.println("  add(int, int) called");
            return a + b;
        }

        // Overload 2: two doubles
        public double add(double a, double b) {
            System.out.println("  add(double, double) called");
            return a + b;
        }

        // Overload 3: three ints
        public int add(int a, int b, int c) {
            System.out.println("  add(int, int, int) called");
            return a + b + c;
        }

        // Overload 4: two Strings (concatenation)
        public String add(String a, String b) {
            System.out.println("  add(String, String) called");
            return a + b;
        }
    }


    // ════════════════════════════════════════════════════════
    // PART 2 – RUNTIME POLYMORPHISM (Method Overriding)
    // ════════════════════════════════════════════════════════

    /**
     * Shape hierarchy to demonstrate runtime polymorphism.
     * The key insight: we hold a reference of type Shape,
     * but at RUNTIME the JVM looks at the actual object type
     * to decide which draw() method to call.
     */
    abstract static class Shape {
        protected String colour;

        public Shape(String colour) { this.colour = colour; }

        // This method will be OVERRIDDEN by each subclass
        public abstract double area();

        // Concrete method – can still be overridden
        public void draw() {
            System.out.println("  Drawing a " + colour + " " +
                               getClass().getSimpleName() +
                               " (area=" + String.format("%.2f", area()) + ")");
        }
    }

    static class Circle extends Shape {
        private double radius;

        public Circle(String colour, double radius) {
            super(colour);
            this.radius = radius;
        }

        @Override
        public double area() {
            return Math.PI * radius * radius;
        }

        @Override
        public void draw() {
            System.out.print("  [CIRCLE] ");
            super.draw();   // call parent draw() then our custom output is inline
        }
    }

    static class Rectangle extends Shape {
        private double width, height;

        public Rectangle(String colour, double width, double height) {
            super(colour);
            this.width = width; this.height = height;
        }

        @Override
        public double area() { return width * height; }

        @Override
        public void draw() {
            System.out.print("  [RECT] ");
            super.draw();
        }
    }

    static class Triangle extends Shape {
        private double base, height;

        public Triangle(String colour, double base, double height) {
            super(colour);
            this.base = base; this.height = height;
        }

        @Override
        public double area() { return 0.5 * base * height; }

        @Override
        public void draw() {
            System.out.print("  [TRI]  ");
            super.draw();
        }
    }


    // ════════════════════════════════════════════════════════
    // MAIN – run both demos
    // ════════════════════════════════════════════════════════

    public static void main(String[] args) {

        System.out.println("=== POLYMORPHISM DEMO ===\n");

        // ── PART 1: Overloading (compile-time) ───────────────
        System.out.println("--- Compile-Time Polymorphism (Overloading) ---");
        Calculator calc = new Calculator();

        System.out.println("calc.add(3, 4) →");
        int r1 = calc.add(3, 4);              // compiler picks add(int, int)
        System.out.println("  Result: " + r1);

        System.out.println("calc.add(1.5, 2.5) →");
        double r2 = calc.add(1.5, 2.5);       // compiler picks add(double, double)
        System.out.println("  Result: " + r2);

        System.out.println("calc.add(1, 2, 3) →");
        int r3 = calc.add(1, 2, 3);           // compiler picks add(int, int, int)
        System.out.println("  Result: " + r3);

        System.out.println("calc.add(\"Hello\", \" World\") →");
        String r4 = calc.add("Hello", " World"); // compiler picks add(String, String)
        System.out.println("  Result: " + r4);

        // ── PART 2: Overriding (runtime) ─────────────────────
        System.out.println("\n--- Runtime Polymorphism (Overriding / Dynamic Dispatch) ---");

        // Key: reference type is Shape (superclass)
        //      actual objects are Circle, Rectangle, Triangle (subclasses)
        List<Shape> shapes = new ArrayList<>();
        shapes.add(new Circle("red", 5.0));
        shapes.add(new Rectangle("blue", 4.0, 6.0));
        shapes.add(new Triangle("green", 3.0, 8.0));

        System.out.println("Iterating list of Shape references:");
        for (Shape s : shapes) {
            /*
             * The variable 's' has type Shape.
             * At THIS line, the compiler only knows it's a Shape.
             * But at RUNTIME, the JVM checks the actual object type
             * and calls the correct draw() and area() methods.
             * This runtime decision is called DYNAMIC DISPATCH.
             */
            s.draw();
        }

        // ── Showing the difference between reference and actual type ──
        System.out.println("\n--- Reference type vs Actual type ---");
        Shape s = new Circle("yellow", 3.0);  // reference=Shape, object=Circle
        s.draw();                              // calls Circle's draw() – not Shape's!

        /*
         * EXAM TIP:
         * If Shape had a NON-overridden method called 'describe()',
         * then s.describe() would call Shape's describe().
         * But for OVERRIDDEN methods, the ACTUAL object type wins.
         */
    }
}
