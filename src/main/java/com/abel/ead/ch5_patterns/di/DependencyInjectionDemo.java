package com.abel.ead.ch5_patterns.di;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * ============================================================
 *  CHAPTER 5 – DESIGN PATTERN 4: DEPENDENCY INJECTION (DI)
 * ============================================================
 *
 *  CATEGORY: Creational / Structural (IoC Pattern)
 *
 *  PROBLEM IT SOLVES:
 *  A class needs collaborators (services, repositories).
 *  Instead of creating them itself (tight coupling),
 *  they are PROVIDED (injected) from outside.
 *
 *  THREE FORMS OF DI:
 *   1. Constructor Injection  ← RECOMMENDED for Spring Boot
 *   2. Setter Injection       ← for optional dependencies
 *   3. Field Injection        ← convenient but avoid in prod
 *
 *  BENEFITS:
 *   - Loose coupling: class doesn't know the concrete type
 *   - Testability: inject fakes/mocks in unit tests
 *   - Flexibility: swap implementations without changing code
 *
 *  Prepared by : Abel Tadesse
 *  Course      : Enterprise Application Development (Year 5)
 * ============================================================
 */

// ── Supporting interfaces and classes ────────────────────────

interface UserRepository {
    void save(User user);
    Optional<User> findByEmail(String email);
    List<User> findAll();
}

interface PasswordEncoder {
    String encode(String rawPassword);
    boolean matches(String rawPassword, String encoded);
}

interface AuditService {
    void logEvent(String event);
}

/** Simple domain object */
class User {
    private final String name;
    private final String email;
    private       String passwordHash;

    public User(String name, String email) {
        this.name  = name;
        this.email = email;
    }

    public String getName()                         { return name;  }
    public String getEmail()                        { return email; }
    public String getPasswordHash()                 { return passwordHash; }
    public void   setPasswordHash(String h)         { this.passwordHash = h; }

    @Override
    public String toString() {
        return "User[" + name + " | " + email + "]";
    }
}

// ── Concrete implementations ─────────────────────────────────

class InMemoryUserRepository implements UserRepository {
    private final List<User> users = new ArrayList<>();

    @Override
    public void save(User user) {
        users.removeIf(u -> u.getEmail().equals(user.getEmail()));
        users.add(user);
        System.out.println("    [REPO] Saved: " + user);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return users.stream().filter(u -> u.getEmail().equals(email)).findFirst();
    }

    @Override
    public List<User> findAll() { return new ArrayList<>(users); }
}

/** Simplified BCrypt-like encoder (not real BCrypt – for demo only) */
class SimplePasswordEncoder implements PasswordEncoder {
    @Override
    public String encode(String rawPassword) {
        // Real code: BCryptPasswordEncoder.encode(rawPassword)
        return "HASHED{" + rawPassword.hashCode() + "}";
    }
    @Override
    public boolean matches(String rawPassword, String encoded) {
        return encoded.equals("HASHED{" + rawPassword.hashCode() + "}");
    }
}

class ConsoleAuditService implements AuditService {
    @Override
    public void logEvent(String event) {
        System.out.println("    [AUDIT] " + event);
    }
}


// ── FORM 1: CONSTRUCTOR INJECTION (Recommended) ──────────────
/**
 * All dependencies are declared as FINAL fields.
 * They are injected ONCE via the constructor.
 *
 * Advantages:
 *  ✅ All dependencies visible at a glance (constructor signature)
 *  ✅ Immutable – cannot be accidentally replaced later
 *  ✅ Easy to unit test: just call new UserService(mockRepo, ...)
 *  ✅ Spring auto-wires this without @Autowired (Spring 4.3+)
 */
class UserService {

    private final UserRepository  repository;      // injected
    private final PasswordEncoder passwordEncoder; // injected
    private final AuditService    auditService;    // injected

    // ← Spring calls this constructor and injects the beans
    public UserService(UserRepository  repository,
                       PasswordEncoder passwordEncoder,
                       AuditService    auditService) {
        this.repository      = repository;
        this.passwordEncoder = passwordEncoder;
        this.auditService    = auditService;
    }

    public User registerUser(String name, String email, String rawPassword) {
        auditService.logEvent("Registration attempt for: " + email);

        if (repository.findByEmail(email).isPresent()) {
            throw new IllegalStateException("Email already registered: " + email);
        }

        User user = new User(name, email);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        repository.save(user);

        auditService.logEvent("Registration successful for: " + email);
        return user;
    }

    public boolean login(String email, String rawPassword) {
        Optional<User> userOpt = repository.findByEmail(email);
        if (userOpt.isEmpty()) {
            System.out.println("    [AUTH] User not found: " + email);
            return false;
        }
        boolean valid = passwordEncoder.matches(rawPassword,
                                                userOpt.get().getPasswordHash());
        auditService.logEvent("Login " + (valid ? "SUCCESS" : "FAILED") + " for: " + email);
        return valid;
    }
}


// ── FORM 2: SETTER INJECTION (for optional dependencies) ─────
/**
 * Some dependencies might not always be required.
 * Setter injection allows them to be omitted.
 * The class must handle the case where they are null.
 */
class ReportService {

    // Core dependency (could use constructor injection)
    private UserRepository repository;

    // Optional dependency: might not be configured
    private AuditService auditService;

    // Constructor for mandatory dependency
    public ReportService(UserRepository repository) {
        this.repository = repository;
    }

    // @Autowired(required = false) in Spring Boot
    public void setAuditService(AuditService auditService) {
        this.auditService = auditService;
        System.out.println("    [REPORT] Audit service attached.");
    }

    public void generateUserReport() {
        List<User> users = repository.findAll();

        // Guard null – audit might not be wired
        if (auditService != null) {
            auditService.logEvent("Generating user report...");
        }

        System.out.println("    [REPORT] Total users: " + users.size());
        users.forEach(u -> System.out.println("    [REPORT]   " + u));
    }
}


// ── DEMO ─────────────────────────────────────────────────────
public class DependencyInjectionDemo {

    public static void main(String[] args) {

        System.out.println("=== DEPENDENCY INJECTION DEMO ===\n");

        // ── Manual wiring (what Spring does internally) ───────
        System.out.println("--- Manual wiring (mimicking Spring IoC) ---");

        // Create dependencies first (low-level)
        UserRepository  repo    = new InMemoryUserRepository();
        PasswordEncoder encoder = new SimplePasswordEncoder();
        AuditService    audit   = new ConsoleAuditService();

        // Inject into UserService (high-level) via constructor
        UserService userSvc = new UserService(repo, encoder, audit);

        System.out.println("  Registering users:");
        userSvc.registerUser("Abel Tadesse", "abel@example.com",  "secret123");
        userSvc.registerUser("Sara Jones",   "sara@example.com",  "mypassword");
        System.out.println();

        System.out.println("  Testing login:");
        boolean ok  = userSvc.login("abel@example.com", "secret123");
        boolean bad = userSvc.login("abel@example.com", "wrongpass");
        System.out.println("    Correct password: " + ok);
        System.out.println("    Wrong   password: " + bad);
        System.out.println();

        // ── Setter injection demo ─────────────────────────────
        System.out.println("--- Setter injection (optional dependency) ---");
        ReportService reportSvc = new ReportService(repo);

        // Without audit service:
        System.out.println("  Report without audit:");
        reportSvc.generateUserReport();

        // Inject optional dependency:
        reportSvc.setAuditService(audit);
        System.out.println("\n  Report WITH audit:");
        reportSvc.generateUserReport();

        // ── Demonstrate swapping implementations ───────────────
        System.out.println("\n--- Swapping PasswordEncoder (no UserService changes) ---");

        // A "no-op" encoder for testing (stores password in plaintext – never use in production!)
        PasswordEncoder testEncoder = new PasswordEncoder() {
            @Override public String encode(String p)              { return "TEST:" + p; }
            @Override public boolean matches(String p, String e)  { return e.equals("TEST:" + p); }
        };

        UserService testSvc = new UserService(new InMemoryUserRepository(),
                                              testEncoder,   // ← swapped
                                              audit);
        testSvc.registerUser("Test User", "test@example.com", "test");
        System.out.println("    Login with test encoder: " +
                           testSvc.login("test@example.com", "test"));
    }
}
