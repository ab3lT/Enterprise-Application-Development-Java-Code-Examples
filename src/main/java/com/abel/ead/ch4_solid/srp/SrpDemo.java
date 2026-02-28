package com.abel.ead.ch4_solid.srp;

import java.util.List;
import java.util.ArrayList;

/**
 * ============================================================
 *  CHAPTER 4 – SOLID PRINCIPLE 1: SINGLE RESPONSIBILITY (SRP)
 * ============================================================
 *
 *  "A class should have only one reason to change."
 *                                      – Robert C. Martin
 *
 *  MEANING:
 *  Every class should have exactly ONE job / responsibility.
 *  If a class changes for multiple different reasons, it
 *  probably has multiple responsibilities and should be split.
 *
 *  HOW TO SPOT A VIOLATION:
 *   - Class name contains "And" (e.g. UserSaverAndEmailer)
 *   - Class has methods from multiple domains (DB + email + UI)
 *   - Class imports from many unrelated packages
 *   - You find yourself saying "this class also..."
 *
 *  Prepared by : Abel Tadesse
 *  Course      : Enterprise Application Development (Year 5)
 * ============================================================
 */
public class SrpDemo {

    // ═══════════════════════════════════════════════════════
    // ❌ VIOLATION – UserManager does too many things
    // ═══════════════════════════════════════════════════════

    /**
     * This class has AT LEAST THREE reasons to change:
     *   1. Business rules around user creation change
     *   2. Database schema / technology changes
     *   3. Email template / SMTP settings change
     *   4. Report format changes
     *
     * Any one of these changes forces you to touch THIS file,
     * risking breaking the other responsibilities.
     */
    static class BadUserManager {

        // Responsibility 1: User logic
        public void createUser(String name, String email) {
            System.out.println("[BAD] Validating user: " + name);
            // DB code mixed in here ↓
            System.out.println("[BAD] INSERT INTO users VALUES (" + name + ", " + email + ")");
            // Email code mixed in here ↓
            System.out.println("[BAD] Sending welcome email to " + email + " via SMTP...");
            // Logging mixed in here ↓
            System.out.println("[BAD] Writing to app.log: User created " + email);
        }

        // Responsibility 2: Reporting
        public String generateUserReport(List<String> users) {
            return "REPORT: " + users.size() + " users found.";
        }

        // Responsibility 3: Authentication
        public boolean authenticate(String email, String password) {
            return "password".equals(password); // oversimplified
        }
    }


    // ═══════════════════════════════════════════════════════
    // ✅ SRP COMPLIANT – each class has ONE responsibility
    // ═══════════════════════════════════════════════════════

    /** Responsibility: Validate and hold user data */
    static class User {
        private final String name;
        private final String email;

        public User(String name, String email) {
            if (name == null || name.isBlank())
                throw new IllegalArgumentException("Name is required.");
            if (!email.contains("@"))
                throw new IllegalArgumentException("Invalid email: " + email);
            this.name  = name;
            this.email = email;
        }

        public String getName()  { return name;  }
        public String getEmail() { return email; }

        @Override
        public String toString() { return "User[" + name + ", " + email + "]"; }
    }

    /** Responsibility: Persisting users to storage */
    static class UserRepository {
        private final List<User> store = new ArrayList<>();

        public void save(User user) {
            store.add(user);
            // In real code: entityManager.persist(user);
            System.out.println("  [REPO] Saved: " + user);
        }

        public List<User> findAll() { return new ArrayList<>(store); }

        public boolean existsByEmail(String email) {
            return store.stream().anyMatch(u -> u.getEmail().equals(email));
        }
    }

    /** Responsibility: Sending emails */
    static class EmailService {
        public void sendWelcomeEmail(User user) {
            // In real code: connect to SMTP, build MimeMessage, etc.
            System.out.println("  [EMAIL] Welcome email sent to " + user.getEmail());
        }

        public void sendPasswordResetEmail(User user, String token) {
            System.out.println("  [EMAIL] Password reset link sent to " + user.getEmail()
                               + " | token: " + token);
        }
    }

    /** Responsibility: Generating user reports */
    static class UserReportService {
        public String generateSummaryReport(List<User> users) {
            StringBuilder sb = new StringBuilder("=== USER REPORT ===\n");
            sb.append("Total users: ").append(users.size()).append("\n");
            users.forEach(u -> sb.append("  - ").append(u).append("\n"));
            return sb.toString();
        }
    }

    /** Responsibility: Orchestrating the user registration FLOW */
    static class UserRegistrationService {
        // This class coordinates the others – it's its own responsibility
        private final UserRepository   repository;
        private final EmailService     emailService;

        public UserRegistrationService(UserRepository repository,
                                       EmailService emailService) {
            this.repository   = repository;
            this.emailService = emailService;
        }

        public User registerUser(String name, String email) {
            if (repository.existsByEmail(email)) {
                throw new IllegalStateException("Email already registered: " + email);
            }
            User user = new User(name, email);         // validation in User
            repository.save(user);                     // persistence in Repository
            emailService.sendWelcomeEmail(user);       // communication in EmailService
            return user;
        }
    }


    // ═══════════════════════════════════════════════════════
    // MAIN
    // ═══════════════════════════════════════════════════════
    public static void main(String[] args) {

        System.out.println("=== SRP DEMO ===\n");

        System.out.println("--- BAD: One class doing everything ---");
        BadUserManager bad = new BadUserManager();
        bad.createUser("Abel", "abel@example.com");
        System.out.println();

        System.out.println("--- GOOD: SRP-compliant design ---");
        UserRepository        repo       = new UserRepository();
        EmailService          email      = new EmailService();
        UserRegistrationService regSvc   = new UserRegistrationService(repo, email);
        UserReportService     reportSvc  = new UserReportService();

        User u1 = regSvc.registerUser("Abel Tadesse", "abel@example.com");
        User u2 = regSvc.registerUser("Sara Jones", "sara@example.com");
        System.out.println();

        System.out.println("--- REPORT (separate responsibility) ---");
        System.out.print(reportSvc.generateSummaryReport(repo.findAll()));

        System.out.println("\n--- Attempting duplicate registration ---");
        try {
            regSvc.registerUser("Abel Again", "abel@example.com");
        } catch (IllegalStateException e) {
            System.out.println("  [BLOCKED] " + e.getMessage());
        }
    }
}
