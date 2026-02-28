package com.abel.ead.ch5_patterns.builder;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * ============================================================
 *  CHAPTER 5 – DESIGN PATTERN 3: BUILDER
 * ============================================================
 *
 *  CATEGORY: Creational Pattern
 *
 *  PROBLEM IT SOLVES:
 *  When constructing complex objects with many parameters,
 *  especially optional ones, constructors become unwieldy.
 *
 *  CLASSIC PROBLEM – "Telescoping Constructor":
 *    new Pizza("large")
 *    new Pizza("large", "thin")
 *    new Pizza("large", "thin", true)
 *    new Pizza("large", "thin", true, "pepperoni")
 *    new Pizza("large", "thin", true, "pepperoni", "mushrooms")
 *    … ← unreadable, error-prone
 *
 *  BUILDER SOLUTION:
 *    Pizza pizza = new Pizza.Builder("large")
 *        .crust("thin")
 *        .extraCheese()
 *        .topping("pepperoni")
 *        .topping("mushrooms")
 *        .build();
 *
 *  BENEFITS:
 *   - Fluent, readable object construction
 *   - Mandatory vs optional parameters clearly separated
 *   - Immutable objects easily supported
 *   - Named parameters (unlike positional constructors)
 *
 *  Prepared by : Abel Tadesse
 *  Course      : Enterprise Application Development (Year 5)
 * ============================================================
 */

// ── EXAMPLE 1: HTTP Request Builder ──────────────────────────
/**
 * Represents an immutable HTTP request object.
 * Once built, it cannot be modified (no setters).
 * The Builder collects all the settings, then build() creates
 * the final immutable object.
 */
class HttpRequest {

    // All fields are final – immutable after construction
    private final String              url;
    private final String              method;
    private final List<String>        headers;
    private final String              body;
    private final int                 timeoutMs;
    private final boolean             followRedirects;
    private final String              contentType;
    private final LocalDateTime       createdAt;

    // ── Private constructor – only Builder can call this ─────
    private HttpRequest(Builder builder) {
        this.url             = builder.url;
        this.method          = builder.method;
        this.headers         = Collections.unmodifiableList(builder.headers);
        this.body            = builder.body;
        this.timeoutMs       = builder.timeoutMs;
        this.followRedirects = builder.followRedirects;
        this.contentType     = builder.contentType;
        this.createdAt       = LocalDateTime.now();
    }

    // ── Getters (no setters = immutable) ────────────────────
    public String          getUrl()             { return url;             }
    public String          getMethod()          { return method;          }
    public List<String>    getHeaders()         { return headers;         }
    public String          getBody()            { return body;            }
    public int             getTimeoutMs()       { return timeoutMs;       }
    public boolean         isFollowRedirects()  { return followRedirects; }
    public String          getContentType()     { return contentType;     }

    @Override
    public String toString() {
        return String.format(
            "HttpRequest{%n" +
            "  url=%s%n  method=%s%n  contentType=%s%n" +
            "  headers=%s%n  body=%s%n  timeout=%dms%n" +
            "  followRedirects=%b%n  createdAt=%s%n}",
            url, method, contentType, headers, body,
            timeoutMs, followRedirects,
            createdAt.format(DateTimeFormatter.ISO_LOCAL_TIME));
    }

    // ═══════════════════════════════════════════════════════
    // INNER BUILDER CLASS
    // ═══════════════════════════════════════════════════════
    public static class Builder {

        // MANDATORY field – must be provided to Builder constructor
        private final String url;

        // OPTIONAL fields – sensible defaults provided
        private String       method          = "GET";
        private List<String> headers         = new ArrayList<>();
        private String       body            = null;
        private int          timeoutMs       = 5000;
        private boolean      followRedirects = true;
        private String       contentType     = "application/json";

        /**
         * Constructor takes only the mandatory parameters.
         * Everything else is optional and has a default.
         */
        public Builder(String url) {
            if (url == null || url.isBlank()) {
                throw new IllegalArgumentException("URL is mandatory.");
            }
            this.url = url;
        }

        // ── Fluent setter methods – each returns 'this' ───────
        // Returning 'this' enables METHOD CHAINING: .method("POST").header(…).body(…)

        public Builder method(String method) {
            this.method = method.toUpperCase();
            return this;  // ← enables chaining
        }

        public Builder header(String name, String value) {
            this.headers.add(name + ": " + value);
            return this;
        }

        public Builder body(String body) {
            this.body = body;
            return this;
        }

        public Builder timeout(int milliseconds) {
            if (milliseconds <= 0) throw new IllegalArgumentException("Timeout must be positive.");
            this.timeoutMs = milliseconds;
            return this;
        }

        public Builder followRedirects(boolean follow) {
            this.followRedirects = follow;
            return this;
        }

        public Builder contentType(String contentType) {
            this.contentType = contentType;
            return this;
        }

        /**
         * Terminal method – validates and constructs the final object.
         * After calling build(), this Builder should not be reused.
         */
        public HttpRequest build() {
            // Final validation before construction
            if ("POST".equals(method) || "PUT".equals(method)) {
                if (body == null || body.isBlank()) {
                    System.out.println("  [BUILDER WARNING] POST/PUT request has no body.");
                }
            }
            return new HttpRequest(this);
        }
    }
}


// ── EXAMPLE 2: User Profile Builder ──────────────────────────
class UserProfile {

    private final String  username;      // mandatory
    private final String  email;         // mandatory
    private final String  firstName;
    private final String  lastName;
    private final String  bio;
    private final String  avatarUrl;
    private final boolean isPublic;
    private final int     followersCount;

    private UserProfile(Builder b) {
        this.username       = b.username;
        this.email          = b.email;
        this.firstName      = b.firstName;
        this.lastName       = b.lastName;
        this.bio            = b.bio;
        this.avatarUrl      = b.avatarUrl;
        this.isPublic       = b.isPublic;
        this.followersCount = b.followersCount;
    }

    @Override
    public String toString() {
        return String.format("UserProfile{@%s | %s %s | public=%b | followers=%d}",
            username, firstName, lastName, isPublic, followersCount);
    }

    public static class Builder {
        private final String username;
        private final String email;
        private String  firstName      = "Unknown";
        private String  lastName       = "";
        private String  bio            = "";
        private String  avatarUrl      = "https://default-avatar.png";
        private boolean isPublic       = true;
        private int     followersCount = 0;

        public Builder(String username, String email) {
            this.username = username;
            this.email    = email;
        }

        public Builder firstName(String v)   { firstName      = v; return this; }
        public Builder lastName(String v)    { lastName       = v; return this; }
        public Builder bio(String v)         { bio            = v; return this; }
        public Builder avatarUrl(String v)   { avatarUrl      = v; return this; }
        public Builder isPublic(boolean v)   { isPublic       = v; return this; }
        public Builder followers(int v)      { followersCount = v; return this; }

        public UserProfile build() {
            return new UserProfile(this);
        }
    }
}


// ── DEMO ─────────────────────────────────────────────────────
public class BuilderDemo {

    public static void main(String[] args) {

        System.out.println("=== BUILDER PATTERN DEMO ===\n");

        // ── HttpRequest – full example ────────────────────────
        System.out.println("--- Building a POST request ---");
        HttpRequest postRequest = new HttpRequest.Builder("https://api.example.com/orders")
            .method("POST")
            .header("Authorization", "Bearer eyJhbGciOiJIUzI1NiJ9...")
            .header("Accept", "application/json")
            .contentType("application/json")
            .body("{\"product\": \"Spring Boot Book\", \"qty\": 2}")
            .timeout(10_000)
            .followRedirects(false)
            .build();                   // ← terminal call, creates the immutable object

        System.out.println(postRequest);

        // ── GET request – only mandatory + a few options ──────
        System.out.println("\n--- Building a simple GET request ---");
        HttpRequest getRequest = new HttpRequest.Builder("https://api.example.com/users/42")
            .header("Authorization", "Bearer token123")
            .build();   // timeout, method, etc. use defaults

        System.out.println(getRequest);

        // ── UserProfile – optional fields demo ───────────────
        System.out.println("\n--- Building user profiles ---");

        // Full profile
        UserProfile abel = new UserProfile.Builder("abel_tadesse", "abel@example.com")
            .firstName("Abel")
            .lastName("Tadesse")
            .bio("5th Year Software Engineering student | Spring Boot enthusiast")
            .avatarUrl("https://cdn.example.com/avatars/abel.png")
            .followers(120)
            .isPublic(true)
            .build();

        // Minimal profile (only mandatory fields)
        UserProfile anonymous = new UserProfile.Builder("anon_user", "anon@example.com")
            .isPublic(false)
            .build();  // all other fields use defaults

        System.out.println("Full:    " + abel);
        System.out.println("Minimal: " + anonymous);

        /*
         * SPRING BOOT / LOMBOK CONNECTION:
         * ─────────────────────────────────────────────────
         * Lombok's @Builder generates this entire inner Builder class
         * automatically:
         *
         *   @Builder
         *   public class UserProfile {
         *       private final String username;
         *       private final String email;
         *       ...
         *   }
         *
         * Then you just write:
         *   UserProfile.builder()
         *       .username("abel")
         *       .email("abel@example.com")
         *       .build();
         *
         * Spring uses Builder pattern in:
         *   - UriComponentsBuilder  (building URLs)
         *   - MockMvcRequestBuilders (testing)
         *   - ResponseEntity.ok().body(...).build()
         *   - WebClient.builder()    (reactive HTTP client)
         */
    }
}
