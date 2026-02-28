package com.abel.ead.ch2_oop.composition;

import java.util.ArrayList;
import java.util.List;

/**
 * ============================================================
 *  CHAPTER 2 – OOP CONCEPT 7: COMPOSITION vs INHERITANCE
 * ============================================================
 *
 *  THEORY:
 *  -------
 *  INHERITANCE = "IS-A" relationship
 *    Dog IS-A Animal → extends
 *
 *  COMPOSITION = "HAS-A" relationship
 *    Car HAS-A Engine → contains a field of that type
 *
 *  THE GOLDEN RULE (Gang of Four):
 *    "Favour composition over inheritance."
 *
 *  WHY COMPOSITION IS OFTEN BETTER:
 *    1. Loose coupling – components can be swapped at runtime
 *    2. No fragile base class problem
 *    3. Easier to unit test (inject mock collaborators)
 *    4. More flexible – combine behaviours from multiple sources
 *
 *  WHEN INHERITANCE IS RIGHT:
 *    - There is a genuine IS-A relationship
 *    - The subclass is truly a specialisation of the parent
 *    - You want to share and override behaviour polymorphically
 *
 *  Prepared by : Abel Tadesse
 *  Course      : Enterprise Application Development (Year 5)
 * ============================================================
 */
public class CompositionVsInheritanceDemo {

    // ═══════════════════════════════════════════════════════
    // PART A – Bad design: abusing inheritance
    // ═══════════════════════════════════════════════════════

    /**
     * ❌ BAD: LoggingOrderService inherits from OrderService
     *   - LoggingOrderService IS-A OrderService? Not really!
     *     It's an OrderService WITH ADDED logging.
     *   - Tight coupling: changes to OrderService can
     *     unexpectedly break LoggingOrderService.
     *   - You can only "add logging" to one class this way.
     */
    static class BadOrderService {
        public void placeOrder(String orderId) {
            System.out.println("[BAD] Saving order: " + orderId);
        }
    }

    static class BadLoggingOrderService extends BadOrderService {
        @Override
        public void placeOrder(String orderId) {
            System.out.println("[BAD LOG] About to place order: " + orderId);
            super.placeOrder(orderId);
            System.out.println("[BAD LOG] Order placed: " + orderId);
            // Problem: tightly coupled to BadOrderService internals
        }
    }


    // ═══════════════════════════════════════════════════════
    // PART B – Good design: composition
    // ═══════════════════════════════════════════════════════

    // ── Interfaces (abstractions for each component) ─────────

    interface OrderRepository {
        void save(String orderId);
    }

    interface NotificationService {
        void notify(String message, String recipient);
    }

    interface Logger {
        void info(String message);
        void error(String message);
    }

    // ── Concrete implementations (swappable) ─────────────────

    static class ConsoleLogger implements Logger {
        @Override
        public void info(String message) {
            System.out.println("  [INFO]  " + message);
        }
        @Override
        public void error(String message) {
            System.out.println("  [ERROR] " + message);
        }
    }

    static class InMemoryOrderRepository implements OrderRepository {
        private final List<String> store = new ArrayList<>();

        @Override
        public void save(String orderId) {
            store.add(orderId);
            System.out.println("  [REPO]  Order saved: " + orderId +
                               " (total: " + store.size() + ")");
        }

        public List<String> getAll() { return store; }
    }

    static class EmailNotificationService implements NotificationService {
        @Override
        public void notify(String message, String recipient) {
            System.out.println("  [EMAIL] To: " + recipient + " | " + message);
        }
    }

    static class SmsNotificationService implements NotificationService {
        @Override
        public void notify(String message, String recipient) {
            System.out.println("  [SMS]   To: " + recipient + " | " + message);
        }
    }

    // ── Composing: OrderService CONTAINS its collaborators ────
    /**
     * ✅ GOOD: OrderService uses COMPOSITION.
     *
     * It is not an OrderRepository, Logger, or NotificationService.
     * It HAS one of each. These are injected from outside,
     * making them easy to swap or mock in tests.
     *
     * This is exactly what Spring Boot does with @Autowired!
     */
    static class OrderService {

        // Has-a relationships via composition
        private final OrderRepository    repository;       // has-a
        private final NotificationService notifier;        // has-a
        private final Logger              logger;          // has-a
        private final String              customerEmail;

        // Dependencies injected via constructor (Constructor DI pattern)
        public OrderService(OrderRepository repository,
                            NotificationService notifier,
                            Logger logger,
                            String customerEmail) {
            this.repository    = repository;
            this.notifier      = notifier;
            this.logger        = logger;
            this.customerEmail = customerEmail;
        }

        public void placeOrder(String orderId) {
            logger.info("Placing order: " + orderId);
            try {
                repository.save(orderId);
                notifier.notify("Order #" + orderId + " confirmed!", customerEmail);
                logger.info("Order completed: " + orderId);
            } catch (Exception e) {
                logger.error("Failed to place order: " + e.getMessage());
                throw e;
            }
        }
    }


    // ═══════════════════════════════════════════════════════
    // MAIN
    // ═══════════════════════════════════════════════════════

    public static void main(String[] args) {

        System.out.println("=== COMPOSITION vs INHERITANCE DEMO ===\n");

        // ── Bad design (inheritance abuse) ────────────────────
        System.out.println("--- BAD: Using inheritance for logging ---");
        BadLoggingOrderService badSvc = new BadLoggingOrderService();
        badSvc.placeOrder("ORD-001");
        System.out.println();

        // ── Good design (composition) ─────────────────────────
        System.out.println("--- GOOD: Composition with email notifications ---");
        OrderService emailOrderSvc = new OrderService(
            new InMemoryOrderRepository(),
            new EmailNotificationService(),   // inject email notifier
            new ConsoleLogger(),
            "abel@example.com"
        );
        emailOrderSvc.placeOrder("ORD-002");
        System.out.println();

        // ── Swapping a component is trivial ───────────────────
        System.out.println("--- GOOD: Same OrderService, SMS notifications now ---");
        OrderService smsOrderSvc = new OrderService(
            new InMemoryOrderRepository(),
            new SmsNotificationService(),     // just swap this one line!
            new ConsoleLogger(),
            "+44 7700 900000"
        );
        smsOrderSvc.placeOrder("ORD-003");

        /*
         * With inheritance, to switch from email to SMS you'd need to
         * create a new subclass or change the parent class.
         * With composition, you just pass a different object.
         *
         * In Spring Boot this is handled automatically:
         *   @Autowired NotificationService notifier;
         * Spring injects whichever bean matches – you never change
         * the OrderService code.
         */
    }
}
