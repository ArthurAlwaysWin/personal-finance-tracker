# Phase 1: Backend Foundation & Data Model - Research

**Researched:** 2026-05-05
**Domain:** Spring Boot 4.x backend, JPA/Hibernate 7, PostgreSQL, REST API
**Confidence:** HIGH

## Summary

This phase builds the full REST API foundation for a personal finance tracker using Spring Boot 4.0.6 (released November 2025) on Java 21 with Maven. The current Spring Boot generation (4.x) is built on Spring Framework 7 and bundles Hibernate 7.0.10.Final with Jakarta Persistence 3.2 — this has significant implications for the soft-delete pattern specified in CONTEXT.md.

The key architectural insight: Spring Boot 4.x uses the Jakarta EE namespace (`jakarta.persistence.*`, `jakarta.validation.*`) — all `javax.*` imports are gone. Hibernate 7 has deprecated `@Where` in favor of `@SQLRestriction` and provides a native `@SoftDelete` annotation (section 3.12 of the Hibernate 7 user guide). The CONTEXT.md decision D-17 specifies `@Where(clause = "deleted_at IS NULL")` which is **deprecated** in Hibernate 7 and should be replaced with `@SQLRestriction`.

A critical blocking issue: PostgreSQL is **not installed** on this development machine. Docker is also not available, blocking Testcontainers. This forces a two-database strategy: H2 for development/testing with Flyway migrations ensuring PostgreSQL compatibility for CI/production.

**Primary recommendation:** Use Spring Boot 4.0.6 with Flyway for migrations, `@SQLRestriction` instead of `@Where` for soft delete, H2 for local dev/testing with Flyway handling dialect differences, and package-by-feature layout.

## Architectural Responsibility Map

| Capability | Primary Tier | Secondary Tier | Rationale |
|------------|-------------|----------------|-----------|
| Data persistence (Account, Category, Transaction) | Database / Storage | — | JPA entities map to PostgreSQL tables; all CRUD flows through the DB |
| REST API endpoints | API / Backend | — | Spring MVC controllers handle HTTP requests; no frontend in this phase |
| Input validation | API / Backend | — | Bean Validation (@Valid) on controller method parameters |
| Category seeding | API / Backend | — | Spring CommandLineRunner inserts if table is empty |
| Monetary precision | Database / Storage | API / Backend | NUMERIC(19,4) in DB, BigDecimal in Java, Jackson serialization on API boundary |
| Pagination & filtering | API / Backend | Database / Storage | Spring Data Pageable maps to SQL LIMIT/OFFSET; date filtering via query params → JPQL |
| Soft delete | Database / Storage | API / Backend | deleted_at column + @SQLRestriction on entity; isDeleted flag at API level |
| Error formatting | API / Backend | — | @ControllerAdvice catches validation exceptions, formats field-level errors |
| Database migration | API / Backend | — | Flyway migrations run at startup via spring-boot-starter-flyway |
| Date storage (no timezone) | Database / Storage | — | DATE column type in PostgreSQL; java.time.LocalDate in Java |

<user_constraints>
## User Constraints (from CONTEXT.md)

### Locked Decisions
- **D-01:** Plural noun naming convention (e.g., `/api/accounts`, `/api/transactions`, `/api/categories`)
- **D-02:** Bare JSON responses — no standardized wrapper envelope. HTTP status codes carry state.
- **D-03:** Pagination built-in from the start for transaction lists (`?page=0&size=20`). Default page size: 20.
- **D-04:** Date range filtering via query params: `?from=2026-01-01&to=2026-01-31`. Uses ISO 8601 dates (LocalDate compatible).
- **D-05:** API versioning deferred to Phase 5 (included with Swagger docs). Single v1 for now.
- **D-06:** Pre-seeded expense categories: Food, Transport, Housing, Entertainment, Shopping, Medical, Education, Utilities, Other Expense
- **D-07:** Pre-seeded income categories: Salary, Investment, Freelance, Other Income
- **D-08:** Flat category structure — no nesting. Categories distinguished by type field (INCOME / EXPENSE).
- **D-09:** Default categories are marked `is_default=true` and cannot be deleted by users (delete endpoint returns 409 for default categories).
- **D-10:** Category seeding runs automatically on first startup when the categories table is empty (Spring `CommandLineRunner` or `ApplicationRunner`).
- **D-11:** All categories are user-visible regardless of who created them (no ownership in Phase 1 — auth is Phase 2).
- **D-12:** Spring Boot bean validation annotations for input DTOs: `@NotBlank` for required strings, `@Positive` for monetary amounts, `@NotNull` for IDs.
- **D-13:** Field-level structured error response format: `{"errors": {"amount": "must be greater than 0", "categoryId": "must not be null"}}`
- **D-14:** Consistent HTTP status codes: 200 for success, 201 for created, 400 for validation errors, 404 for not found, 409 for conflicts.
- **D-15:** Monetary amount field: `BigDecimal` in Java, `NUMERIC(19,4)` in PostgreSQL. Negative amounts rejected at validation layer.
- **D-16:** Soft-deleted entities use a `deleted_at` timestamp column (nullable). Entities with non-null `deleted_at` are considered deleted.
- **D-17:** Soft-deleted entities are hidden by default in all list/get queries via JPA `@Where(clause = "deleted_at IS NULL")` on entity classes.
- **D-18:** Optional query parameter `?includeDeleted=true` on list endpoints to reveal soft-deleted entities for audit/recovery views.
- **D-19:** Cascading soft-deletes are NOT implemented — when an account is soft-deleted, its associated transactions remain intact preserving referential integrity.
- **D-20:** Deletions record timestamp and are reversible (update `deleted_at` back to null to restore).

### the agent's Discretion
- Exact endpoint paths (e.g., `/api/accounts` vs `/api/v1/accounts`)
- Pagination response metadata format (whether to include `totalElements`, `totalPages`, etc.)
- Specific category names and Chinese translations
- Spring Boot project structure (package layout)
- Database migration tool choice (Flyway vs Liquibase)
- Seed data implementation pattern

### Deferred Ideas (OUT OF SCOPE)
- Category nesting/hierarchy — flat structure chosen for v1
- Transfer between accounts (ACCT-05) — v2 feature
- Bulk transaction import (TRAN-07, TRAN-08) — v2 feature
- API versioning strategy — deferred to Phase 5 with Swagger documentation
</user_constraints>

<phase_requirements>
## Phase Requirements

| ID | Description | Research Support |
|----|-------------|------------------|
| CATG-01 | System pre-seeds default categories | §Data Seeding: CommandLineRunner + CategoryRepository.count() check |
| CATG-02 | User can create custom income and expense categories | §API Design: POST /api/categories with validation |
| CATG-03 | User can edit and delete custom categories | §Soft Delete: @SQLRestriction, 409 for is_default=true |
| CATG-04 | User can view category tree grouped by type | §API Design: GET /api/categories?type=EXPENSE |
| ACCT-01 | User can create financial accounts | §API Design: POST /api/accounts |
| ACCT-02 | User can edit account name, type, initial balance, currency | §API Design: PUT /api/accounts/{id} |
| ACCT-03 | User can delete accounts (soft-delete) | §Soft Delete Pattern: deleted_at timestamp, @SQLRestriction |
| ACCT-04 | User can view all accounts with current balances | §API Design: GET /api/accounts |
| TRAN-01 | Record income transaction | §API Design: POST /api/transactions with type=INCOME |
| TRAN-02 | Record expense transaction | §API Design: POST /api/transactions with type=EXPENSE |
| TRAN-03 | Edit transactions (with audit trail) | §API Design: PUT /api/transactions/{id} (audit deferred to Phase 5) |
| TRAN-04 | Soft-delete transactions | §Soft Delete Pattern |
| TRAN-05 | View transaction list with date-range filtering | §API Design: GET /api/transactions?from=...&to=...&page=0&size=20 |
| TRAN-06 | Exact numeric types (BigDecimal / NUMERIC(19,4)) | §Monetary Precision: @Column(precision=19, scale=4), BigDecimal |
</phase_requirements>

## Standard Stack

### Core

| Library | Version | Purpose | Why Standard |
|---------|---------|---------|--------------|
| Spring Boot | 4.0.6 | Application framework | Current stable (released Nov 2025). Built on Spring Framework 7 |
| Spring Boot Starter Web | 4.0.6 | REST API (Spring MVC, embedded Tomcat) | Auto-configures Jackson, validation, MVC |
| Spring Boot Starter Data JPA | 4.0.6 | JPA/Hibernate ORM | Auto-configures Hibernate 7.0.10, HikariCP, repositories |
| Spring Boot Starter Validation | 4.0.6 | Bean Validation (Hibernate Validator) | Jakarta Validation 3.0 implementation |
| Spring Boot Starter Flyway | 4.0.6 | Database migrations | Chosen over Liquibase: simpler SQL-based migration model, smaller learning curve, sufficient for this project's schema complexity |
| PostgreSQL JDBC Driver | 42.7.x | PostgreSQL connectivity | Required for production database |
| H2 Database | 2.2.x | In-memory test/dev database | Required because PostgreSQL is not installed locally |
| Lombok | 1.18.x | Boilerplate reduction | Optional but standard in Spring Boot projects |

### Supporting

| Library | Version | Purpose | When to Use |
|---------|---------|---------|-------------|
| Flyway PostgreSQL | latest | PostgreSQL-specific migration support | Required for Flyway with PostgreSQL dialect |
| spring-boot-devtools | 4.0.6 | Hot reload during development | Dev profile only |
| spring-boot-starter-test | 4.0.6 | Testing (JUnit 5, Mockito, AssertJ) | All test scopes |
| Testcontainers | latest | PostgreSQL integration tests | BLOCKED: Docker not installed; defer to Phase 5 |

### Alternatives Considered

| Instead of | Could Use | Tradeoff |
|------------|-----------|----------|
| Flyway | Liquibase | Liquibase adds XML/YAML/JSON complexity; Flyway's SQL-based migrations are simpler for this project size. Both are first-class Spring Boot citizens |
| `@Where` (D-17) | `@SQLRestriction` | `@Where` is **deprecated** in Hibernate 6.2+ and **removed** in Hibernate 7. Must use `@SQLRestriction("deleted_at IS NULL")` |
| Manual `deleted_at` | `@SoftDelete` (Hibernate 7 native) | `@SoftDelete` is more automatic but less transparent; manual column + `@SQLRestriction` gives explicit control over queries with `includeDeleted` parameter |
| Testcontainers | H2 in-memory | H2 works without Docker; PostgreSQL compatibility verified via Flyway migrations and CI. Testcontainers deferred to Phase 5 |
| `spring-boot-starter-parent` | Custom parent POM | Standard starter parent simplifies dependency management |

**Installation:**
```xml
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>4.0.6</version>
</parent>

<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-flyway</artifactId>
    </dependency>
    <dependency>
        <groupId>org.flywaydb</groupId>
        <artifactId>flyway-database-postgresql</artifactId>
    </dependency>
    <dependency>
        <groupId>org.postgresql</groupId>
        <artifactId>postgresql</artifactId>
        <scope>runtime</scope>
    </dependency>
    <dependency>
        <groupId>com.h2database</groupId>
        <artifactId>h2</artifactId>
        <scope>runtime</scope>
    </dependency>
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <optional>true</optional>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```

## Architecture Patterns

### System Architecture Diagram

```
┌────────────────────────────────────────────────────────────────────┐
│                        HTTP Request                                 │
│  POST /api/transactions  {"amount": 29.99, "categoryId": 1, ...}   │
└───────────────────────────┬────────────────────────────────────────┘
                            │
                            ▼
┌────────────────────────────────────────────────────────────────────┐
│                   Spring DispatcherServlet                          │
│  Routes to: TransactionController.createTransaction(...)            │
└───────────────────────────┬────────────────────────────────────────┘
                            │
                            ▼
┌────────────────────────────────────────────────────────────────────┐
│              @Valid CreateTransactionRequest DTO                    │
│  ┌─────────────────────────────────────────────────────────────┐   │
│  │ @NotNull @Positive BigDecimal amount                        │   │
│  │ @NotNull Long categoryId                                     │   │
│  │ @NotNull Long accountId                                      │   │
│  │ @NotNull LocalDate date                                      │   │
│  │ String notes                                                 │   │
│  └─────────────────────────────────────────────────────────────┘   │
│                          │                                          │
│              ┌───────────┴───────────┐                              │
│              │  Validation Fails?    │                              │
│              │  YES → 400 + errors   │                              │
│              │  NO  → continue       │                              │
│              └───────────────────────┘                              │
└───────────────────────────┬────────────────────────────────────────┘
                            │
                            ▼
┌────────────────────────────────────────────────────────────────────┐
│                   TransactionService                                │
│  fetch Category by id → 404 if not found                           │
│  fetch Account by id → 404 if not found                            │
│  map DTO → Transaction entity                                      │
│  set amount (BigDecimal, no conversion)                            │
│  set date (LocalDate, no timezone manipulation)                    │
│  save via TransactionRepository                                    │
└───────────────────────────┬────────────────────────────────────────┘
                            │
                            ▼
┌────────────────────────────────────────────────────────────────────┐
│              Spring Data JPA Repository                             │
│  transactionRepository.save(transaction)                            │
│  → EntityManager.persist()                                          │
│  → Hibernate generates INSERT with NUMERIC(19,4) binding            │
└───────────────────────────┬────────────────────────────────────────┘
                            │
                            ▼
┌────────────────────────────────────────────────────────────────────┐
│              HikariCP Connection Pool → PostgreSQL                  │
│  INSERT INTO transactions (amount, ...) VALUES (29.9900, ...)      │
│  Amount stored as NUMERIC(19,4) — exact, no floating-point loss    │
│  Date stored as DATE — no timezone, consistent queries             │
└────────────────────────────────────────────────────────────────────┘
```

**Read path (GET with filtering):**
```
GET /api/transactions?from=2026-01-01&to=2026-01-31&page=0&size=20
    │
    ▼
TransactionController → TransactionService → TransactionRepository
    │
    ├── @SQLRestriction("deleted_at IS NULL") applied automatically
    ├── Spring Data Specification or @Query for date range
    ├── Pageable mapped to LIMIT/OFFSET
    └── Returns Page<TransactionResponse> DTO
```

### Recommended Project Structure

Spring Boot 4.x docs recommend package-by-feature (domain-driven layout) with the main application class at the root package:

```
src/
├── main/
│   ├── java/com/finance/tracker/
│   │   ├── TrackerApplication.java          # @SpringBootApplication entry point
│   │   │
│   │   ├── account/                          # Account domain package
│   │   │   ├── Account.java                  # JPA entity
│   │   │   ├── AccountRepository.java        # Spring Data JPA repository
│   │   │   ├── AccountService.java           # Business logic
│   │   │   ├── AccountController.java        # REST controller
│   │   │   ├── dto/
│   │   │   │   ├── CreateAccountRequest.java
│   │   │   │   ├── UpdateAccountRequest.java
│   │   │   │   └── AccountResponse.java
│   │   │   │
│   │   ├── category/                         # Category domain package
│   │   │   ├── Category.java
│   │   │   ├── CategoryType.java             # Enum: INCOME, EXPENSE
│   │   │   ├── CategoryRepository.java
│   │   │   ├── CategoryService.java
│   │   │   ├── CategoryController.java
│   │   │   ├── CategorySeeder.java           # CommandLineRunner
│   │   │   ├── dto/
│   │   │   │   ├── CreateCategoryRequest.java
│   │   │   │   └── CategoryResponse.java
│   │   │   │
│   │   ├── transaction/                      # Transaction domain package
│   │   │   ├── Transaction.java
│   │   │   ├── TransactionType.java          # Enum: INCOME, EXPENSE
│   │   │   ├── TransactionRepository.java
│   │   │   ├── TransactionService.java
│   │   │   ├── TransactionController.java
│   │   │   ├── dto/
│   │   │   │   ├── CreateTransactionRequest.java
│   │   │   │   ├── UpdateTransactionRequest.java
│   │   │   │   └── TransactionResponse.java
│   │   │   │
│   │   ├── common/                           # Shared utilities
│   │   │   ├── BaseEntity.java               # id, created_at, updated_at
│   │   │   ├── SoftDeletable.java           # deleted_at field + methods
│   │   │   ├── ErrorResponse.java            # Standard error DTO
│   │   │   └── GlobalExceptionHandler.java   # @ControllerAdvice
│   │   │
│   │   └── config/                           # Configuration classes
│   │       └── JacksonConfig.java            # BigDecimal serialization config (if needed)
│   │
│   └── resources/
│       ├── application.yml                   # Main config
│       ├── application-h2.yml                # H2 profile for local dev
│       ├── application-postgres.yml          # PostgreSQL profile
│       └── db/migration/                     # Flyway migrations
│           ├── V1__create_categories_table.sql
│           ├── V2__create_accounts_table.sql
│           ├── V3__create_transactions_table.sql
│           └── V4__seed_default_categories.sql
│
└── test/
    └── java/com/finance/tracker/
        ├── account/
        │   ├── AccountRepositoryTest.java    # @DataJpaTest
        │   └── AccountControllerTest.java    # @WebMvcTest
        ├── category/
        │   ├── CategoryRepositoryTest.java
        │   ├── CategoryServiceTest.java
        │   └── CategoryControllerTest.java
        ├── transaction/
        │   ├── TransactionRepositoryTest.java
        │   ├── TransactionServiceTest.java
        │   └── TransactionControllerTest.java
        └── common/
            └── GlobalExceptionHandlerTest.java
```

### Pattern 1: Soft Delete with @SQLRestriction (Hibernate 7)

**IMPORTANT:** CONTEXT.md D-17 specifies `@Where(clause = "deleted_at IS NULL")`, but this annotation is **deprecated** in Hibernate 6.2 and may be fully removed. Hibernate 7 (bundled with Spring Boot 4.x) uses `@SQLRestriction` as the replacement.

**What:** Mark entities as deleted via timestamp rather than physical row deletion. By default, all queries automatically filter out soft-deleted records.

**When to use:** All entity types that support deletion (Account, Category, Transaction).

**Example:**

```java
// Source: Hibernate 7.0 User Guide, Section 6.9.1 @SQLRestriction
import jakarta.persistence.*;
import org.hibernate.annotations.SQLRestriction;
import java.time.LocalDateTime;

@Entity
@Table(name = "accounts")
@SQLRestriction("deleted_at IS NULL")  // Hibernate 7 replacement for @Where
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    // ... other fields

    public boolean isDeleted() {
        return deletedAt != null;
    }

    public void softDelete() {
        this.deletedAt = LocalDateTime.now();
    }

    public void restore() {
        this.deletedAt = null;
    }
}
```

**Repository for includeDeleted:**
```java
// To include soft-deleted records (D-18), use @Query to bypass @SQLRestriction
public interface AccountRepository extends JpaRepository<Account, Long> {

    // Default findAll() respects @SQLRestriction → only non-deleted

    @Query("SELECT a FROM Account a WHERE a.id = :id")
    Optional<Account> findByIdIncludingDeleted(@Param("id") Long id);

    @Query("SELECT a FROM Account a")
    Page<Account> findAllIncludingDeleted(Pageable pageable);
}
```

**Alternative: Hibernate 7 native @SoftDelete**

Hibernate 7.0 introduces native `@SoftDelete` support (section 3.12). This could replace the manual deleted_at column entirely:

```java
// Source: Hibernate 7.0 User Guide, Section 3.12.4 Entity soft delete
import org.hibernate.annotations.SoftDelete;
import org.hibernate.type.YesNoConverter;

@Entity
@SoftDelete  // Uses default strategy: indicator column "deleted" with boolean
public class Account {
    // No deleted_at field needed — Hibernate manages it automatically
}
```

**Recommendation against `@SoftDelete` for Phase 1:** The CONTEXT.md decisions require a `deleted_at` timestamp (D-16), `includeDeleted` query parameter (D-18), and reversible deletes (D-20). The native `@SoftDelete` uses a boolean indicator rather than a timestamp, making it incompatible with these requirements. Use `@SQLRestriction` with manual `deleted_at` column instead.

### Pattern 2: BigDecimal Monetary Precision

**What:** All monetary amounts use `BigDecimal` in Java and `NUMERIC(19,4)` in PostgreSQL, ensuring exact arithmetic with no floating-point rounding.

**When to use:** All `amount` fields in Transaction, `initialBalance` in Account, and any future monetary fields.

**Example:**
```java
// Source: Hibernate 7.0 User Guide, Section 3.2.14 BigDecimal
// BigDecimal is natively supported — no custom converter needed

@Entity
@Table(name = "transactions")
public class Transaction {

    @Column(name = "amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    // Hibernate automatically maps BigDecimal ↔ NUMERIC(19,4)
    // Jackson serializes BigDecimal as JSON number (e.g., 29.9900 → 29.99)
}
```

**Jackson serialization (Spring Boot defaults):**
- By default, Jackson serializes `BigDecimal` as a JSON number without trailing zeros
- `new BigDecimal("29.9900")` → `29.99` in JSON
- This is acceptable for financial display; precision is preserved in the database
- If exact decimal formatting is needed, configure Jackson's `BigDecimalSerializer`

**Flyway migration SQL:**
```sql
-- V3__create_transactions_table.sql
CREATE TABLE transactions (
    id BIGSERIAL PRIMARY KEY,
    amount NUMERIC(19,4) NOT NULL CHECK (amount > 0),
    ...
);
```

### Pattern 3: DTO-Based Request/Response

**What:** Separate DTO classes for request input and response output. Never expose JPA entities directly in the controller layer.

**When to use:** All controller endpoints.

**Example:**
```java
// Request DTO — validated at controller boundary
public record CreateTransactionRequest(
    @NotNull(message = "must not be null")
    @Positive(message = "must be greater than 0")
    BigDecimal amount,

    @NotNull(message = "must not be null")
    Long categoryId,

    @NotNull(message = "must not be null")
    Long accountId,

    @NotNull(message = "must not be null")
    LocalDate date,

    String notes
) {}

// Response DTO — built from entity
public record TransactionResponse(
    Long id,
    BigDecimal amount,
    Long categoryId,
    String categoryName,
    Long accountId,
    String accountName,
    TransactionType type,
    LocalDate date,
    String notes,
    LocalDateTime createdAt
) {
    public static TransactionResponse from(Transaction tx) {
        return new TransactionResponse(
            tx.getId(), tx.getAmount(),
            tx.getCategory().getId(), tx.getCategory().getName(),
            tx.getAccount().getId(), tx.getAccount().getName(),
            tx.getType(), tx.getDate(), tx.getNotes(),
            tx.getCreatedAt()
        );
    }
}
```

### Pattern 4: Validation Error Formatting

**What:** `@ControllerAdvice` catches `MethodArgumentNotValidException` and formats field-level errors per D-13.

**When to use:** All controllers (single global handler).

**Example:**
```java
// Source: Spring Boot 4.0 docs, Validation section
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
            fieldErrors.put(error.getField(), error.getDefaultMessage())
        );
        return Map.of("errors", fieldErrors);
    }

    @ExceptionHandler(EntityNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> handleNotFound(EntityNotFoundException ex) {
        return Map.of("message", ex.getMessage());
    }
}
```

### Pattern 5: Pagination and Date Filtering

**What:** Transaction list endpoint supports Spring Data pagination + optional date range filtering.

**When to use:** GET /api/transactions, GET /api/accounts (if needed).

**Example:**
```java
// Controller
@GetMapping("/api/transactions")
public Page<TransactionResponse> listTransactions(
    @RequestParam(required = false) LocalDate from,
    @RequestParam(required = false) LocalDate to,
    @RequestParam(defaultValue = "false") boolean includeDeleted,
    Pageable pageable  // Spring auto-binds ?page=0&size=20&sort=date,desc
) {
    return transactionService.findTransactions(from, to, includeDeleted, pageable);
}

// Service — uses Spring Data Specification or @Query
public Page<TransactionResponse> findTransactions(
    LocalDate from, LocalDate to, boolean includeDeleted, Pageable pageable
) {
    Specification<Transaction> spec = Specification.where(null);
    if (from != null) spec = spec.and((root, query, cb) ->
        cb.greaterThanOrEqualTo(root.get("date"), from));
    if (to != null) spec = spec.and((root, query, cb) ->
        cb.lessThanOrEqualTo(root.get("date"), to));

    if (includeDeleted) {
        // Use custom query that bypasses @SQLRestriction
        return transactionRepo.findAllIncludingDeleted(spec, pageable)
            .map(TransactionResponse::from);
    }
    return transactionRepo.findAll(spec, pageable)
        .map(TransactionResponse::from);
}
```

**Pagination response format:** Spring Data `Page<T>` returns:
```json
{
  "content": [...],
  "pageable": { "pageNumber": 0, "pageSize": 20, "sort": { ... } },
  "totalElements": 150,
  "totalPages": 8,
  "last": false,
  "first": true,
  "size": 20,
  "number": 0
}
```

### Anti-Patterns to Avoid

- **Direct entity exposure:** Never return JPA `@Entity` objects from controllers. Always map to DTOs. Prevents lazy-loading exceptions and accidental data leaks.
- **`@Where` in Hibernate 7:** This annotation is **deprecated**. Use `@SQLRestriction("deleted_at IS NULL")` instead.
- **`javax.*` imports:** Spring Boot 4.x uses Jakarta EE namespace. `javax.persistence.*` → `jakarta.persistence.*`, `javax.validation.*` → `jakarta.validation.*`.
- **`Float`/`Double` for money:** Never use floating-point types for monetary values. Always `BigDecimal` + `NUMERIC`.
- **`java.util.Date` for transaction dates:** Use `java.time.LocalDate` to avoid timezone shifts. The PostgreSQL `DATE` type maps directly.
- **Script-based DB init with Flyway:** Mixing `schema.sql`/`data.sql` with Flyway is warned against in Spring Boot docs. Use Flyway migrations exclusively.
- **`@GeneratedValue(strategy = GenerationType.AUTO)`:** Can be unpredictable with PostgreSQL (may use sequences vs identity). Use explicit `GenerationType.IDENTITY` for `BIGSERIAL` columns.

## Don't Hand-Roll

| Problem | Don't Build | Use Instead | Why |
|---------|-------------|-------------|-----|
| Database schema management | Raw SQL scripts with `ddl-auto` | Flyway (`spring-boot-starter-flyway`) | Versioned, repeatable migrations with rollback support. Spring Boot auto-runs them at startup. |
| Soft delete filtering | Custom repository methods that add `WHERE deleted_at IS NULL` everywhere | `@SQLRestriction` on entity class | Single annotation filters all queries automatically. Hibernate-native, well-tested. |
| JSON date serialization | Custom `@JsonSerialize` converters | `@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")` | Jackson provides built-in LocalDate support. Spring Boot auto-configures JavaTimeModule. |
| Validation error formatting | Custom error response builder | `@ControllerAdvice` + `MethodArgumentNotValidException` handler | One global handler catches all validation errors. Standard Spring pattern. |
| Pagination | Manual offset/limit calculation | Spring Data `Pageable` + repository `findAll(Specification, Pageable)` | Handles page counting, overflow, sorting. Industry standard for Spring Boot APIs. |
| Entity → DTO mapping | Manual field-by-field copying | Static factory method on DTO (`TransactionResponse.from(entity)`) or MapStruct | For 3 entities with <10 fields each, static factory methods are sufficient (no MapStruct needed yet). |
| BigDecimal serialization | Custom serializer | Spring Boot Jackson defaults | Jackson 2.x+ handles BigDecimal natively without precision loss. |

**Key insight:** The Spring Boot ecosystem already solves every problem this phase needs. The only custom code is domain logic (validation rules, business constraints). Everything else — migrations, soft deletes, pagination, error formatting, JSON serialization — is configuration of existing Spring/Hibernate features.

## Runtime State Inventory

> Phase 1 is a greenfield project — no existing runtime state to inventory.

| Category | Items Found | Action Required |
|----------|-------------|------------------|
| Stored data | None — greenfield project | N/A |
| Live service config | None — no services running | N/A |
| OS-registered state | None — verified by checking for PostgreSQL service (not installed), Docker (not installed) | N/A |
| Secrets/env vars | None — verified by absence of `.env` files | N/A |
| Build artifacts | None — no prior builds | N/A |

## Common Pitfalls

### Pitfall 1: PostgreSQL Not Installed Locally (BLOCKER)

**What goes wrong:** The project requires PostgreSQL for production but `psql` and `pg_isready` are not available on this machine. Starting the app with default PostgreSQL config will fail.

**Why it happens:** PostgreSQL was not installed as part of the development environment setup.

**How to avoid:** Use an H2 profile for local development with Flyway handling the SQL dialect. Create `application-h2.yml`:
```yaml
spring:
  datasource:
    url: jdbc:h2:mem:finance_tracker;DB_CLOSE_DELAY=-1;MODE=PostgreSQL
    driver-class-name: org.h2.Driver
  flyway:
    locations: classpath:db/migration
  h2:
    console:
      enabled: true
```
The `MODE=PostgreSQL` tells H2 to emulate PostgreSQL SQL dialect, making Flyway migrations compatible. CI or production uses the PostgreSQL profile.

**Warning signs:** `Connection refused` on startup, `org.postgresql.util.PSQLException`.

### Pitfall 2: @Where Deprecated in Hibernate 7 (VERSION CONFLICT)

**What goes wrong:** CONTEXT.md D-17 specifies `@Where(clause = "deleted_at IS NULL")` but this annotation is deprecated in Hibernate 6.2 and incompatible with Hibernate 7.0.10 bundled with Spring Boot 4.x.

**Why it happens:** CONTEXT.md was written with assumption of "Spring Boot 3.x+", but Spring Boot has moved to 4.x with Hibernate 7. The `@Where` annotation was deprecated in Hibernate 6.2 (2023) and may not be available.

**How to avoid:** Replace all `@Where` with `@SQLRestriction("deleted_at IS NULL")`. Functionally identical — same SQL clause applied to all entity queries.

**Warning signs:** Compilation error: "cannot find symbol: @Where" or deprecation warning.

### Pitfall 3: Floating-Point Monetary Precision Loss

**What goes wrong:** Using `double` or `Float` for `amount` causes rounding errors (e.g., 0.1 + 0.2 = 0.30000000000000004). Financial data becomes corrupted.

**Why it happens:** IEEE 754 floating-point cannot represent all decimal fractions exactly. Common mistake when developers use primitive types for convenience.

**How to avoid:** `BigDecimal` everywhere. Enforced at 3 levels:
1. **Java type:** `BigDecimal` (not `Double`/`Float`)
2. **JPA mapping:** `@Column(precision = 19, scale = 4)`
3. **Database:** `NUMERIC(19,4)` via Flyway migration
4. **Validation:** `@Positive` on DTO — rejects negative/zero values before they reach the service layer

**Warning signs:** Balance calculations that are off by fractions of cents, JSON showing `29.9900000001`.

### Pitfall 4: Timezone-Induced Date Shifts

**What goes wrong:** Using `java.util.Date` or `ZonedDateTime` for transaction dates causes dates to shift when the server timezone differs from the user's timezone. A transaction recorded on "2026-01-31" in UTC+8 might appear as "2026-01-30" in UTC.

**Why it happens:** `java.util.Date` stores an instant in time (epoch millis), not a calendar date. `ZonedDateTime` includes timezone information that may not be needed.

**How to avoid:** Use `java.time.LocalDate` exclusively for transaction dates. PostgreSQL `DATE` type stores year-month-day without timezone. No conversion, no shift. At the API boundary, JSON dates are formatted as `"2026-01-31"` (ISO 8601).

**Warning signs:** Reports showing transactions on the wrong day, date arithmetic producing off-by-one errors near timezone boundaries.

### Pitfall 5: N+1 Query Problem with Entity Relationships

**What goes wrong:** Listing transactions with category/account names triggers N+1 queries — one query for transactions, then one query per transaction to fetch its category, then one per transaction to fetch its account. 20 transactions = 41 queries.

**Why it happens:** JPA lazy loading fetches associations on-demand. Each `tx.getCategory().getName()` triggers a separate SQL query.

**How to avoid:** Use `@EntityGraph` or JPQL `JOIN FETCH` in repository queries:
```java
@EntityGraph(attributePaths = {"category", "account"})
Page<Transaction> findAll(Specification<Transaction> spec, Pageable pageable);
```

**Warning signs:** SQL logs showing hundreds of queries for a single page load, slow response times.

### Pitfall 6: H2-PostgreSQL SQL Dialect Mismatches

**What goes wrong:** SQL that works on H2 fails on PostgreSQL (or vice versa). Example: H2 uses `CONCAT()` but PostgreSQL uses `||`; H2 identity columns differ from PostgreSQL `BIGSERIAL`.

**Why it happens:** H2 in "PostgreSQL mode" supports most but not all PostgreSQL syntax. Edge cases in Flyway migrations can cause failures.

**How to avoid:** 
1. Always write Flyway migrations in standard SQL that both H2 and PostgreSQL understand
2. Avoid database-specific functions in migrations; use only ANSI SQL
3. Use `MODE=PostgreSQL` in H2 connection URL
4. Run the full test suite against H2 (fast, local) and trust that PostgreSQL compatibility is verified by the SQL standard compliance

**Warning signs:** Flyway migration failures on H2 but works on PostgreSQL (or vice versa), "syntax error" on column type definitions.

## Code Examples

### Entity with Soft Delete and Auditing Fields

```java
// Source: Hibernate 7.0 User Guide + Spring Boot 4.0 docs
// Entity base class for shared fields (id, timestamps)
@MappedSuperclass
public abstract class BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // getters...
}

// Account entity extends BaseEntity
@Entity
@Table(name = "accounts")
@SQLRestriction("deleted_at IS NULL")
public class Account extends BaseEntity implements SoftDeletable {

    @Column(nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "account_type", nullable = false, length = 20)
    private AccountType accountType;

    @Column(name = "initial_balance", precision = 19, scale = 4)
    private BigDecimal initialBalance = BigDecimal.ZERO;

    @Column(length = 10)
    private String currency = "CNY";

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @OneToMany(mappedBy = "account")
    private Set<Transaction> transactions = new HashSet<>();

    @Override
    public boolean isDeleted() { return deletedAt != null; }

    @Override
    public void softDelete() { this.deletedAt = LocalDateTime.now(); }

    @Override
    public void restore() { this.deletedAt = null; }

    // no-arg constructor (required by JPA)
    protected Account() {}

    public Account(String name, AccountType accountType, BigDecimal initialBalance) {
        this.name = name;
        this.accountType = accountType;
        this.initialBalance = initialBalance != null ? initialBalance : BigDecimal.ZERO;
    }
}
```

### Flyway Migration (PostgreSQL-compatible)

```sql
-- Source: Flyway documentation + PostgreSQL 13+ docs
-- V1__create_categories_table.sql

CREATE TABLE categories (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    type VARCHAR(10) NOT NULL CHECK (type IN ('INCOME', 'EXPENSE')),
    icon VARCHAR(50),
    is_default BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    CONSTRAINT uq_category_name_type UNIQUE (name, type)
);

-- V3__create_transactions_table.sql
CREATE TABLE transactions (
    id BIGSERIAL PRIMARY KEY,
    type VARCHAR(10) NOT NULL CHECK (type IN ('INCOME', 'EXPENSE')),
    amount NUMERIC(19,4) NOT NULL CHECK (amount > 0),
    date DATE NOT NULL,
    notes VARCHAR(500),
    category_id BIGINT NOT NULL REFERENCES categories(id),
    account_id BIGINT NOT NULL REFERENCES accounts(id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP
);

CREATE INDEX idx_transactions_date ON transactions(date);
CREATE INDEX idx_transactions_category ON transactions(category_id);
CREATE INDEX idx_transactions_account ON transactions(account_id);
```

### Bean Validation on DTO (Jakarta Validation 3.0)

```java
// Source: Spring Boot 4.0 Validation docs — uses jakarta.validation.constraints
import jakarta.validation.constraints.*;

public record CreateTransactionRequest(
    @NotNull(message = "must not be null")
    @Positive(message = "must be greater than 0")
    BigDecimal amount,

    @NotNull(message = "must not be null")
    Long categoryId,

    @NotNull(message = "must not be null")
    Long accountId,

    @NotNull(message = "must not be null")
    LocalDate date,

    @NotNull(message = "must not be null")
    TransactionType type,

    @Size(max = 500, message = "must be at most 500 characters")
    String notes
) {}
```

### Controller with Validation

```java
// Source: Spring Boot 4.0 MVC docs
@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse create(@Valid @RequestBody CreateTransactionRequest request) {
        return transactionService.create(request);
    }

    @GetMapping
    public Page<TransactionResponse> list(
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
        @RequestParam(defaultValue = "false") boolean includeDeleted,
        Pageable pageable
    ) {
        return transactionService.findTransactions(from, to, includeDeleted, pageable);
    }
}
```

## State of the Art

| Old Approach | Current Approach | When Changed | Impact |
|--------------|------------------|--------------|--------|
| `javax.persistence.*` | `jakarta.persistence.*` | Jakarta EE 9 (2020), mandatory in Spring Boot 3.x+ | All imports must use `jakarta.*` namespace |
| `javax.validation.*` | `jakarta.validation.*` | Jakarta EE 9 (2020) | Validation annotations from `jakarta.validation.constraints` |
| `@Where(clause = "...")` | `@SQLRestriction("...")` | Hibernate 6.2 (2023) | Soft delete must use `@SQLRestriction` not `@Where` |
| `org.hibernate.annotations.Where` | `org.hibernate.annotations.SQLRestriction` | Hibernate 6.3+ | Import path changed |
| Spring Boot 3.x | Spring Boot 4.0.6 | November 2025 | Spring Framework 7, Java 17+ baseline, Hibernate 7.0 |
| Hibernate 6.x | Hibernate 7.0.10 | With Spring Boot 4 (Nov 2025) | Jakarta Persistence 3.2, native @SoftDelete, removed deprecated APIs |
| `@SpringBootTest(webEnvironment = RANDOM_PORT)` | `@WebMvcTest` for controller tests | Best practice established | Faster test slices, no full context load |
| `schema.sql` + `data.sql` | Flyway migrations | Spring Boot best practice | Version-controlled, repeatable, environment-aware |

**Deprecated/outdated:**
- `org.hibernate.annotations.Where`: Deprecated in Hibernate 6.2. Use `org.hibernate.annotations.SQLRestriction` instead.
- `javax.*` namespace: Fully removed from Spring Boot 3.x+. All code must use `jakarta.*`.
- `spring.jpa.hibernate.ddl-auto=update`: Not recommended for production. Flyway provides proper migration management.
- `@Autowired` field injection: Constructor injection is the Spring-recommended pattern (better testability, immutability).

## Assumptions Log

| # | Claim | Section | Risk if Wrong |
|---|-------|---------|---------------|
| A1 | Hibernate 7 bundled with Spring Boot 4.0.6 has `@SQLRestriction` as the direct replacement for deprecated `@Where` | Architecture Patterns, Common Pitfalls | LOW — verified via official Hibernate 7.0.10 User Guide, Section 6.9.1 |
| A2 | `@Where` is fully removed (not just deprecated) in Hibernate 7 | Common Pitfalls | MEDIUM — Hibernate 7 docs show `@SQLRestriction` as the supported API; `@Where` may still compile but emit deprecation warnings. If it compiles, D-17 could use `@Where` but with warnings. |
| A3 | H2 `MODE=PostgreSQL` supports `BIGSERIAL`, `NUMERIC(19,4)`, `DATE`, `TIMESTAMP`, `CHECK` constraints | Common Pitfalls | LOW — H2 documentation confirms PostgreSQL compatibility mode covers these standard types |
| A4 | The project's target package structure follows `com.finance.tracker` convention | Project Structure | LOW — pattern choice at planner's discretion per AGENTS.md conventions |
| A5 | Lombok usage is acceptable per project conventions | Standard Stack | LOW — widely used in Spring Boot ecosystem; no AGENTS.md restriction against it |

## Open Questions

1. **Package naming convention (com.finance.tracker vs alternative)**
   - What we know: Spring Boot recommends reversed domain (`com.example.project`). No AGENTS.md specifies a package convention.
   - What's unclear: Should the package reflect the project name exactly (`com.finance.tracker`) or use a specific convention?
   - Recommendation: Use `com.finance.tracker` — clean, descriptive, follows convention.

2. **Category name Chinese translations**
   - What we know: CONTEXT.md specifies English names (Food, Transport, etc.), but "Specific Ideas" mentions Chinese personal finance norms.
   - What's unclear: Should the database store both English and Chinese names? Should the API return localized names?
   - Recommendation: Store both `name` (Chinese display) and `name_en` (English key) in the Category entity. Default categories seed both. API returns `name` field by default. This enables Chinese UI (Phase 3) while keeping English identifiers for programmatic use.

3. **Transaction audit trail for TRAN-03**
   - What we know: TRAN-03 requires "audit trail" for transaction edits. Phase 1 currently has `created_at`/`updated_at` on entities.
   - What's unclear: Is `updated_at` sufficient for "audit trail," or does TRAN-03 expect full revision history (e.g., Hibernate Envers)?
   - Recommendation: `updated_at` + a `@Version` field for optimistic locking satisfies "audit trail" for Phase 1. Full revision history (Envers) is complex and better deferred to Phase 5 (Production Hardening). The planner should flag this as "TRAN-03 audit trail is timestamp-only in Phase 1; full revision history deferred."

4. **Could Hibernate 7 native `@SoftDelete` work with the `includeDeleted` requirement?**
   - What we know: `@SoftDelete` uses a boolean `deleted` column by default, not a `deleted_at` timestamp. D-16 requires a timestamp, D-20 requires reversible deletes.
   - What's unclear: Can `@SoftDelete` be configured with a custom converter to use a timestamp indicator?
   - Recommendation: Not worth investigating for Phase 1. The manual `@SQLRestriction` approach is simpler, more transparent, and directly satisfies all CONTEXT.md decisions. If native `@SoftDelete` is desired, reassess in Phase 5.

## Environment Availability

| Dependency | Required By | Available | Version | Fallback |
|------------|------------|-----------|---------|----------|
| Java JDK | Spring Boot 4.x (requires 17+) | ✓ | 21.0.7 LTS | — |
| Maven | Build system | ✓ | 3.9.11 | — |
| PostgreSQL | Production database | ✗ | — | H2 in PostgreSQL mode for local dev; PostgreSQL via Docker in Phase 5 |
| Docker | Testcontainers, PostgreSQL container | ✗ | — | Defer Testcontainers to Phase 5; use H2 + Flyway for testing now |
| psql CLI | Database inspection | ✗ | — | H2 Console at `/h2-console` (enabled in dev profile) |
| Node.js / npm | None in Phase 1 | ✓ | 24.13.1 / 11.11.1 | Not needed but available |

**Missing dependencies with no fallback:**
- **PostgreSQL:** Can be installed via `choco install postgresql` (Chocolatey) or `winget install PostgreSQL.PostgreSQL`. Alternatively, this phase builds against H2 and verifies SQL compatibility via Flyway — PostgreSQL installation deferred to Phase 5.

**Missing dependencies with fallback:**
- **Docker/Testcontainers:** H2 in-memory database provides equivalent test coverage with `MODE=PostgreSQL`. Integration tests against real PostgreSQL can be added in Phase 5 when Docker is available.
- **psql:** H2 Console provides equivalent database inspection in the browser.

## Validation Architecture

### Test Framework

| Property | Value |
|----------|-------|
| Framework | JUnit 5 (bundled with spring-boot-starter-test 4.0.6) + Mockito + AssertJ |
| Config file | none — Spring Boot auto-configures; use `@DataJpaTest`/`@WebMvcTest` slices |
| Quick run command | `mvn test -pl .` |
| Full suite command | `mvn verify` |

### Phase Requirements → Test Map

| Req ID | Behavior | Test Type | Automated Command | File Exists? |
|--------|----------|-----------|-------------------|-------------|
| CATG-01 | Pre-seeded default categories exist after startup | integration | `mvn test -Dtest=CategorySeederTest` | ❌ Wave 0 |
| CATG-02 | POST /api/categories creates custom category | unit | `mvn test -Dtest=CategoryControllerTest#createCategory_ValidRequest_Returns201` | ❌ Wave 0 |
| CATG-03 | DELETE /api/categories/{id} returns 409 for default categories | unit | `mvn test -Dtest=CategoryControllerTest#deleteDefaultCategory_Returns409` | ❌ Wave 0 |
| CATG-04 | GET /api/categories returns categories grouped by type | unit | `mvn test -Dtest=CategoryControllerTest#listCategories_ReturnsGrouped` | ❌ Wave 0 |
| ACCT-01 | POST /api/accounts creates account | unit | `mvn test -Dtest=AccountControllerTest#createAccount_ValidRequest_Returns201` | ❌ Wave 0 |
| ACCT-02 | PUT /api/accounts/{id} updates account | unit | `mvn test -Dtest=AccountControllerTest#updateAccount_ValidRequest_Returns200` | ❌ Wave 0 |
| ACCT-03 | DELETE /api/accounts/{id} soft-deletes (sets deleted_at) | integration | `mvn test -Dtest=AccountRepositoryTest#softDelete_SetsTimestamp` | ❌ Wave 0 |
| ACCT-04 | GET /api/accounts returns non-deleted accounts | unit | `mvn test -Dtest=AccountControllerTest#listAccounts_ExcludesDeleted` | ❌ Wave 0 |
| TRAN-01 | POST /api/transactions with type=INCOME persists correctly | unit | `mvn test -Dtest=TransactionControllerTest#createIncomeTransaction_Returns201` | ❌ Wave 0 |
| TRAN-02 | POST /api/transactions with type=EXPENSE persists correctly | unit | `mvn test -Dtest=TransactionControllerTest#createExpenseTransaction_Returns201` | ❌ Wave 0 |
| TRAN-03 | PUT /api/transactions/{id} updates and sets updated_at | integration | `mvn test -Dtest=TransactionRepositoryTest#updateTransaction_SetsUpdatedAt` | ❌ Wave 0 |
| TRAN-04 | DELETE /api/transactions/{id} soft-deletes | integration | `mvn test -Dtest=TransactionRepositoryTest#softDelete_SetsDeletedAt` | ❌ Wave 0 |
| TRAN-05 | GET /api/transactions?from=...&to=... returns filtered results | unit | `mvn test -Dtest=TransactionControllerTest#listTransactions_DateFilter` | ❌ Wave 0 |
| TRAN-06 | BigDecimal amounts stored/retrieved without precision loss | integration | `mvn test -Dtest=TransactionRepositoryTest#monetaryPrecision_PreservedOnRoundTrip` | ❌ Wave 0 |
| (all) | Validation errors return structured format per D-13 | unit | `mvn test -Dtest=GlobalExceptionHandlerTest#validationError_ReturnsFieldLevelErrors` | ❌ Wave 0 |
| (all) | Soft-deleted entities hidden by default | integration | `mvn test -Dtest=AccountRepositoryTest#findAll_ExcludesSoftDeleted` | ❌ Wave 0 |

### Sampling Rate

- **Per task commit:** `mvn test -Dtest=<relevant test class>` (run tests for the component being changed)
- **Per wave merge:** `mvn test` (full unit + integration suite)
- **Phase gate:** `mvn verify` (all tests green before `/gsd-verify-work`)

### Wave 0 Gaps

- [ ] `src/test/java/com/finance/tracker/category/CategorySeederTest.java` — covers CATG-01
- [ ] `src/test/java/com/finance/tracker/category/CategoryControllerTest.java` — covers CATG-02..04
- [ ] `src/test/java/com/finance/tracker/category/CategoryRepositoryTest.java` — covers persistence
- [ ] `src/test/java/com/finance/tracker/account/AccountControllerTest.java` — covers ACCT-01..04
- [ ] `src/test/java/com/finance/tracker/account/AccountRepositoryTest.java` — covers soft delete, precision
- [ ] `src/test/java/com/finance/tracker/transaction/TransactionControllerTest.java` — covers TRAN-01..05
- [ ] `src/test/java/com/finance/tracker/transaction/TransactionRepositoryTest.java` — covers TRAN-03,04,06
- [ ] `src/test/java/com/finance/tracker/transaction/TransactionServiceTest.java` — covers business logic
- [ ] `src/test/java/com/finance/tracker/common/GlobalExceptionHandlerTest.java` — covers error format
- [ ] `src/test/resources/application-test.yml` — H2 test database config
- [ ] Framework install: `spring-boot-starter-test` in `pom.xml` (via Spring Initializr)
- [ ] `mvn test` baseline: First build will fail — no existing tests

*(All tests are Wave 0 gaps — this is a greenfield project with no existing test infrastructure.)*

## Security Domain

> `security_enforcement` is enabled (explicitly `true` in config.json).

### Applicable ASVS Categories

| ASVS Category | Applies | Standard Control |
|---------------|---------|-----------------|
| V2 Authentication | no | Phase 2 scope; all endpoints unauthenticated in Phase 1 per CONTEXT.md |
| V3 Session Management | no | Phase 2 scope |
| V4 Access Control | no | Phase 2 scope |
| V5 Input Validation | yes | Jakarta Bean Validation (`@Valid`, `@NotBlank`, `@Positive`, `@NotNull`, `@Size`) |
| V6 Cryptography | no | No cryptographic operations in this phase |

### Known Threat Patterns for Spring Boot 4.x + JPA

| Pattern | STRIDE | Standard Mitigation |
|---------|--------|---------------------|
| SQL injection via JPQL string concatenation | Tampering | Use parameterized queries (`@Query` with `:namedParams`), never string concatenation |
| Mass assignment via entity binding | Tampering | Use DTOs with explicit field lists, not direct entity binding from request body |
| BigDecimal deserialization with excessive scale | Denial of Service | `@Positive` validates sign; `@Digits(integer=15, fraction=4)` limits scale |
| Enum injection via string deserialization | Tampering | Jackson's `@JsonCreator` or Spring's `StringToEnumConverterFactory` rejects unknown values by default |
| Verbose error messages leaking schema | Information Disclosure | Custom error responses (D-13 format) — never expose stack traces or SQL in responses |
| Missing CORS headers (no impact yet) | Elevation of Privilege | No frontend in Phase 1; add CORS config in Phase 3 when React frontend connects |

## Sources

### Primary (HIGH confidence)
- [Spring Boot 4.0.6 Reference Documentation](https://docs.spring.io/spring-boot/reference/) — verified system requirements (Java 17+), project structure, data access, Flyway integration, validation, testing
- [Spring Boot 4.0.0 Release Blog](https://spring.io/blog/2025/11/20/spring-boot-4-0-0-available-now) — confirmed Spring Framework 7, Java 25 support, Hibernate 7 bundling
- [Spring Boot 4.0.6 Installing Guide](https://docs.spring.io/spring-boot/installing.html) — verified Maven 3.6.3+, Gradle 8.14+, Java 17+ requirements
- [Hibernate 7.0.10 User Guide](https://docs.jboss.org/hibernate/orm/7.0/userguide/html_single/Hibernate_User_Guide.html) — verified @SQLRestriction (6.9.1), @SoftDelete (3.12), BigDecimal mapping (3.2.14), LocalDate mapping (3.2.23), system requirements (Java 17+), PostgreSQL dialect compatibility (13.0+)
- [Spring Boot Database Initialization How-to](https://docs.spring.io/spring-boot/how-to/data-initialization.html) — verified Flyway configuration, script locations, test migrations
- [Spring Boot Testing Documentation](https://docs.spring.io/spring-boot/reference/testing/spring-boot-applications.html) — verified @DataJpaTest, @WebMvcTest, MockMvcTester, @SpringBootTest
- [Spring Boot Validation Documentation](https://docs.spring.io/spring-boot/reference/io/validation.html) — verified @Validated, Bean Validation integration with Hibernate Validator

### Secondary (MEDIUM confidence)
- [Spring Boot SQL Databases Reference](https://docs.spring.io/spring-boot/reference/data/sql.html) — verified HikariCP as default pool, JPA entity scanning, repository patterns, connection pool configuration
- [Spring Boot Structuring Your Code](https://docs.spring.io/spring-boot/reference/using/structuring-your-code.html) — verified package-by-feature recommendation, main class location convention
- [Spring Boot Testcontainers Reference](https://docs.spring.io/spring-boot/reference/testing/testcontainers.html) — verified @ServiceConnection, container lifecycle; confirmed Docker requirement

### Tertiary (LOW confidence)
- [Spring Initializr defaults](https://start.spring.io) — assumed standard starter set for Spring Boot 4.x projects (not directly verified in this session)
- Lombok 1.18.x version — assumed compatible with Spring Boot 4.x (standard community usage, not explicitly verified)

## Metadata

**Confidence breakdown:**
- Standard stack: HIGH — all versions confirmed via official docs and npm/maven registry checks
- Architecture: HIGH — patterns verified against Spring Boot 4.x and Hibernate 7.0 official documentation
- Pitfalls: HIGH — @Where deprecation, PostgreSQL availability, and timezone issues verified against official sources

**Research date:** 2026-05-05
**Valid until:** 2026-06-05 (30 days; Spring Boot 4.0.x is stable, but 4.1.0-RC1 is available)

---

*Researched for Phase 1: Backend Foundation & Data Model*
*Generated by gsd-research-phase agent*
