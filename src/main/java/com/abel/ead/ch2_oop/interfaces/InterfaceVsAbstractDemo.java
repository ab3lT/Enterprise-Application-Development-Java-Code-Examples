package com.abel.ead.ch2_oop.interfaces;

/**
 * ============================================================
 *  CHAPTER 2 – OOP CONCEPT 6: INTERFACES vs ABSTRACT CLASSES
 * ============================================================
 *
 *  QUICK COMPARISON TABLE:
 *  ┌──────────────────────┬──────────────────┬─────────────────────┐
 *  │ Feature              │ Interface        │ Abstract Class      │
 *  ├──────────────────────┼──────────────────┼─────────────────────┤
 *  │ Instantiation        │ No               │ No                  │
 *  │ Multiple inheritance │ YES (many)       │ No (single)         │
 *  │ Constructor          │ No               │ Yes                 │
 *  │ Fields               │ static final     │ Any type            │
 *  │ Method body          │ default/static   │ Any                 │
 *  │ Access modifiers     │ public (implicit)│ Any                 │
 *  │ Use when             │ Defining contract│ Sharing impl code   │
 *  └──────────────────────┴──────────────────┴─────────────────────┘
 *
 *  RULE OF THUMB:
 *  - Use an INTERFACE when you want to define WHAT something does
 *    (a capability contract) – especially for unrelated classes
 *  - Use an ABSTRACT CLASS when you want to share common CODE
 *    among closely related classes
 *
 *  Prepared by : Abel Tadesse
 *  Course      : Enterprise Application Development (Year 5)
 * ============================================================
 */

// ── INTERFACE: defines a CONTRACT (capability) ───────────────
/**
 * Any class that 'implements Notifiable' promises to be able
 * to send notifications.  The HOW is up to each implementor.
 *
 * Interfaces model CAPABILITIES, not hierarchies.
 * A Dog, a Microwave, and a Phone can ALL implement Audible
 * without any inheritance relationship between them.
 */
interface Notifiable {

    // Abstract method – ALL implementing classes MUST provide a body
    void sendNotification(String message, String recipient);

    // 'default' method – has a body; implementing classes MAY override
    default String formatMessage(String msg) {
        return "[NOTIFICATION] " + msg;
    }

    // 'static' method – belongs to the interface itself, not instances
    static Notifiable noOp() {
        return (message, recipient) -> {
            // Does nothing – useful as a null-safe placeholder
        };
    }
}

// ── Another interface (for multiple-interface implementation) ─
interface Loggable {
    void log(String event);

    default void logError(String error) {
        log("[ERROR] " + error);
    }
}

// ── ABSTRACT CLASS: shares implementation ────────────────────
/**
 * AbstractEmailService has the SMTP connection logic.
 * It implements Notifiable (inherits the contract).
 * But it does NOT fully implement sendNotification() –
 * it leaves that to concrete subclasses.
 */
abstract class AbstractEmailService implements Notifiable, Loggable {

    protected final String smtpHost;
    protected final int    smtpPort;

    // Abstract classes CAN have constructors
    public AbstractEmailService(String smtpHost, int smtpPort) {
        this.smtpHost = smtpHost;
        this.smtpPort = smtpPort;
    }

    // ── Shared implementation (all email services need this) ─
    protected void openConnection() {
        System.out.println("  [SMTP] Connecting to " + smtpHost + ":" + smtpPort);
    }

    protected void closeConnection() {
        System.out.println("  [SMTP] Closing connection.");
    }

    // ── Implement Loggable from interface ─────────────────────
    @Override
    public void log(String event) {
        System.out.println("  [LOG] " + event);
    }

    // sendNotification() is still abstract – subclasses must implement
    @Override
    public abstract void sendNotification(String message, String recipient);
}


// ── CONCRETE class 1: HTML email ─────────────────────────────
class HtmlEmailService extends AbstractEmailService {

    public HtmlEmailService(String smtpHost) {
        super(smtpHost, 587);   // TLS port
    }

    @Override
    public void sendNotification(String message, String recipient) {
        openConnection();
        log("Sending HTML email to " + recipient);
        System.out.println("  [HTML EMAIL] To: " + recipient);
        System.out.println("  [HTML EMAIL] Body: <p>" + formatMessage(message) + "</p>");
        closeConnection();
    }
}

// ── CONCRETE class 2: Plain text email ───────────────────────
class PlainTextEmailService extends AbstractEmailService {

    public PlainTextEmailService(String smtpHost) {
        super(smtpHost, 25);
    }

    @Override
    public void sendNotification(String message, String recipient) {
        openConnection();
        log("Sending plain text email to " + recipient);
        System.out.println("  [TEXT EMAIL] To: " + recipient);
        System.out.println("  [TEXT EMAIL] Body: " + formatMessage(message));
        closeConnection();
    }
}

// ── UNRELATED class implementing the same interface ──────────
/**
 * SmsService is completely unrelated to email classes.
 * Yet it can implement Notifiable because it's a CAPABILITY.
 * This is impossible to model cleanly with abstract classes alone.
 */
class SmsService implements Notifiable {

    private final String gatewayUrl;

    public SmsService(String gatewayUrl) {
        this.gatewayUrl = gatewayUrl;
    }

    @Override
    public void sendNotification(String message, String recipient) {
        System.out.println("  [SMS] Gateway: " + gatewayUrl);
        System.out.println("  [SMS] To: " + recipient);
        System.out.println("  [SMS] Msg: " + formatMessage(message)); // uses default method
    }
}


// ── DEMO ─────────────────────────────────────────────────────
class InterfaceVsAbstractDemo {

    public static void main(String[] args) {

        System.out.println("=== INTERFACES vs ABSTRACT CLASSES DEMO ===\n");

        // ── Polymorphism via Interface reference ──────────────
        // All three are different classes but share Notifiable
        Notifiable[] notifiers = {
            new HtmlEmailService("smtp.gmail.com"),
            new PlainTextEmailService("smtp.internal.com"),
            new SmsService("https://api.smsgateway.com")
        };

        String msg  = "Your order #1042 has been shipped!";
        String user = "abel@example.com";

        System.out.println("--- Sending notifications via all channels ---");
        for (Notifiable n : notifiers) {
            System.out.println("  Using: " + n.getClass().getSimpleName());
            n.sendNotification(msg, user);
            System.out.println();
        }

        // ── Multiple interface implementation ─────────────────
        System.out.println("--- HtmlEmailService implements BOTH interfaces ---");
        HtmlEmailService htmlSvc = new HtmlEmailService("smtp.example.com");
        // Can be used as Notifiable:
        Notifiable asNotifiable = htmlSvc;
        // Can also be used as Loggable:
        Loggable asLoggable = htmlSvc;
        asLoggable.logError("Test error message");

        // ── static interface method ───────────────────────────
        System.out.println("\n--- Static factory method on interface ---");
        Notifiable noOp = Notifiable.noOp();
        noOp.sendNotification("ignored", "nobody"); // does nothing
        System.out.println("  No-op notifier executed silently.");
    }
}
