# Architecture Research

**Domain:** Personal Finance Tracker (Full-Stack Web Application)
**Researched:** 2026-05-05
**Confidence:** HIGH

## Standard Architecture

Personal finance trackers follow the standard **full-stack web application architecture**: a single-page application (SPA) frontend communicating with a REST API backend over HTTP/JSON, backed by a relational database. For a single-user portfolio project, this is deployed as a **monolith** — one Spring Boot JAR serving both API and static frontend assets, containerized with Docker.

### System Overview

```
┌──────────────────────────────────────────────────────────────┐
│                     PRESENTATION LAYER                        │
│                     (React SPA / Browser)                      │
├──────────────────────────────────────────────────────────────┤
│  ┌─────────────┐  ┌──────────────┐  ┌──────────────────┐    │
│  │   Auth UI   │  │ Transaction  │  │   Dashboard +    │    │
│  │ (Login/Reg) │  │    Forms     │  │   Budget Views   │    │
│  └──────┬──────┘  └──────┬───────┘  └────────┬─────────┘    │
│         │                │                    │              │
│         │     React Router + Axios/fetch + JWT Token         │
│         └────────────────┼────────────────────┘              │
├──────────────────────────┼───────────────────────────────────┤
│                    HTTPS │ (REST/JSON)                        │
├──────────────────────────┼───────────────────────────────────┤
│               APPLICATION LAYER (Spring Boot)                │
├──────────────────────────────────────────────────────────────┤
│  ┌──────────────────────────────────────────────────────┐    │
│  │              SECURITY FILTER CHAIN                     │    │
│  │     JwtAuthFilter → Authentication → Authorization    │    │
│  └────────────────────────┬─────────────────────────────┘    │
│                           │                                   │
│  ┌────────────────────────┼─────────────────────────────┐    │
│  │              REST CONTROLLERS                          │    │
│  │  AuthController  TransactionController                 │    │
│  │  AccountController  BudgetController  CategoryController│   │
│  └────────────────────────┬─────────────────────────────┘    │
│                           │                                   │
│  ┌────────────────────────┼─────────────────────────────┐    │
│  │              SERVICE LAYER                             │    │
│  │  UserService  TransactionService  BudgetService       │    │
│  │  AccountService  CategoryService  ReportService       │    │
│  └────────────────────────┬─────────────────────────────┘    │
│                           │                                   │
│  ┌────────────────────────┼─────────────────────────────┐    │
│  │              PERSISTENCE LAYER (Spring Data JPA)       │    │
│  │  UserRepository  TransactionRepository                │    │
│  │  AccountRepository  BudgetRepository                  │    │
│  │  CategoryRepository                                     │    │
│  └────────────────────────┬─────────────────────────────┘    │
├──────────────────────────┼───────────────────────────────────┤
│                          │ JDBC                              │
├──────────────────────────┼───────────────────────────────────┤
│                   DATA LAYER                                 │
│  ┌──────────────────────┴──────────────────────────────┐    │
│  │                  PostgreSQL                          │    │
│  │  users | accounts | transactions | categories       │    │
│  │  budgets | budget_items                              │    │
│  └─────────────────────────────────────────────────────┘    │
├──────────────────────────────────────────────────────────────┤
│                  INFRASTRUCTURE LAYER                        │
│  ┌──────────────────────────────────────────────────────┐    │
│  │              Docker / Docker Compose                  │    │
│  │  ┌────────┐  ┌──────────────────┐  ┌─────────────┐  │    │
│  │  │ Nginx  │  │ Spring Boot JAR  │  │ PostgreSQL  │  │    │
│  │  │(proxy) │  │  (API + static)  │  │ (database)  │  │    │
│  │  └────────┘  └──────────────────┘  └─────────────┘  │    │
│  └──────────────────────────────────────────────────────┘    │
└──────────────────────────────────────────────────────────────┘
```

### Component Responsibilities

| Component | Responsibility | Typical Implementation |
|-----------|----------------|------------------------|
| **React SPA** | Present UI, capture user input, manage client state, route navigation | React 18+ with React Router, Axios, Context API or lightweight state management |
| **Security Layer** | Authenticate users, issue JWT tokens, protect endpoints by role | Spring Security 6 + JWT (jjwt library) |
| **REST Controllers** | Handle HTTP requests, validate input, return responses, OpenAPI docs | Spring MVC @RestController + springdoc-openapi |
| **Service Layer** | Business logic, transaction orchestration, budget calculations, expense categorization | Spring @Service classes, DTO mapping (MapStruct) |
| **Repository Layer** | Data access, query execution, entity persistence | Spring Data JPA repositories |
| **PostgreSQL** | Persistent relational storage, ACID transactions, referential integrity | PostgreSQL 15+ (Docker container in dev/prod) |
| **Docker Compose** | Define and run multi-container app (API, DB, optional proxy) | docker-compose.yml with profiles for dev/prod |
| **Nginx** | Reverse proxy, serve static files in production, SSL termination | Nginx (Docker container, production profile) |
| **CI/CD Pipeline** | Automated build, test, container build, deploy | GitHub Actions (free tier for public repos) |

## Recommended Project Structure

### Monorepo Layout (Backend + Frontend)

```
personal-finance-tracker/
├── backend/                         # Spring Boot application
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/finance/
│   │   │   │   ├── config/          # Security, CORS, Swagger, AppConfig
│   │   │   │   ├── controller/      # REST controllers
│   │   │   │   ├── service/         # Business logic
│   │   │   │   ├── service/impl/    # Service implementations
│   │   │   │   ├── repository/      # Spring Data JPA repositories
│   │   │   │   ├── model/
│   │   │   │   │   ├── entity/      # JPA entities
│   │   │   │   │   ├── dto/         # Request/Response DTOs
│   │   │   │   │   └── enums/       # Enumerations (TransactionType, etc.)
│   │   │   │   ├── security/        # JWT filter, token provider, UserDetailsService
│   │   │   │   ├── exception/       # Global exception handler, custom exceptions
│   │   │   │   └── mapper/          # Entity ↔ DTO mappers (MapStruct)
│   │   │   └── resources/
│   │   │       ├── application.yml          # Default config
│   │   │       ├── application-dev.yml      # Dev profile (H2 or local PG)
│   │   │       ├── application-docker.yml   # Docker profile
│   │   │       └── db/migration/            # Flyway migration scripts
│   │   └── test/
│   │       └── java/com/finance/
│   │           ├── controller/      # @WebMvcTest integration tests
│   │           ├── service/         # Unit tests with Mockito
│   │           └── repository/      # @DataJpaTest repository tests
│   ├── Dockerfile
│   └── pom.xml
├── frontend/                        # React application
│   ├── src/
│   │   ├── components/              # Shared/reusable UI components
│   │   ├── pages/                   # Page-level components (Dashboard, Transactions)
│   │   ├── services/                # API client (axios), auth helpers
│   │   ├── hooks/                   # Custom React hooks
│   │   ├── context/                 # React Context providers (AuthContext)
│   │   ├── types/                   # TypeScript interfaces/types
│   │   ├── utils/                   # Formatters, validators, constants
│   │   ├── App.tsx                  # Router setup
│   │   └── main.tsx                 # Entry point
│   ├── Dockerfile
│   └── package.json
├── docker-compose.yml               # Multi-service orchestration
├── docker-compose.prod.yml          # Production overrides
├── nginx.conf                       # Production reverse proxy config
├── .github/workflows/               # CI/CD pipeline definitions
│   ├── build-test.yml               # PR check: build + test
│   └── deploy.yml                   # Build Docker image + push
└── README.md
```

### Structure Rationale

- **`backend/` and `frontend/` as siblings**: Clear separation of concerns; each has its own build system (Maven / npm). The frontend-maven-plugin approach (embedding React in the Maven build) is common but adds complexity — separate builds with Docker Compose orchestration is cleaner and more "real world" for portfolio purposes.
- **`com.finance` root package**: Simple, matches domain. Use sub-packages by *layer* (controller, service, repository) rather than by *feature* — layered is the Spring Boot convention and easiest for employers to navigate. For a small single-domain app, package-by-feature doesn't add enough value to justify deviation from convention.
- **`model/entity` and `model/dto` separated**: Entity classes map to database tables; DTOs decouple API contracts from persistence. Never expose entities directly in API responses — use DTOs to control what data leaks and to handle API versioning.
- **`service/impl/`**: Interface-implementation separation. Spring's proxy-based AOP (for `@Transactional`) works better with interfaces. Employers expect this pattern.
- **`frontend/src/services/`**: Centralized API client layer. All HTTP calls go through typed service modules. Prevents scattered axios/fetch calls throughout components.
- **`db/migration/`**: Flyway for versioned, reviewable schema changes. Preferred over Hibernate ddl-auto in production because migrations are explicit and auditable.

## Architectural Patterns

### Pattern 1: Layered Architecture (Controller → Service → Repository)

**What:** Each layer depends only on the layer directly beneath it. Controllers handle HTTP concerns only (request parsing, response formatting). Services contain business logic. Repositories handle data access.

**When to use:** This is the *default* for Spring Boot applications. Use it unless there is a compelling reason not to (e.g., domain complexity warranting hexagonal architecture).

**Trade-offs:** Simple to understand, easy to test in isolation, Spring convention. Downside: "service" can become a dumping ground — discipline needed to keep controllers thin and repositories data-access-only.

**Example:**
```java
// Controller: HTTP concern only
@RestController
@RequestMapping("/api/transactions")
public class TransactionController {
    private final TransactionService transactionService;

    @PostMapping
    public ResponseEntity<TransactionResponse> create(@Valid @RequestBody CreateTransactionRequest request) {
        TransactionResponse response = transactionService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}

// Service: business logic
@Service
@Transactional
public class TransactionServiceImpl implements TransactionService {
    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final TransactionMapper mapper;

    public TransactionResponse create(CreateTransactionRequest request) {
        Account account = accountRepository.findById(request.getAccountId())
            .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
        Transaction transaction = mapper.toEntity(request);
        transaction.setAccount(account);
        Transaction saved = transactionRepository.save(transaction);
        return mapper.toResponse(saved);
    }
}

// Repository: data access only
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByAccountIdAndDateBetween(Long accountId, LocalDate start, LocalDate end);
}
```

### Pattern 2: JWT Stateless Authentication

**What:** User logs in with username/password. Server validates credentials and returns a signed JWT access token. Client stores the token (httpOnly cookie preferred, localStorage as fallback) and sends it as `Authorization: Bearer <token>` on every subsequent request. Server verifies the signature on each request without any server-side session.

**When to use:** Single-user or stateless REST APIs. The standard for Spring Boot + React apps in 2025+. Avoids server-side session management. Refresh tokens optional for a single-user portfolio app — simpler to use longer-lived access tokens.

**Trade-offs:** No server-side logout (token remains valid until expiry). Solutions: short token lifetime (1-2 hours) or token blacklist. For a portfolio project, keep it simple — 24-hour token is fine.

**Example:**
```java
// Security filter chain — the backbone
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
```

### Pattern 3: DTO Mapping for API Boundaries

**What:** Entities never cross the controller boundary. Request DTOs carry inbound data, Response DTOs carry outbound data. A mapper (MapStruct interface) handles the conversion.

**When to use:** Always. This is not optional. Exposing JPA entities in API responses leaks internal schema, creates N+1 serialization problems, and couples API contracts to database design.

**Trade-offs:** More classes to maintain. Mitigated by MapStruct code generation — you define the interface, MapStruct generates the implementation at compile time.

**Example:**
```java
@Mapper(componentModel = "spring")
public interface TransactionMapper {
    Transaction toEntity(CreateTransactionRequest request);
    TransactionResponse toResponse(Transaction entity);
    List<TransactionResponse> toResponseList(List<Transaction> entities);
}
```

### Pattern 4: Global Exception Handling

**What:** A single `@RestControllerAdvice` class catches all exceptions and maps them to consistent JSON error responses. No try-catch in controllers.

**When to use:** Always in Spring Boot REST APIs. Avoids inconsistent error formats and controller bloat.

**Trade-offs:** None for a project this size. The pattern is universally recommended.

## Data Flow

### Authentication Flow

```
[User enters credentials]
    ↓
[React Login Page] → POST /api/auth/login → [AuthController]
    ↓                                               ↓
[Stores token]  ←  { accessToken: "eyJ..." }  ← [Authenticates via UserDetailsService]
    ↓               
[All subsequent requests include: Authorization: Bearer <token>]
    ↓
[JwtAuthFilter] → extracts token → validates signature → sets SecurityContext
    ↓
[Controller receives authenticated Principal]
```

### Transaction Creation Flow

```
[User fills transaction form in React]
    ↓
[React TransactionForm] → POST /api/transactions { amount, category, type, accountId, date, note }
    ↓
[TransactionController.create()] — validates @Valid, calls service
    ↓
[TransactionServiceImpl.create()] — business rules:
    - Finds Account by ID (throws 404 if not found)
    - Maps DTO → Entity
    - Associates Account
    - If type=EXPENSE: checks budget (optional alert)
    - Updates Account balance
    ↓
[TransactionRepository.save()] — JPA persists to PostgreSQL
    ↓
[Service] → maps Entity → Response DTO → returns to Controller
    ↓
[Controller] → ResponseEntity<TransactionResponse> (HTTP 201)
    ↓
[React] → updates local state, shows success toast
```

### Budget Overspend Alert Flow

```
[TransactionServiceImpl.create() for EXPENSE type]
    ↓
[BudgetService.checkOverspend(accountId, categoryId, date)]
    ↓
[BudgetRepository.findActiveBudget(accountId, categoryId, month)]
    ↓
[Calculate: SUM(transactions in category this month) vs budget.amount]
    ↓
    ├─ under budget:    return silently (no alert)
    ├─ over budget:     return BudgetAlert(category, budget, spent, percentage)
    ↓
[TransactionService] → includes BudgetAlert in TransactionResponse (if over)
    ↓
[React] → renders alert badge/banner on transaction confirmation
```

### State Management (Frontend)

```
[AuthContext] — holds: user, token, isAuthenticated, login(), logout()
    ↓ (React Context)
[All Components]
    ↓
[Page Components] — local state for form data, lists, filters
    ↓
[API Service Layer] — axios instances with interceptor (attaches token, handles 401)
    ↓
[REST API]
```

**Design decision:** Use React Context API + custom hooks, not Redux. For a single-user finance tracker with limited global state (auth + maybe theme), Redux is overkill. The patterns being tested by employers are React fundamentals (hooks, context, composition), not state management library expertise.

## Scaling Considerations

This is a **single-user portfolio application** — scaling is not an architectural concern. However, for completeness:

| Scale | Architecture Adjustments |
|-------|--------------------------|
| 1 user (self-use) | Monolith with embedded frontend. Docker Compose on single host. |
| 1-100 users | Still monolith, but add connection pooling (HikariCP, default in Spring Boot), Redis for caching frequently queried data (categories, monthly summaries). |
| 100+ users | Separate frontend deployment (CDN), add read replicas for reporting queries, consider message queue for async budget alert emails. |
| 1000+ users | Microservice extraction: Auth service, Transaction service, Reporting service. API gateway (Spring Cloud Gateway). Event-driven with Kafka for cross-service communication. |

**First bottleneck for multi-user:** Database — transaction list queries with filters and pagination. Remedy: proper indexing on `account_id`, `date`, and `category_id` columns.

## Anti-Patterns

### Anti-Pattern 1: Exposing JPA Entities in API Responses

**What people do:** `@GetMapping` returns `List<Transaction>` directly. Jackson serializes the entity graph, triggering lazy-loading, infinite recursion, and exposing internal fields.

**Why it's wrong:** Creates tight coupling between API contract and database schema. Lazy-loading outside a transaction causes `LazyInitializationException`. Changing a column name breaks the API. Jackson serialization of bidirectional relationships causes stack overflow.

**Do this instead:** Always return DTOs from controllers. Use MapStruct for entity-to-DTO conversion in the service layer. Configure Jackson to fail on unknown properties in DTOs.

### Anti-Pattern 2: Business Logic in Controllers

**What people do:** Validation, calculations, and orchestration logic living inside `@RestController` methods.

**Why it's wrong:** Cannot reuse logic across controllers. Cannot test logic without HTTP context. Controllers become massive and unreadable.

**Do this instead:** Controllers handle HTTP concerns only — extract path variables, call service, return response. All business logic goes in `@Service` classes that are unit-testable without Spring context.

### Anti-Pattern 3: `spring.jpa.hibernate.ddl-auto: update` in Production

**What people do:** Let Hibernate auto-generate/update the database schema.

**Why it's wrong:** Schema changes are silently applied — no review, no rollback, no audit trail. Hibernate cannot handle all migrations (renames, data migrations). Production schema drift is guaranteed.

**Do this instead:** Use Flyway (or Liquibase) with versioned SQL migration scripts. Set `ddl-auto: validate` to verify entity mappings match the schema but never auto-modify it. In dev, `ddl-auto: create-drop` with H2 for fast iteration is acceptable.

### Anti-Pattern 4: Storing JWT in localStorage Without CSRF Consideration

**What people do:** `localStorage.setItem('token', jwt)` — accessible to any JavaScript on the page.

**Why it's wrong:** Vulnerable to XSS — any injected script can steal the token. While httpOnly cookies are the more secure option, they require CSRF protection.

**Do this instead:** For a portfolio project, localStorage with a short token lifetime is an acceptable trade-off (simplicity > paranoia). Mention the security considerations in a README or code comment to demonstrate awareness. For production, store JWT in an httpOnly, Secure, SameSite=Strict cookie and enable CSRF protection via Spring Security's built-in CSRF filter (using the cookie-based `CookieCsrfTokenRepository` for SPAs).

### Anti-Pattern 5: Skipping the Service Layer ("Controller-Repository" Shortcut)

**What people do:** Controllers call repositories directly for "simple CRUD" — `@GetMapping` calls `repository.findAll()`.

**Why it's wrong:** When business rules are eventually needed (and they always are — validation, DTO mapping, authorization checks), there's no natural place to put them. The "simple CRUD" shortcut creates inconsistency: some endpoints have services, others don't. Refactoring later is tedious and error-prone.

**Do this instead:** Every endpoint goes through a service, even if the service initially just delegates to the repository and maps to DTO. The tiny upfront cost prevents architectural drift.

## Integration Points

### External Services

| Service | Integration Pattern | Notes |
|---------|---------------------|-------|
| PostgreSQL | JDBC via HikariCP connection pool (included in spring-boot-starter-data-jpa) | Connection pooling auto-configured. Define in `application.yml` |
| Flyway | Runs at application startup, before JPA entity validation | Migration scripts in `classpath:db/migration/`. Naming: `V{version}__{description}.sql` |
| Swagger UI | springdoc-openapi auto-generates OpenAPI spec from Spring MVC annotations | Accessible at `/swagger-ui.html` during development |
| Docker Registry | `docker push` in CI/CD pipeline | GitHub Container Registry (free for public repos) or Docker Hub |

### Internal Boundaries

| Boundary | Communication | Notes |
|----------|---------------|-------|
| React ↔ Spring Boot | HTTPS (REST/JSON) with JWT Bearer token | In dev: React dev server proxies to localhost:8080. In prod: Nginx or Spring Boot serves React build statically |
| Controller ↔ Service | Direct method calls (Spring DI) | Controllers depend on service interfaces, implementations injected by Spring |
| Service ↔ Repository | Direct method calls (Spring DI) | Services depend on repository interfaces |
| Service ↔ Service | Direct method calls (Spring DI) | TransactionService may call BudgetService and AccountService. Keep cross-service calls minimal to avoid circular dependencies |
| Entity ↔ DTO | MapStruct-generated mappers | Compile-time code generation, no runtime reflection overhead |

## Suggested Build Order

Based on component dependencies, the recommended phase structure follows a **bottom-up** approach:

```
Phase 1: Backend Foundation
    └── PostgreSQL schema (Flyway) → JPA entities → Repositories → Services → Controllers
        └── Everything auth-independent: transactions, accounts, categories, basic CRUD

Phase 2: Authentication & Authorization
    └── User entity + UserDetailsService → JWT token provider → Security filter chain → AuthController
        └── Depends on Phase 1 (needs User entity, repository pattern established)
        └── Locks down all Phase 1 endpoints

Phase 3: React Frontend
    └── Project scaffold (Vite) → Auth pages (login/register) → Dashboard → Transaction management
        └── Depends on Phase 2 (needs JWT auth to make meaningful API calls)
        └── Can start wiring UI to API endpoints progressively

Phase 4: Budget & Reporting
    └── Budget entity + service → BudgetController → Budget UI → Basic dashboard stats
        └── Depends on Phase 1 data models + Phase 3 UI patterns

Phase 5: Production Hardening
    └── Swagger/OpenAPI docs → Docker Compose → Nginx config → CI/CD pipeline → Test coverage
        └── Depends on everything above being functional
```

**Phase ordering rationale:**
- Phases 1-2 must be backend-first: the database schema and API are the foundation everything else depends on
- Phase 2 (auth) gates Phase 3 (frontend): the UI is meaningless without authentication
- Phase 4 (budgets/reports) is naturally separable once basic CRUD is working
- Phase 5 (Docker, CI/CD, tests) wraps around everything — it's infrastructure applied to existing code
- Phases 3 and 5 can partially overlap: frontend development can proceed while CI/CD config is being written

## Sources

- Spring Boot Reference Documentation (v3.x) — https://docs.spring.io/spring-boot/docs/current/reference/htmlsingle/ (HIGH confidence)
- Baeldung: "Clean Architecture with Spring Boot" (2024) — https://www.baeldung.com/spring-boot-clean-architecture (HIGH confidence — established pattern, confirmed by official docs)
- Baeldung: "CRUD Application With React and Spring Boot" (2025) — https://www.baeldung.com/spring-boot-react-crud (HIGH confidence — standard reference implementation)
- Spring Guides: "React.js and Spring Data REST" (archived 2024) — https://github.com/spring-attic/tut-react-and-spring-data-rest (MEDIUM confidence — archived but foundational patterns still valid)
- Spring Security Reference — https://docs.spring.io/spring-security/reference/ (HIGH confidence — JWT + Spring Security 6 pattern is production-proven)
- Flyway Documentation — https://flywaydb.org/documentation/ (HIGH confidence — industry-standard migration tool)
- MapStruct Reference Guide — https://mapstruct.org/documentation/stable/reference/html/ (HIGH confidence — standard for DTO mapping in Spring Boot)

---

*Architecture research for: Personal Finance Tracker*
*Researched: 2026-05-05*
