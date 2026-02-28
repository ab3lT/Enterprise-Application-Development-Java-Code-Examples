package com.abel.ead.ch5_patterns.singleton;

import java.util.HashMap;
import java.util.Map;

/**
 * ============================================================
 *  CHAPTER 5 – DESIGN PATTERN 1: SINGLETON
 * ============================================================
 *
 *  CATEGORY: Creational Pattern
 *
 *  PROBLEM IT SOLVES:
 *  Ensure a class has EXACTLY ONE instance across the entire
 *  application lifecycle, and provide a global access point.
 *
 *  USE CASES:
 *   - Application configuration manager
 *   - Database connection pool
 *   - Thread-pool manager
 *   - Logger
 *   - Cache manager
 *
 *  IMPLEMENTATION VARIANTS SHOWN:
 *   1. Eager initialisation (simplest)
 *   2. Double-checked locking (thread-safe, lazy)
 *   3. Enum Singleton (recommended, prevents reflection attacks)
 *
 *  Prepared by : Abel Tadesse
 *  Course      : Enterprise Application Development (Year 5)
 * ============================================================
 */

// ── VARIANT 1: Eager Initialisation ──────────────────────────
/**
 * Instance is created when the class is first loaded.
 * ✅ Thread-safe by default (JVM class loading is atomic)
 * ⚠️  Created even if never used (wastes memory if heavy)
 */
class EagerConfigurationManager {

    // Created ONCE when the class loads
    private static final EagerConfigurationManager INSTANCE =
            new EagerConfigurationManager();

    private final Map<String, String> config = new HashMap<>();

    // ❌ Private constructor prevents: new EagerConfigurationManager()
    private EagerConfigurationManager() {
        // Load default configuration
        config.put("app.name",     "Enterprise App");
        config.put("app.version",  "1.0");
        config.put("db.pool.size", "10");
        System.out.println("  [EAGER SINGLETON] Created.");
    }

    // The ONLY way to get an instance
    public static EagerConfigurationManager getInstance() {
        return INSTANCE;
    }

    public String get(String key) {
        return config.getOrDefault(key, "NOT_FOUND");
    }

    public void set(String key, String value) {
        config.put(key, value);
    }
}


// ── VARIANT 2: Lazy + Thread-Safe (Double-Checked Locking) ───
/**
 * Instance is created only when first requested.
 * ✅ Thread-safe with double-checked locking
 * ✅ Lazy – not created until needed
 * ⚠️  More complex code
 *
 * 'volatile' ensures that once the instance is written,
 * all threads see the new value immediately (prevents
 * CPU instruction reordering / cache visibility issues).
 */
class LazyConfigurationManager {

    // 'volatile' is CRITICAL for thread safety here
    private static volatile LazyConfigurationManager instance;

    private final Map<String, String> config = new HashMap<>();

    private LazyConfigurationManager() {
        config.put("feature.darkMode",   "true");
        config.put("feature.analytics",  "false");
        System.out.println("  [LAZY SINGLETON] Created on first use.");
    }

    public static LazyConfigurationManager getInstance() {
        // First check: no lock (fast path for most calls)
        if (instance == null) {
            // Only synchronise when instance might be null
            synchronized (LazyConfigurationManager.class) {
                // Second check: in case another thread created it
                // between our first check and acquiring the lock
                if (instance == null) {
                    instance = new LazyConfigurationManager();
                }
            }
        }
        return instance;  // same instance every time
    }

    public String get(String key)                { return config.getOrDefault(key, "NOT_FOUND"); }
    public void set(String key, String value)    { config.put(key, value); }
}


// ── VARIANT 3: Enum Singleton (RECOMMENDED) ──────────────────
/**
 * ✅ Thread-safe by JVM guarantee
 * ✅ Prevents reflection attacks (reflection cannot create enum instances)
 * ✅ Handles serialisation correctly
 * ✅ Only one line!
 *
 * The enum approach is Joshua Bloch's recommended Singleton implementation.
 */
enum ApplicationCache {
    INSTANCE;  // The single instance

    private final Map<String, Object> cache = new HashMap<>();

    public void put(String key, Object value) {
        cache.put(key, value);
    }

    public Object get(String key) {
        return cache.get(key);
    }

    public boolean contains(String key) {
        return cache.containsKey(key);
    }

    public void evict(String key) {
        cache.remove(key);
    }

    public int size() { return cache.size(); }
}


// ── DEMO ─────────────────────────────────────────────────────
public class SingletonDemo {

    public static void main(String[] args) {

        System.out.println("=== SINGLETON DEMO ===\n");

        // ── Variant 1: Eager singleton ───────────────────────
        System.out.println("--- Eager Singleton ---");
        EagerConfigurationManager config1 = EagerConfigurationManager.getInstance();
        EagerConfigurationManager config2 = EagerConfigurationManager.getInstance();

        // Prove it's the same object using == (reference equality)
        System.out.println("  Same instance? " + (config1 == config2));  // true

        config1.set("db.host", "localhost");
        // config2 sees the change because they ARE the same object
        System.out.println("  config2.get('db.host') = " + config2.get("db.host"));
        System.out.println();

        // ── Variant 2: Lazy singleton ────────────────────────
        System.out.println("--- Lazy Singleton (double-checked locking) ---");
        LazyConfigurationManager lazy1 = LazyConfigurationManager.getInstance();
        LazyConfigurationManager lazy2 = LazyConfigurationManager.getInstance();
        System.out.println("  Same instance? " + (lazy1 == lazy2));  // true
        System.out.println("  dark mode: " + lazy1.get("feature.darkMode"));
        System.out.println();

        // ── Variant 3: Enum singleton ─────────────────────────
        System.out.println("--- Enum Singleton (recommended) ---");
        ApplicationCache.INSTANCE.put("user:abel", "Abel Tadesse");
        ApplicationCache.INSTANCE.put("user:sara", "Sara Jones");

        // Accessed from anywhere in the application
        System.out.println("  Cache size: " + ApplicationCache.INSTANCE.size());
        System.out.println("  user:abel = " + ApplicationCache.INSTANCE.get("user:abel"));

        ApplicationCache.INSTANCE.evict("user:sara");
        System.out.println("  After evict, size: " + ApplicationCache.INSTANCE.size());
        System.out.println("  Contains user:sara? " + ApplicationCache.INSTANCE.contains("user:sara"));

        /*
         * SPRING BOOT CONNECTION:
         * ─────────────────────────────────────────────────
         * In Spring Boot you NEVER write the Singleton pattern yourself.
         * Spring's ApplicationContext IS the singleton registry.
         *
         * @Service
         * public class UserService { ... }
         *
         * Spring creates EXACTLY ONE UserService bean and reuses it
         * everywhere it is injected – this IS the Singleton pattern.
         *
         * Default scope = @Scope("singleton")
         * Alternative  = @Scope("prototype") → new instance each time
         */
    }
}
