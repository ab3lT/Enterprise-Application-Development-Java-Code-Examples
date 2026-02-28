//package com.abel.ead.ch6_springboot;
//
//import java.time.LocalDateTime;
//import java.util.*;
//
///**
// * ============================================================
// *  CHAPTER 6 – TRANSITION TO SPRING BOOT
// *  "Putting it all together"
// * ============================================================
// *
// *  This file shows a COMPLETE mini application that combines:
// *
// *   ┌─────────────────────────────────────────────────────┐
// *   │  OOP CONCEPT       →  SPRING BOOT MAPPING           │
// *   ├─────────────────────────────────────────────────────┤
// *   │  Class             →  @Component / @Service / @Repo │
// *   │  Interface         →  Repository/Service contracts  │
// *   │  Encapsulation     →  Private fields + constructor  │
// *   │  Inheritance       →  Base entities / controllers   │
// *   │  Polymorphism      →  Multiple bean implementations │
// *   │  Abstraction       →  Repository interfaces         │
// *   │  Composition       →  Service composes repositories │
// *   ├─────────────────────────────────────────────────────┤
// *   │  SRP               →  Layered architecture          │
// *   │  OCP               →  Adding new features = new cls │
// *   │  DIP               →  @Autowired interfaces         │
// *   ├─────────────────────────────────────────────────────┤
// *   │  Singleton         →  Default bean scope            │
// *   │  Factory           →  @Bean methods                 │
// *   │  Builder           →  @Builder / Lombok             │
// *   │  DI                →  Spring IoC container          │
// *   │  MVC               →  Controller/Service/Repository │
// *   │  Repository Pattern→  Spring Data JPA               │
// *   │  Strategy Pattern  →  Swappable service beans       │
// *   └─────────────────────────────────────────────────────┘
// *
// *  Prepared by : Abel Tadesse
// *  Course      : Enterprise Application Development (Year 5)
// * ============================================================
// */
//
//
//// ════════════════════════════════════════════════════════════
//// DOMAIN LAYER – @Entity classes
//// ════════════════════════════════════════════════════════════
//
///** Simulates a JPA @Entity */
//class Task {
//    // In Spring Boot: @Id @GeneratedValue
//    private final long   id;
//    private       String title;
//    private       String description;
//    private       String status;      // "TODO" | "IN_PROGRESS" | "DONE"
//    private       String assignedTo;
//    private final LocalDateTime createdAt;
//    private       LocalDateTime updatedAt;
//
//    public Task(long id, String title, String description, String assignedTo) {
//        this.id          = id;
//        this.title       = title;
//        this.description = description;
//        this.assignedTo  = assignedTo;
//        this.status      = "TODO";
//        this.createdAt   = LocalDateTime.now();
//        this.updatedAt   = LocalDateTime.now();
//    }
//
//    // Getters
//    public long          getId()          { return id;          }
//    public String        getTitle()       { return title;       }
//    public String        getDescription() { return description; }
//    public String        getStatus()      { return status;      }
//    public String        getAssignedTo()  { return assignedTo;  }
//    public LocalDateTime getCreatedAt()   { return createdAt;   }
//    public LocalDateTime getUpdatedAt()   { return updatedAt;   }
//
//    // Setters (simulate @Setter from Lombok)
//    public void setStatus(String status)   {
//        this.status    = status;
//        this.updatedAt = LocalDateTime.now();
//    }
//    public void setTitle(String title)          { this.title = title;             }
//    public void setDescription(String desc)     { this.description = desc;        }
//    public void setAssignedTo(String assignee)  { this.assignedTo = assignee;     }
//
//    @Override
//    public String toString() {
//        return String.format("Task[#%d | '%s' | %s | @%s]",
//                             id, title, status, assignedTo);
//    }
//}
//
///** Simple DTO (Data Transfer Object) for creating tasks */
//class CreateTaskRequest {
//    private final String title;
//    private final String description;
//    private final String assignedTo;
//
//    public CreateTaskRequest(String title, String description, String assignedTo) {
//        this.title       = title;
//        this.description = description;
//        this.assignedTo  = assignedTo;
//    }
//
//    public String getTitle()       { return title;       }
//    public String getDescription() { return description; }
//    public String getAssignedTo()  { return assignedTo;  }
//}
//
//
//// ════════════════════════════════════════════════════════════
//// DATA ACCESS LAYER – @Repository interfaces
//// ════════════════════════════════════════════════════════════
//
///**
// * In Spring Boot: public interface TaskRepository extends JpaRepository<Task, Long>
// * Spring Data auto-generates the implementation – you never write it.
// * Here we write it manually to understand what's happening under the hood.
// */
//interface TaskRepository {
//    Task              save(Task task);
//    Optional<Task>    findById(long id);
//    List<Task>        findAll();
//    List<Task>        findByStatus(String status);
//    List<Task>        findByAssignedTo(String assignee);
//    void              deleteById(long id);
//    long              count();
//}
//
//// ── Simulates Spring Data JPA's generated implementation ──────
//class InMemoryTaskRepository implements TaskRepository {
//
//    private final Map<Long, Task> store = new LinkedHashMap<>();
//    private long idSequence = 1L; // auto-increment like MySQL
//
//    public long nextId() { return idSequence++; }
//
//    @Override public Task save(Task task) {
//        store.put(task.getId(), task);
//        return task;
//    }
//
//    @Override public Optional<Task> findById(long id) {
//        return Optional.ofNullable(store.get(id));
//    }
//
//    @Override public List<Task> findAll() {
//        return new ArrayList<>(store.values());
//    }
//
//    @Override public List<Task> findByStatus(String status) {
//        return store.values().stream()
//                    .filter(t -> t.getStatus().equals(status))
//                    .toList();
//    }
//
//    @Override public List<Task> findByAssignedTo(String assignee) {
//        return store.values().stream()
//                    .filter(t -> t.getAssignedTo().equals(assignee))
//                    .toList();
//    }
//
//    @Override public void deleteById(long id) { store.remove(id); }
//
//    @Override public long count() { return store.size(); }
//}
//
//
//// ════════════════════════════════════════════════════════════
//// NOTIFICATION STRATEGY (Strategy Pattern)
//// ════════════════════════════════════════════════════════════
//
///** In Spring Boot: multiple @Component beans implementing this */
//interface TaskNotificationStrategy {
//    void notifyAssignment(Task task);
//    void notifyCompletion(Task task);
//}
//
//class EmailTaskNotifier implements TaskNotificationStrategy {
//    @Override
//    public void notifyAssignment(Task task) {
//        System.out.println("    [EMAIL] Assignment notification: '" +
//                           task.getTitle() + "' assigned to " + task.getAssignedTo());
//    }
//    @Override
//    public void notifyCompletion(Task task) {
//        System.out.println("    [EMAIL] Task '" + task.getTitle() + "' marked DONE!");
//    }
//}
//
//class SmsTaskNotifier implements TaskNotificationStrategy {
//    @Override
//    public void notifyAssignment(Task task) {
//        System.out.println("    [SMS] New task: " + task.getTitle() +
//                           " → " + task.getAssignedTo());
//    }
//    @Override
//    public void notifyCompletion(Task task) {
//        System.out.println("    [SMS] Done: " + task.getTitle());
//    }
//}
//
///** Composite: notify via multiple channels (decorator idea) */
//class MultiChannelTaskNotifier implements TaskNotificationStrategy {
//    private final List<TaskNotificationStrategy> notifiers;
//
//    public MultiChannelTaskNotifier(TaskNotificationStrategy... notifiers) {
//        this.notifiers = Arrays.asList(notifiers);
//    }
//
//    @Override
//    public void notifyAssignment(Task task) {
//        notifiers.forEach(n -> n.notifyAssignment(task));
//    }
//    @Override
//    public void notifyCompletion(Task task) {
//        notifiers.forEach(n -> n.notifyCompletion(task));
//    }
//}
//
//
//// ════════════════════════════════════════════════════════════
//// BUSINESS LOGIC LAYER – @Service
//// ════════════════════════════════════════════════════════════
//
///**
// * In Spring Boot: @Service public class TaskService { ... }
// *
// * Applies:
// *  SRP  – only manages task business logic
// *  DIP  – depends on TaskRepository interface
// *  DI   – dependencies injected via constructor
// *  OCP  – notification strategy can be swapped/extended
// */
//class TaskService {
//
//    // All final (immutable after construction) – best practice
//    private final TaskRepository          repository;
//    private final TaskNotificationStrategy notifier;
//
//    // ← In Spring Boot: Spring injects these automatically
//    public TaskService(TaskRepository repository,
//                       TaskNotificationStrategy notifier) {
//        this.repository = repository;
//        this.notifier   = notifier;
//    }
//
//    /**
//     * Create a new task.
//     * In Spring Boot: would be @Transactional
//     */
//    public Task createTask(CreateTaskRequest request) {
//        // Validate input (SRP: could be in a separate Validator bean)
//        if (request.getTitle() == null || request.getTitle().isBlank()) {
//            throw new IllegalArgumentException("Task title is required.");
//        }
//
//        // Generate ID (Spring Data does this with @GeneratedValue)
//        long id = ((InMemoryTaskRepository) repository).nextId();
//
//        Task task = new Task(id,
//                             request.getTitle(),
//                             request.getDescription(),
//                             request.getAssignedTo());
//
//        Task saved = repository.save(task);
//        notifier.notifyAssignment(saved);
//        return saved;
//    }
//
//    /** Update task status with business rule validation */
//    public Task updateStatus(long taskId, String newStatus) {
//        // Valid transitions: TODO→IN_PROGRESS, IN_PROGRESS→DONE
//        List<String> validStatuses = List.of("TODO", "IN_PROGRESS", "DONE");
//        if (!validStatuses.contains(newStatus)) {
//            throw new IllegalArgumentException("Invalid status: " + newStatus);
//        }
//
//        Task task = repository.findById(taskId)
//            .orElseThrow(() -> new NoSuchElementException("Task #" + taskId + " not found"));
//
//        String oldStatus = task.getStatus();
//        task.setStatus(newStatus);
//        Task updated = repository.save(task);
//
//        if ("DONE".equals(newStatus) && !"DONE".equals(oldStatus)) {
//            notifier.notifyCompletion(updated);
//        }
//
//        return updated;
//    }
//
//    public List<Task> getAllTasks()                      { return repository.findAll();           }
//    public List<Task> getTasksByStatus(String status)   { return repository.findByStatus(status); }
//    public List<Task> getTasksFor(String assignee)      { return repository.findByAssignedTo(assignee); }
//    public Optional<Task> getTask(long id)              { return repository.findById(id);         }
//    public long getTotalTaskCount()                     { return repository.count();              }
//
//    public void deleteTask(long id) {
//        if (repository.findById(id).isEmpty()) {
//            throw new NoSuchElementException("Task #" + id + " not found.");
//        }
//        repository.deleteById(id);
//    }
//}
//
//
//// ════════════════════════════════════════════════════════════
//// PRESENTATION LAYER – @RestController
//// ════════════════════════════════════════════════════════════
//
///** Simulates HTTP response */
//class Response<T> {
//    private final int    status;
//    private final String message;
//    private final T      body;
//
//    private Response(int status, String message, T body) {
//        this.status = status; this.message = message; this.body = body;
//    }
//    public static <T> Response<T> ok(T body)          { return new Response<>(200, "OK", body);      }
//    public static <T> Response<T> created(T body)     { return new Response<>(201, "CREATED", body); }
//    public static <T> Response<T> error(String msg)   { return new Response<>(400, msg, null);       }
//    public static <T> Response<T> notFound(String msg){ return new Response<>(404, msg, null);       }
//
//    @Override public String toString() {
//        return String.format("[HTTP %d] %s → %s", status, message, body);
//    }
//}
//
///**
// * In Spring Boot:
// * @RestController
// * @RequestMapping("/api/tasks")
// */
//class TaskController {
//
//    // ← In Spring Boot: @Autowired (constructor injection preferred)
//    private final TaskService taskService;
//
//    public TaskController(TaskService taskService) {
//        this.taskService = taskService;
//    }
//
//    // @GetMapping
//    public Response<List<Task>> getAllTasks() {
//        return Response.ok(taskService.getAllTasks());
//    }
//
//    // @GetMapping("/{id}")
//    public Response<Task> getTask(long id) {
//        return taskService.getTask(id)
//            .map(Response::ok)
//            .orElse(Response.notFound("Task #" + id + " not found"));
//    }
//
//    // @PostMapping
//    public Response<Task> createTask(String title, String description, String assignee) {
//        try {
//            CreateTaskRequest req = new CreateTaskRequest(title, description, assignee);
//            return Response.created(taskService.createTask(req));
//        } catch (IllegalArgumentException e) {
//            return Response.error(e.getMessage());
//        }
//    }
//
//    // @PatchMapping("/{id}/status")
//    public Response<Task> updateStatus(long id, String status) {
//        try {
//            return Response.ok(taskService.updateStatus(id, status));
//        } catch (NoSuchElementException e) {
//            return Response.notFound(e.getMessage());
//        } catch (IllegalArgumentException e) {
//            return Response.error(e.getMessage());
//        }
//    }
//
//    // @GetMapping("?status=...")
//    public Response<List<Task>> getByStatus(String status) {
//        return Response.ok(taskService.getTasksByStatus(status));
//    }
//}
//
//
//// ════════════════════════════════════════════════════════════
//// APPLICATION ENTRY POINT (simulates Spring Boot startup)
//// ════════════════════════════════════════════════════════════
//
///**
// * Simulates what Spring Boot's @SpringBootApplication does:
// *  1. Scans for components (we do this manually here)
// *  2. Creates beans (we use 'new' here)
// *  3. Wires dependencies (we pass them in constructors)
// *  4. Starts the server (we call methods directly)
// */
//public class TaskManagementApp {
//
//    public static void main(String[] args) {
//
//        System.out.println("========================================");
//        System.out.println("  TASK MANAGEMENT APP – Spring Boot Demo");
//        System.out.println("  Abel Tadesse | Enterprise App Dev (Y5)");
//        System.out.println("========================================\n");
//
//        // ── Step 1: Create beans (Spring does this via component scan) ─
//        System.out.println("[STARTUP] Initialising beans...");
//        TaskRepository           repo      = new InMemoryTaskRepository();
//        TaskNotificationStrategy notifier  = new MultiChannelTaskNotifier(
//                                                 new EmailTaskNotifier(),
//                                                 new SmsTaskNotifier());
//        TaskService              service   = new TaskService(repo, notifier);
//        TaskController           controller= new TaskController(service);
//        System.out.println("[STARTUP] All beans ready.\n");
//
//        // ── Step 2: Simulate HTTP requests ────────────────────
//
//        System.out.println("══ POST /api/tasks (create tasks) ══════");
//        System.out.println(controller.createTask(
//            "Implement User Login", "JWT-based auth endpoint", "Abel"));
//        System.out.println();
//        System.out.println(controller.createTask(
//            "Write Unit Tests", "Cover service layer with Mockito", "Sara"));
//        System.out.println();
//        System.out.println(controller.createTask(
//            "Set Up CI Pipeline", "GitHub Actions for build + test", "Abel"));
//        System.out.println();
//        System.out.println(controller.createTask(
//            "Database Migration", "Flyway scripts for V2 schema", "Carlos"));
//        System.out.println();
//
//        System.out.println("══ GET /api/tasks (all tasks) ══════════");
//        Response<List<Task>> all = controller.getAllTasks();
//        all.body.forEach(t -> System.out.println("  " + t));
//        System.out.println();
//
//        System.out.println("══ PATCH /api/tasks/1/status → IN_PROGRESS ══");
//        System.out.println(controller.updateStatus(1, "IN_PROGRESS"));
//        System.out.println();
//
//        System.out.println("══ PATCH /api/tasks/1/status → DONE ════");
//        System.out.println(controller.updateStatus(1, "DONE"));
//        System.out.println();
//
//        System.out.println("══ GET /api/tasks?status=TODO ══════════");
//        controller.getByStatus("TODO").body.forEach(t -> System.out.println("  " + t));
//        System.out.println();
//
//        System.out.println("══ GET /api/tasks/99 (not found) ═══════");
//        System.out.println(controller.getTask(99));
//        System.out.println();
//
//        System.out.println("══ POST invalid task ═══════════════════");
//        System.out.println(controller.createTask("", "No title given", "Nobody"));
//        System.out.println();
//
//        System.out.println("══ Final Statistics ════════════════════");
//        System.out.println("  Total tasks      : " + service.getTotalTaskCount());
//        System.out.println("  TODO tasks       : " + service.getTasksByStatus("TODO").size());
//        System.out.println("  IN_PROGRESS tasks: " + service.getTasksByStatus("IN_PROGRESS").size());
//        System.out.println("  DONE tasks       : " + service.getTasksByStatus("DONE").size());
//        System.out.println("\nTasks assigned to Abel:");
//        service.getTasksFor("Abel").forEach(t -> System.out.println("  " + t));
//    }
//}
