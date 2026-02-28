package com.abel.ead.ch4_solid.dip;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * ============================================================
 *  CHAPTER 4 – SOLID PRINCIPLE 5: DEPENDENCY INVERSION (DIP)
 * ============================================================
 *
 *  "High-level modules should not depend on low-level modules.
 *   Both should depend on ABSTRACTIONS.
 *   Abstractions should not depend on details.
 *   Details should depend on abstractions."
 *                                      – Robert C. Martin
 *
 *  MEANING IN PRACTICE:
 *  ─────────────────────
 *  HIGH-LEVEL  = business logic classes (OrderService)
 *  LOW-LEVEL   = infrastructure classes (MySQLOrderRepository)
 *  ABSTRACTION = interface (OrderRepository)
 *
 *  ❌ BAD:  OrderService → MySQLOrderRepository  (direct dependency)
 *  ✅ GOOD: OrderService → OrderRepository (interface)
 *               ↑ implemented by MySQLOrderRepository
 *
 *  WHY IT MATTERS:
 *   - Swap database without touching business logic
 *   - Unit test business logic with in-memory fake (no DB needed)
 *   - Spring Boot's IoC container wires the concrete implementation
 *
 *  Prepared by : Abel Tadesse
 *  Course      : Enterprise Application Development (Year 5)
 * ============================================================
 */
public class DipDemo {

    // ═══════════════════════════════════════════════════════
    // ❌ VIOLATION – OrderService depends on concrete class
    // ═══════════════════════════════════════════════════════

    static class BadMySQLRepository {
        public void save(String order) {
            System.out.println("  [MySQL] Saving order: " + order);
        }
    }

    static class BadOrderService {
        // ❌ Direct dependency on the concrete low-level class
        private BadMySQLRepository repo = new BadMySQLRepository();

        public void placeOrder(String order) {
            // Cannot swap to PostgreSQL, MongoDB, or a test fake
            // without modifying this class
            repo.save(order);
        }
    }


    // ═══════════════════════════════════════════════════════
    // ✅ DIP COMPLIANT – depend on the abstraction
    // ═══════════════════════════════════════════════════════

    // ── THE ABSTRACTION ──────────────────────────────────────
    /**
     * Both OrderService (high-level) and repository implementations
     * (low-level) depend on this interface.
     * This is the "inversion" – normally you'd think low-level
     * classes are more fundamental, but here the high-level class
     * OWNS the interface and low-level classes conform to it.
     */
    interface OrderRepository {
        void save(Order order);
        Optional<Order> findById(long id);
        List<Order> findAll();
        void delete(long id);
    }

    /** Simple Order domain object */
    static class Order {
        private final long   id;
        private final String product;
        private final double total;

        public Order(long id, String product, double total) {
            this.id = id; this.product = product; this.total = total;
        }

        public long   getId()      { return id; }
        public String getProduct() { return product; }
        public double getTotal()   { return total; }

        @Override
        public String toString() {
            return String.format("Order[#%d | %s | £%.2f]", id, product, total);
        }
    }

    // ── LOW-LEVEL IMPLEMENTATION 1: In-memory (for testing) ──
    /**
     * This is the "fake" repository used in unit tests.
     * No database required – fast, isolated, predictable.
     */
    static class InMemoryOrderRepository implements OrderRepository {
        private final List<Order> store = new ArrayList<>();

        @Override
        public void save(Order order) {
            store.removeIf(o -> o.getId() == order.getId()); // upsert
            store.add(order);
            System.out.println("  [IN-MEMORY] Saved: " + order);
        }

        @Override
        public Optional<Order> findById(long id) {
            return store.stream().filter(o -> o.getId() == id).findFirst();
        }

        @Override
        public List<Order> findAll() { return new ArrayList<>(store); }

        @Override
        public void delete(long id) {
            store.removeIf(o -> o.getId() == id);
            System.out.println("  [IN-MEMORY] Deleted order #" + id);
        }
    }

    // ── LOW-LEVEL IMPLEMENTATION 2: Simulated MySQL ──────────
    /** Production implementation – could swap to PostgreSQL, MongoDB, etc. */
    static class MySQLOrderRepository implements OrderRepository {
        private final List<Order> fakeDb = new ArrayList<>(); // simulating DB

        @Override
        public void save(Order order) {
            fakeDb.removeIf(o -> o.getId() == order.getId());
            fakeDb.add(order);
            System.out.println("  [MySQL] INSERT/UPDATE " + order);
        }

        @Override
        public Optional<Order> findById(long id) {
            return fakeDb.stream().filter(o -> o.getId() == id).findFirst();
        }

        @Override
        public List<Order> findAll() { return new ArrayList<>(fakeDb); }

        @Override
        public void delete(long id) {
            fakeDb.removeIf(o -> o.getId() == id);
            System.out.println("  [MySQL] DELETE order #" + id);
        }
    }

    // ── HIGH-LEVEL: Business logic depends on ABSTRACTION ────
    /**
     * ✅ OrderService depends on OrderRepository (interface).
     * It does NOT know or care whether the data goes to MySQL,
     * an in-memory store, PostgreSQL, or a remote API.
     *
     * The concrete implementation is INJECTED from outside
     * (Dependency Injection – the mechanism that enables DIP).
     */
    static class OrderService {
        private final OrderRepository repository; // ← interface, not concrete class

        // Constructor injection: caller decides which implementation to use
        public OrderService(OrderRepository repository) {
            this.repository = repository;
        }

        public Order placeOrder(long id, String product, double total) {
            System.out.println("  [SERVICE] Placing order for: " + product);
            Order order = new Order(id, product, total);
            repository.save(order);
            return order;
        }

        public void cancelOrder(long orderId) {
            Optional<Order> order = repository.findById(orderId);
            if (order.isEmpty()) {
                System.out.println("  [SERVICE] Order #" + orderId + " not found.");
                return;
            }
            repository.delete(orderId);
            System.out.println("  [SERVICE] Order #" + orderId + " cancelled.");
        }

        public void listAllOrders() {
            List<Order> orders = repository.findAll();
            if (orders.isEmpty()) {
                System.out.println("  [SERVICE] No orders found.");
                return;
            }
            orders.forEach(o -> System.out.println("  [SERVICE] " + o));
        }
    }


    // ═══════════════════════════════════════════════════════
    // MAIN
    // ═══════════════════════════════════════════════════════
    public static void main(String[] args) {

        System.out.println("=== DIP DEMO ===\n");

        System.out.println("--- BAD: Tightly coupled to MySQL ---");
        BadOrderService bad = new BadOrderService();
        bad.placeOrder("ORDER-001");
        System.out.println();

        // ── Using In-Memory repository (e.g. for testing) ─────
        System.out.println("--- GOOD: OrderService with IN-MEMORY repository (tests) ---");
        OrderRepository memRepo  = new InMemoryOrderRepository();
        OrderService    testSvc  = new OrderService(memRepo);  // inject test fake

        testSvc.placeOrder(1, "Spring Boot Book",    45.99);
        testSvc.placeOrder(2, "Java Fundamentals",   35.00);
        testSvc.listAllOrders();
        testSvc.cancelOrder(1);
        testSvc.listAllOrders();
        System.out.println();

        // ── Switching to MySQL – ZERO changes to OrderService ─
        System.out.println("--- GOOD: SAME OrderService, now with MySQL repository (prod) ---");
        OrderRepository mysqlRepo = new MySQLOrderRepository();
        OrderService    prodSvc   = new OrderService(mysqlRepo); // inject production impl

        prodSvc.placeOrder(10, "Enterprise Software License", 2499.00);
        prodSvc.placeOrder(11, "Annual Support Contract",      999.00);
        prodSvc.listAllOrders();

        /*
         * KEY INSIGHT:
         * ─────────────────────────────────────────────────
         * The OrderService SOURCE CODE never changed.
         * We just passed a different object to the constructor.
         *
         * In Spring Boot, this switching happens automatically:
         *
         *   @Service
         *   public class OrderService {
         *       private final OrderRepository repository;
         *       public OrderService(OrderRepository repository) { ... }
         *   }
         *
         *   @Repository
         *   public class MySQLOrderRepository implements OrderRepository { ... }
         *
         * Spring scans, finds MySQLOrderRepository, sees it implements
         * OrderRepository, and injects it into OrderService automatically.
         * You never write 'new MySQLOrderRepository()' yourself.
         */
    }
}
