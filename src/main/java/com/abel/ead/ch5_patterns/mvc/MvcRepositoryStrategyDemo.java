//package com.abel.ead.ch5_patterns.mvc;
//
//import java.time.LocalDateTime;
//import java.util.*;
//
///**
// * ============================================================
// *  CHAPTER 5 – DESIGN PATTERNS 5, 6 & 7:
// *  MVC PATTERN + REPOSITORY PATTERN + STRATEGY PATTERN
// * ============================================================
// *
// *  This file simulates a mini Spring Boot application WITHOUT
// *  the framework to show you exactly what Spring is doing.
// *
// *  LAYOUT:
// *   - Domain Model  (Product, Order)
// *   - Repository    (data access abstraction)
// *   - Service       (business logic)
// *   - Controller    (HTTP handling)
// *   - Strategy      (pluggable pricing algorithms)
// *   - Main          (wires everything together)
// *
// *  Prepared by : Abel Tadesse
// *  Course      : Enterprise Application Development (Year 5)
// * ============================================================
// */
//
//
//// ════════════════════════════════════════════════════════════
//// DOMAIN MODELS
//// ════════════════════════════════════════════════════════════
//
///** Represents a product in our catalogue. Simulates a JPA @Entity. */
//class Product {
//    private final long   id;
//    private       String name;
//    private       double price;
//    private       int    stockLevel;
//
//    public Product(long id, String name, double price, int stockLevel) {
//        this.id = id; this.name = name; this.price = price; this.stockLevel = stockLevel;
//    }
//
//    // Getters
//    public long   getId()         { return id;         }
//    public String getName()       { return name;       }
//    public double getPrice()      { return price;      }
//    public int    getStockLevel() { return stockLevel; }
//
//    // Setters (mutable for updates)
//    public void setPrice(double price)       { this.price = price;      }
//    public void setStockLevel(int level)     { this.stockLevel = level; }
//
//    @Override public String toString() {
//        return String.format("Product[#%d | %s | £%.2f | stock: %d]",
//                             id, name, price, stockLevel);
//    }
//}
//
///** Represents a placed order. */
//class Order {
//    private final long          id;
//    private final List<Product> items;
//    private final String        customerEmail;
//    private       String        status;
//    private final LocalDateTime createdAt;
//
//    public Order(long id, List<Product> items, String customerEmail) {
//        this.id            = id;
//        this.items         = new ArrayList<>(items);
//        this.customerEmail = customerEmail;
//        this.status        = "PENDING";
//        this.createdAt     = LocalDateTime.now();
//    }
//
//    public long          getId()            { return id;            }
//    public List<Product> getItems()         { return items;         }
//    public String        getCustomerEmail() { return customerEmail; }
//    public String        getStatus()        { return status;        }
//    public void          setStatus(String s){ this.status = s;      }
//
//    public double getTotal() {
//        return items.stream().mapToDouble(Product::getPrice).sum();
//    }
//
//    @Override public String toString() {
//        return String.format("Order[#%d | %s | £%.2f | %s | %d items]",
//                             id, customerEmail, getTotal(), status, items.size());
//    }
//}
//
//
//// ════════════════════════════════════════════════════════════
//// DESIGN PATTERN 6: REPOSITORY PATTERN
//// ════════════════════════════════════════════════════════════
//
///**
// * Repository interface – the abstraction.
// * This is what you'd get from 'extends JpaRepository<Product, Long>'
// * in Spring Boot, but here we write it manually for learning.
// *
// * The Service only knows about THIS interface.
// * The concrete storage mechanism (in-memory, SQL, NoSQL) is hidden.
// */
//interface ProductRepository {
//    Product         save(Product product);
//    Optional<Product> findById(long id);
//    List<Product>   findAll();
//    List<Product>   findByNameContaining(String keyword);
//    void            deleteById(long id);
//    boolean         existsById(long id);
//}
//
///** In-memory implementation – simulates Spring Data JPA */
//class InMemoryProductRepository implements ProductRepository {
//
//    // Simulates a database table (Map = primary key → row)
//    private final Map<Long, Product> db = new LinkedHashMap<>();
//
//    @Override
//    public Product save(Product product) {
//        db.put(product.getId(), product);
//        return product;
//    }
//
//    @Override
//    public Optional<Product> findById(long id) {
//        return Optional.ofNullable(db.get(id));
//    }
//
//    @Override
//    public List<Product> findAll() {
//        return new ArrayList<>(db.values());
//    }
//
//    @Override
//    public List<Product> findByNameContaining(String keyword) {
//        String lower = keyword.toLowerCase();
//        return db.values().stream()
//                 .filter(p -> p.getName().toLowerCase().contains(lower))
//                 .toList();
//    }
//
//    @Override
//    public void deleteById(long id) {
//        db.remove(id);
//    }
//
//    @Override
//    public boolean existsById(long id) {
//        return db.containsKey(id);
//    }
//}
//
//
//// ════════════════════════════════════════════════════════════
//// DESIGN PATTERN 7: STRATEGY PATTERN
//// ════════════════════════════════════════════════════════════
//
///**
// * Pricing strategy interface.
// * Different algorithms for calculating the final price.
// * Adding a new pricing rule = adding a new class, nothing else.
// */
//interface PricingStrategy {
//    double calculatePrice(double basePrice);
//    String getStrategyName();
//}
//
//class RegularPricing implements PricingStrategy {
//    @Override public double calculatePrice(double p) { return p; }
//    @Override public String getStrategyName()        { return "Regular price"; }
//}
//
//class StudentPricing implements PricingStrategy {
//    @Override public double calculatePrice(double p) { return p * 0.80; }
//    @Override public String getStrategyName()        { return "Student discount (20% off)"; }
//}
//
//class FlashSalePricing implements PricingStrategy {
//    private final double discountPercent;
//    public FlashSalePricing(double discountPercent) { this.discountPercent = discountPercent; }
//    @Override public double calculatePrice(double p) { return p * (1 - discountPercent / 100); }
//    @Override public String getStrategyName() {
//        return String.format("Flash sale (%.0f%% off)", discountPercent);
//    }
//}
//
//class BulkPricing implements PricingStrategy {
//    private final int    minimumQuantity;
//    private final double discountRate;
//
//    public BulkPricing(int minimumQuantity, double discountRate) {
//        this.minimumQuantity = minimumQuantity;
//        this.discountRate    = discountRate;
//    }
//
//    @Override
//    public double calculatePrice(double p) { return p * (1 - discountRate); }
//
//    @Override
//    public String getStrategyName() {
//        return String.format("Bulk pricing (min qty: %d, %.0f%% off)",
//                             minimumQuantity, discountRate * 100);
//    }
//}
//
//
//// ════════════════════════════════════════════════════════════
//// DESIGN PATTERN 5: MVC – SERVICE LAYER
//// ════════════════════════════════════════════════════════════
//
///**
// * ProductService = the BUSINESS LOGIC layer (MVC Model behaviour).
// *
// * In Spring Boot this would be annotated @Service.
// * It uses the Repository (DIP) and PricingStrategy (Strategy).
// * It has a single responsibility: product management business logic.
// */
//class ProductService {
//
//    private final ProductRepository repository;       // DIP: interface reference
//    private       PricingStrategy   pricingStrategy;  // Strategy: swappable
//
//    // Constructor injection of mandatory dependency
//    public ProductService(ProductRepository repository,
//                          PricingStrategy   pricingStrategy) {
//        this.repository      = repository;
//        this.pricingStrategy = pricingStrategy;
//    }
//
//    // Allow changing the strategy at runtime (Strategy pattern benefit)
//    public void setPricingStrategy(PricingStrategy strategy) {
//        this.pricingStrategy = strategy;
//        System.out.println("  [SERVICE] Pricing strategy changed to: " +
//                           strategy.getStrategyName());
//    }
//
//    public Product addProduct(long id, String name, double basePrice, int stock) {
//        if (repository.existsById(id)) {
//            throw new IllegalArgumentException("Product #" + id + " already exists.");
//        }
//        double finalPrice = pricingStrategy.calculatePrice(basePrice);
//        Product product = new Product(id, name, finalPrice, stock);
//        return repository.save(product);
//    }
//
//    public Optional<Product> findProduct(long id) {
//        return repository.findById(id);
//    }
//
//    public List<Product> getAllProducts() {
//        return repository.findAll();
//    }
//
//    public List<Product> searchProducts(String keyword) {
//        return repository.findByNameContaining(keyword);
//    }
//
//    public Product updateStock(long id, int newStock) {
//        Product product = repository.findById(id)
//            .orElseThrow(() -> new NoSuchElementException("Product #" + id + " not found"));
//        product.setStockLevel(newStock);
//        return repository.save(product);
//    }
//
//    public void removeProduct(long id) {
//        if (!repository.existsById(id)) {
//            throw new NoSuchElementException("Product #" + id + " not found.");
//        }
//        repository.deleteById(id);
//    }
//}
//
//
//// ════════════════════════════════════════════════════════════
//// DESIGN PATTERN 5: MVC – CONTROLLER LAYER
//// ════════════════════════════════════════════════════════════
//
///**
// * ProductController = the HTTP handling layer (MVC Controller).
// *
// * In Spring Boot this would be annotated @RestController.
// * Its ONLY job: receive requests, delegate to service, return response.
// * It contains NO business logic (that lives in ProductService).
// *
// * Simulated HTTP response wrapper.
// */
//class ApiResponse<T> {
//    private final int    statusCode;
//    private final String message;
//    private final T      data;
//
//    private ApiResponse(int code, String msg, T data) {
//        this.statusCode = code; this.message = msg; this.data = data;
//    }
//
//    public static <T> ApiResponse<T> ok(T data) {
//        return new ApiResponse<>(200, "OK", data);
//    }
//
//    public static <T> ApiResponse<T> created(T data) {
//        return new ApiResponse<>(201, "Created", data);
//    }
//
//    public static <T> ApiResponse<T> notFound(String msg) {
//        return new ApiResponse<>(404, msg, null);
//    }
//
//    public static <T> ApiResponse<T> badRequest(String msg) {
//        return new ApiResponse<>(400, msg, null);
//    }
//
//    @Override
//    public String toString() {
//        return String.format("[%d %s] data=%s", statusCode, message, data);
//    }
//}
//
///**
// * Controller: handles "HTTP" requests and responses.
// * This mirrors a @RestController @RequestMapping("/api/products").
// */
//class ProductController {
//
//    private final ProductService service;  // DI – no logic here, just delegation
//
//    public ProductController(ProductService service) {
//        this.service = service;
//    }
//
//    // ── Simulates: GET /api/products ─────────────────────────
//    public ApiResponse<List<Product>> getAllProducts() {
//        return ApiResponse.ok(service.getAllProducts());
//    }
//
//    // ── Simulates: GET /api/products/{id} ────────────────────
//    public ApiResponse<Product> getProduct(long id) {
//        Optional<Product> product = service.findProduct(id);
//        return product
//            .map(ApiResponse::ok)
//            .orElse(ApiResponse.notFound("Product #" + id + " not found"));
//    }
//
//    // ── Simulates: POST /api/products ────────────────────────
//    public ApiResponse<Product> createProduct(long id, String name,
//                                              double price, int stock) {
//        try {
//            Product created = service.addProduct(id, name, price, stock);
//            return ApiResponse.created(created);
//        } catch (IllegalArgumentException e) {
//            return ApiResponse.badRequest(e.getMessage());
//        }
//    }
//
//    // ── Simulates: GET /api/products?search=keyword ──────────
//    public ApiResponse<List<Product>> searchProducts(String keyword) {
//        List<Product> results = service.searchProducts(keyword);
//        return ApiResponse.ok(results);
//    }
//}
//
//
//// ════════════════════════════════════════════════════════════
//// MAIN DEMO
//// ════════════════════════════════════════════════════════════
//
//public class MvcRepositoryStrategyDemo {
//
//    public static void main(String[] args) {
//
//        System.out.println("=== MVC + REPOSITORY + STRATEGY DEMO ===\n");
//
//        // ── Wire everything together (Spring does this automatically) ─
//        ProductRepository repo        = new InMemoryProductRepository();
//        PricingStrategy   strategy    = new RegularPricing();
//        ProductService    service     = new ProductService(repo, strategy);
//        ProductController controller  = new ProductController(service);
//
//        // ── POST /api/products (create products) ──────────────
//        System.out.println("--- POST /api/products (create) ---");
//        System.out.println(controller.createProduct(1, "Spring Boot in Action", 45.99, 50));
//        System.out.println(controller.createProduct(2, "Clean Code",            35.00, 30));
//        System.out.println(controller.createProduct(3, "Design Patterns",       40.00, 20));
//        System.out.println(controller.createProduct(4, "Java Performance",      55.00, 10));
//        System.out.println();
//
//        // ── GET /api/products (list all) ──────────────────────
//        System.out.println("--- GET /api/products (all) ---");
//        ApiResponse<List<Product>> allResp = controller.getAllProducts();
//        System.out.println(allResp.toString().substring(0, 20) + "...");
//        allResp.data.forEach(p -> System.out.println("  " + p));
//        System.out.println();
//
//        // ── GET /api/products/2 ───────────────────────────────
//        System.out.println("--- GET /api/products/2 ---");
//        System.out.println(controller.getProduct(2));
//        System.out.println();
//
//        // ── GET /api/products/99 (not found) ──────────────────
//        System.out.println("--- GET /api/products/99 (not found) ---");
//        System.out.println(controller.getProduct(99));
//        System.out.println();
//
//        // ── GET /api/products?search=java ─────────────────────
//        System.out.println("--- GET /api/products?search=java ---");
//        ApiResponse<List<Product>> searchResp = controller.searchProducts("java");
//        searchResp.data.forEach(p -> System.out.println("  " + p));
//        System.out.println();
//
//        // ── STRATEGY: Switch pricing algorithm at runtime ─────
//        System.out.println("--- Switching to Flash Sale (30% off) ---");
//        service.setPricingStrategy(new FlashSalePricing(30.0));
//        controller.createProduct(5, "Microservices Patterns", 50.00, 25);
//        System.out.println(controller.getProduct(5)); // price should be 35.00
//
//        System.out.println("\n--- Switching to Student Pricing (20% off) ---");
//        service.setPricingStrategy(new StudentPricing());
//        controller.createProduct(6, "Algorithms Book", 60.00, 15);
//        System.out.println(controller.getProduct(6)); // price should be 48.00
//
//        System.out.println("\n--- Final product catalogue ---");
//        controller.getAllProducts().data.forEach(p -> System.out.println("  " + p));
//    }
//}
