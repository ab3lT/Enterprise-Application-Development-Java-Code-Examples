package com.abel.ead.ch5_patterns.factory;

/**
 * ============================================================
 *  CHAPTER 5 – DESIGN PATTERN 2: FACTORY METHOD
 * ============================================================
 *
 *  CATEGORY: Creational Pattern
 *
 *  PROBLEM IT SOLVES:
 *  Client code needs objects, but shouldn't know (or depend on)
 *  which concrete class to instantiate.  The factory decides.
 *
 *  PARTICIPANTS:
 *   - Product (interface)     – what gets created
 *   - ConcreteProduct         – specific implementations
 *   - Factory                 – decides which ConcreteProduct to make
 *   - Client                  – uses Product via the interface
 *
 *  BENEFITS:
 *   - Decouples object creation from usage
 *   - New product types can be added without changing client code
 *   - Centralises object creation logic (easier to change)
 *
 *  Prepared by : Abel Tadesse
 *  Course      : Enterprise Application Development (Year 5)
 * ============================================================
 */

// ── PRODUCT INTERFACE ─────────────────────────────────────────
/**
 * Defines the contract for all notification types.
 * The client only ever references this interface – never
 * the concrete EmailNotification or SmsNotification directly.
 */
interface Notification {
    void send(String message, String recipient);
    String getType();
    boolean isDelivered();
}

// ── CONCRETE PRODUCTS ─────────────────────────────────────────

class EmailNotification implements Notification {
    private boolean delivered = false;

    @Override
    public void send(String message, String recipient) {
        System.out.println("  [EMAIL] Sending to: " + recipient);
        System.out.println("  [EMAIL] Subject: Notification");
        System.out.println("  [EMAIL] Body: " + message);
        delivered = true;
        System.out.println("  [EMAIL] Delivered ✓");
    }

    @Override public String  getType()      { return "EMAIL"; }
    @Override public boolean isDelivered()  { return delivered; }
}

class SmsNotification implements Notification {
    private boolean delivered = false;

    @Override
    public void send(String message, String recipient) {
        // SMS has a 160-char limit
        String smsBody = message.length() > 160
            ? message.substring(0, 157) + "..."
            : message;
        System.out.println("  [SMS] Sending to: " + recipient);
        System.out.println("  [SMS] Message: " + smsBody);
        delivered = true;
        System.out.println("  [SMS] Delivered ✓");
    }

    @Override public String  getType()     { return "SMS"; }
    @Override public boolean isDelivered() { return delivered; }
}

class PushNotification implements Notification {
    private boolean delivered = false;

    @Override
    public void send(String message, String recipient) {
        System.out.println("  [PUSH] Device token: " + recipient);
        System.out.println("  [PUSH] Payload: {title: 'Alert', body: '" + message + "'}");
        delivered = true;
        System.out.println("  [PUSH] Delivered ✓");
    }

    @Override public String  getType()     { return "PUSH"; }
    @Override public boolean isDelivered() { return delivered; }
}

class SlackNotification implements Notification {
    private final String channel;
    private boolean delivered = false;

    public SlackNotification(String channel) {
        this.channel = channel;
    }

    @Override
    public void send(String message, String recipient) {
        System.out.println("  [SLACK] Channel: #" + channel);
        System.out.println("  [SLACK] @" + recipient + ": " + message);
        delivered = true;
        System.out.println("  [SLACK] Delivered ✓");
    }

    @Override public String  getType()     { return "SLACK"; }
    @Override public boolean isDelivered() { return delivered; }
}


// ── FACTORY ───────────────────────────────────────────────────
/**
 * The factory centralises object creation.
 * Clients call NotificationFactory.create("email") and
 * never write 'new EmailNotification()' themselves.
 *
 * This means:
 *  - Client code doesn't change if we rename or refactor
 *    EmailNotification internally.
 *  - We can add new notification types (e.g. WhatsApp) by
 *    adding a new class + one line here, nothing else changes.
 */
class NotificationFactory {

    /**
     * Creates the appropriate Notification implementation.
     *
     * @param type  "email", "sms", "push", or "slack:#channel"
     * @return the corresponding Notification implementation
     */
    public static Notification create(String type) {
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("Notification type cannot be null or blank");
        }

        String normalized = type.toLowerCase().trim();

        if (normalized.equals("email")) {
            return new EmailNotification();
        } else if (normalized.equals("sms")) {
            return new SmsNotification();
        } else if (normalized.equals("push")) {
            return new PushNotification();
        } else if (normalized.startsWith("slack:")) {
            String channel = normalized.substring(6); // extract channel after "slack:"
            return new SlackNotification(channel.isBlank() ? "general" : channel);
        } else {
            throw new IllegalArgumentException(
                "Unknown notification type: '" + type + "'. " +
                "Supported: email, sms, push, slack:<channel>");
        }
    }
}


// ── DEMO ─────────────────────────────────────────────────────
public class FactoryMethodDemo {

    public static void main(String[] args) {

        System.out.println("=== FACTORY METHOD DEMO ===\n");

        // ── Without factory (tightly coupled – BAD) ───────────
        System.out.println("--- BAD: Client creates objects directly ---");
        // Every time you use a new class, every call site must change
        EmailNotification directEmail = new EmailNotification();
        directEmail.send("Direct creation", "abel@example.com");
        System.out.println();

        // ── With factory (loosely coupled – GOOD) ─────────────
        System.out.println("--- GOOD: Client uses factory ---");

        String[] channels = {"email", "sms", "push", "slack:dev-alerts"};
        String   recipient = "abel@example.com";
        String   message   = "Your order #1042 has been dispatched!";

        for (String channel : channels) {
            System.out.println("Creating " + channel.toUpperCase() + " notification:");
            Notification n = NotificationFactory.create(channel);  // client calls factory
            n.send(message, recipient);
            System.out.println("  Type: " + n.getType() +
                               " | Delivered: " + n.isDelivered());
            System.out.println();
        }

        // ── Error handling ────────────────────────────────────
        System.out.println("--- Invalid type handling ---");
        try {
            NotificationFactory.create("fax");
        } catch (IllegalArgumentException e) {
            System.out.println("  [ERROR] " + e.getMessage());
        }

        /*
         * SPRING BOOT CONNECTION:
         * ─────────────────────────────────────────────────
         * Spring's BeanFactory and ApplicationContext ARE factory patterns.
         *
         * @Configuration
         * public class NotificationConfig {
         *
         *     @Bean                    ← This is a Factory Method!
         *     public Notification defaultNotification() {
         *         return new EmailNotification();
         *     }
         * }
         *
         * Spring calls this @Bean method to produce the object.
         * The caller (your service) just @Autowires the interface:
         *
         *     @Autowired
         *     private Notification notification;  // factory decides which impl
         */
    }
}
