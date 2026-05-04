# Project Research Summary

**Project:** Personal Finance Tracker
**Domain:** Full-Stack Web Application (Spring Boot + React + PostgreSQL)
**Researched:** 2026-05-05
**Confidence:** HIGH

## Executive Summary

This is a **single-user personal finance tracker** — a web application for recording income/expenses, managing multiple accounts, tracking budgets, and viewing financial summaries. Experts build this type of product with a **layered monolith architecture**: a React SPA frontend communicating with a Spring Boot REST API over HTTP/JSON, backed by PostgreSQL for ACID-compliant financial data integrity. Deployed as a Docker Compose multi-container stack with nginx reverse proxy.

The recommended approach is a **bottom-up build order**: database schema and data model first (with BigDecimal for all monetary values and a double-entry accounting model), then JWT authentication, then the React frontend, followed by budgets/reporting, and finally production hardening via Docker, CI/CD, and OpenAPI documentation. The backend must enforce financial data integrity from the first commit — retrofitting precision, audit trails, or double-entry constraints after data exists is painful and error-prone.

The top risks are all domain-specific: **floating-point precision** corrupting monetary amounts (use `BigDecimal` + `NUMERIC(19,4)` everywhere), **phantom money** from non-double-entry transaction models (every financial event needs balanced debit/credit legs), **mutable transaction history** undermining trust (soft-delete + versioning, never DELETE or in-place UPDATE), **timezone ambiguity** breaking monthly reports (store `DATE` not `TIMESTAMP` for user-facing dates), and **JWT tokens without revocation** leaving financial data exposed (short-lived access tokens + refresh token rotation). All five must be designed correctly in their respective phases — they are not "fix later" issues.

## Key Findings

### Recommended Stack

The stack is a battle-tested, employer-aligned combination chosen for both correctness and portfolio value. Backend uses **Java 21 LTS** (Eclipse Temurin) with **Spring Boot 4.0.6** (current stable, Spring Framework 7.0.7, Hibernate 7.2.12). Database is **PostgreSQL 17.9** (supported until Nov 2029, strongly typed for financial data). Frontend is **React 19.2.5** with **TypeScript 5.8.x**, built with **Vite 6.3.x**.

**Core technologies:**
- **Spring Boot 4.0.6 + Java 21**: Current stable release line with virtual threads, pattern matching. Managed parent POM handles 90% of dependency versions. Spring Security 7.0.5, Spring Data JPA w/ Hibernate 7.2.12, Flyway for SQL migrations.
- **PostgreSQL 17.9**: Rock-solid relational database with `NUMERIC(19,4)` for precise monetary storage, `DATE` type for timezone-safe financial dates, and window functions for running balances.
- **React 19.2.5 + TypeScript 5.8.x**: Industry-standard SPA framework. TanStack Query 5.100.9 for server state (API caching, background refetching), Zustand 5.0.12 for client state (lightweight, no Redux ceremony), React Router 7.14.2 for routing, Tailwind CSS 4.1 for styling.
- **Docker + Docker Compose**: Multi-stage builds, `docker compose up` for one-command local dev and production deployment. GitHub Actions for CI/CD.

See [STACK.md](./STACK.md) for full version matrix, alternative analysis, and what NOT to use (H2, Redux, Webpack, Bootstrap, JSP/Thymeleaf).

### Expected Features

**Must have (table stakes — v1.0 launch):**
- **Transaction Recording** (income/expense with category, account, date, amount, notes) — core purpose of the app
- **Account Management (CRUD)** — multiple accounts (bank, Alipay, WeChat, cash) with balance tracking
- **Category System (CRUD + presets)** — pre-seeded categories with user customization
- **Monthly Budget Targets** — per-category limits with overspend alerts
- **Transaction List with Filtering** — date range, category, account filtering with server-side pagination
- **Dashboard Overview** — current balances, monthly income vs expense, top spending categories
- **User Authentication (JWT)** — password-protected access with registration, login, token refresh
- **Responsive Web Design** — works on both desktop and mobile browsers
- **OpenAPI/Swagger API Documentation** — professional API docs at `/swagger-ui.html` (portfolio value)
- **Docker Containerization** — `docker compose up` for the full stack (DevOps portfolio value)

**Should have (competitive differentiators — v1.x):**
- **Account Transfers** — linked debit/credit between accounts with integrity guarantees
- **Quick-Entry Workflow** — smart autocomplete from history, "add similar," pre-filled defaults for fast manual entry
- **Budget Progress Visualization** — color-coded progress bars (green/yellow/red), per-category trend indicators
- **Basic Reports** — monthly income/expense summaries with pie/bar charts (Recharts)
- **Data Export (CSV/JSON)** — prevent vendor lock-in, build user trust
- **Period Comparison Views** — "this month vs last month" spending comparisons

**Defer to v2+:**
- Multi-Currency Support (AUD/CNY with conversion), File Import (CSV/OFX/QIF), Recurring Transaction Templates, Dark Mode, PWA Support, Email Reports.

See [FEATURES.md](./FEATURES.md) for full competitor analysis (YNAB, Actual Budget, Quicken Simplifi), anti-features (bank sync, investment tracking, multi-user, native apps, AI insights), and feature dependency graph.

### Architecture Approach

Standard **layered monolith** with a monorepo layout. Backend (`backend/`) follows Controller → Service → Repository pattern with DTO mapping via MapStruct at API boundaries. Frontend (`frontend/`) uses React Router for SPA routing, TanStack Query for API state, Zustand for UI state. JWT stateless authentication with `JwtAuthFilter` in Spring Security's filter chain. PostgreSQL with Flyway for versioned, auditable schema migrations. Docker Compose orchestrates backend + PostgreSQL + nginx + frontend.

**Major components:**
1. **Spring Boot REST API** — Controllers (HTTP), Services (business logic), Repositories (JPA data access). All endpoints go through a service — never controller→repository shortcuts.
2. **React SPA** — Pages (Dashboard, Transactions, Accounts, Budgets, Settings), shared components, centralized API service layer (Axios with JWT interceptor). No business logic in components.
3. **PostgreSQL Database** — 6+ tables (users, accounts, transactions, categories, budgets, budget_items). `NUMERIC(19,4)` for money, `DATE` for transaction dates, Flyway for migrations. `ddl-auto: validate` in production.
4. **Security Layer** — Spring Security filter chain (stateless, CSRF disabled for API, JWT auth filter). Short-lived access tokens (15 min) + refresh tokens (24 hr) with rotation and database-backed revocation.
5. **Infrastructure** — Docker multi-stage builds, Docker Compose with healthchecks, nginx reverse proxy, GitHub Actions CI/CD.

Key patterns: DTO mapping at API boundaries (never expose JPA entities), global `@RestControllerAdvice` exception handling, `@Version` optimistic locking on transaction entities, `@Async` budget alerts.

See [ARCHITECTURE.md](./ARCHITECTURE.md) for full system diagram, project structure, data flow diagrams, anti-patterns, and scaling considerations.

### Critical Pitfalls

1. **Floating-Point for Money** — Using `double`/`float` causes $0.10 + $0.20 = $0.30000000000000004. Prevention: `BigDecimal` in Java, `NUMERIC(19,4)` in PostgreSQL, integer cents in API. Must be enforced in Phase 1 data model.

2. **No Double-Entry Guarantee** — Single `transactions` table with type+amount creates phantom money. Prevention: implement posting lines (debit leg + credit leg) per transaction group with `CHECK (SUM(amount) = 0)`. If that's too heavyweight for v1, at minimum enforce paired debit/credit for all account transfers. Phase 1 data model.

3. **Mutable Transaction History** — Standard CRUD DELETE/UPDATE destroys audit trail and trust. Prevention: soft-delete (`deleted_at`), versioning (`superseded_by`), corrections as reversing entries (not edits), `reconciled` flag that disallows changes. Revoke DELETE/UPDATE on transaction tables at DB level. Phase 2 transaction CRUD.

4. **Timezone Ambiguity** — UTC `TIMESTAMP` for user-entered dates causes "May 5th" to appear in May 4th reports. Prevention: store transaction dates as `DATE` (no timezone), accept ISO date strings from frontend, each user has a timezone for budget cutoff calculations. Phase 1 schema + Phase 4 reports.

5. **JWT Without Revocation** — Long-lived tokens with no refresh/revocation leave financial data permanently exposed. Prevention: 15-min access tokens + 24-hr refresh tokens with rotation, database-backed refresh token table with revoke capability, `jti` deny-list cache for access token window. Phase 2 authentication.

See [PITFALLS.md](./PITFALLS.md) for 20+ additional pitfalls covering technical debt patterns, integration gotchas, performance traps, security mistakes, and UX pitfalls — all with prevention strategies, warning signs, and "looks done but isn't" checklists.

## Implications for Roadmap

Based on combined research, the recommended phase structure follows a strict bottom-up dependency order. Each phase gates the next, and pitfall prevention is built into the relevant phase rather than deferred.

### Phase 1: Backend Foundation & Data Model
**Rationale:** The database schema is the irreducible foundation. Every phase depends on it. This is also where the three most expensive-to-fix pitfalls must be prevented: floating-point precision, double-entry integrity, and timezone-safe dates. Getting the data model wrong here means painful migrations later.

**Delivers:** PostgreSQL schema via Flyway migrations (all core tables), JPA entities with correct type mappings (`BigDecimal` for money, `DATE` for transaction dates, `@Version` for optimistic locking), Spring Data JPA repositories, service layer, and REST controllers for Category CRUD, Account CRUD, and Transaction CRUD. Pre-seeded categories. Integration tests with Testcontainers (real PostgreSQL).

**Features from FEATURES.md:** Category System, Account Management, Transaction Recording (backend endpoints).

**Pitfalls to avoid:** Floating-point (use `BigDecimal` + `NUMERIC(19,4)` from first entity), no double-entry (implement posting lines or balanced transfer constraint), timezone ambiguity (use `DATE` not `TIMESTAMP` for transaction dates), mutable history (soft-delete columns in schema), missing indexes (add `transaction_date`, `account_id`, `category_id` indexes at creation time).

### Phase 2: Authentication & Authorization
**Rationale:** All financial data must be user-scoped. The frontend cannot make meaningful API calls without JWT auth. This gates Phase 3. Spring Security + JWT is well-documented but the token lifecycle strategy (refresh + revocation) must be built correctly the first time — retrofitting auth is painful.

**Delivers:** User entity + UserDetailsService, JWT token provider (jjwt 0.13.0), Spring Security filter chain (stateless, endpoint protection), AuthController (register, login, refresh, logout), refresh token database table with revocation support, CSRF protection on state-changing endpoints.

**Features from FEATURES.md:** User Authentication (JWT).

**Pitfalls to avoid:** Token without revocation (implement refresh token rotation + DB-backed revocation table from day one), JWT in localStorage without XSS consideration (httpOnly cookie for refresh token, in-memory access token), CSRF on financial endpoints (enable Spring Security CSRF with `CookieCsrfTokenRepository`).

### Phase 3: React Frontend Core
**Rationale:** The UI depends on a working, secured, documented API. Build the scaffold, auth pages, dashboard, and core CRUD UIs. React + Vite + Tailwind + TanStack Query is a well-documented stack with minimal research needed — this phase is execution-heavy, not research-heavy.

**Delivers:** Vite + React + TypeScript project scaffold, React Router 7 routing with protected layout, Auth pages (login, register), Dashboard with balance cards and monthly summary, Transaction list/creation UI, Account and Category management UIs, responsive design (mobile-first), API service layer with Axios interceptors.

**Uses:** React 19.2.5, React Router 7.14.2, TanStack Query 5.100.9 (server state), Zustand 5.0.12 (UI state), Tailwind CSS 4.1 (styling), React Hook Form 7.55 + Zod 3.24 (form validation), Recharts 2.15 (dashboard charts).

**Features from FEATURES.md:** Responsive Web Design, Basic Dashboard, Transaction list with basic filtering.

**Pitfalls to avoid:** Business logic in React components (keep validation server-authoritative), controlled inputs on every keystroke for amount fields (debounce, validate on blur), N+1 queries on lists (use TanStack Query caching), running balance calculated in JS (use SQL `SUM() OVER` window function).

### Phase 4: Budget & Reporting
**Rationale:** Budgets depend on transactions flowing through the system and account balances being reliable. This phase builds on stable Phase 1-3 foundations. The budget aggregation logic (spent vs. target, period comparison, hierarchical category rollups) benefits from focused research and testing.

**Delivers:** Budget entity + repository + service, BudgetController, budget period flexibility (monthly + custom periods), budget overspend detection and alerts (80% warning, 100% alert, 120% critical), budget progress visualization UI (color-coded bars), basic reports (monthly income/expense by category, period-over-period comparison), Recharts integration for pie/bar charts.

**Features from FEATURES.md:** Monthly Budget Targets, Budget Progress Visualization, Basic Reports, Period Comparison Views.

**Pitfalls to avoid:** Loading all transactions for budget calculation (use database `GROUP BY` aggregation), synchronous budget alert checking slowing down transaction saves (use `@Async` + `ApplicationEventPublisher`), budget "all or nothing" alerts (implement soft warning → firm warning → critical alert gradient).

### Phase 5: Production Hardening & Differentiators
**Rationale:** Infrastructure wraps around working features. Once the core product is functional, add the portfolio-differentiating items: Swagger docs, Docker Compose with healthchecks, CI/CD, data export, quick-entry UX polish, and account transfers. This phase makes the project "portfolio-ready."

**Delivers:** OpenAPI/Swagger documentation on all endpoints, Docker multi-stage Dockerfiles, Docker Compose (dev + prod profiles), nginx reverse proxy config, GitHub Actions CI/CD (build, test, lint on PR), comprehensive test coverage, data export endpoints (CSV/JSON), account transfer workflow, quick-entry autocomplete UX.

**Features from FEATURES.md:** OpenAPI/Swagger Documentation, Docker Containerization, Data Export, Account Transfers, Quick-Entry Workflow.

**Pitfalls to avoid:** Docker healthcheck race condition (use `depends_on` + `healthcheck` + wait-for-it for PostgreSQL), CORS set to `*` in production (restrict to actual frontend origin), hardcoded database credentials in Dockerfile (use environment variables with `.env.example`), API error responses leaking stack traces (`server.error.include-stacktrace=never`).

### Phase 6: v1.x Polish & v2 Foundations (Optional / Future Milestone)
**Rationale:** Once the core product ships and is validated, this phase adds deferred differentiators and lays groundwork for v2 features. Separated to keep the v1.0 milestone tight and shippable.

**Delivers:** Multi-currency account support (currency field + exchange rate management), dark mode (CSS custom properties + theme provider), file import (CSV parsing), recurring transaction templates, period-over-period comparison enhancements, PWA support (service worker, "Add to Home Screen").

**Features from FEATURES.md:** Multi-Currency Support, Dark Mode, File Import, Recurring Transaction Templates, PWA Support.

### Phase Ordering Rationale

- **Bottom-up dependency chain:** Database → API → Auth → UI → Analytics → Infra. Each phase produces something the next phase consumes. Attempting frontend before auth means mock APIs or hardcoded data that gets thrown away.
- **Pitfall prevention is phase-aligned:** Floating-point, double-entry, and timezone safety are Phase 1 concerns because they're schema-level decisions. Auth pitfalls (token revocation, CSRF) are Phase 2 because they're security architecture decisions. Budget calculation pitfalls are Phase 4 because they're aggregation logic. Docker pitfalls are Phase 5 because they're infrastructure.
- **Portfolio value front-loaded:** Phases 1-3 produce a working, secured finance tracker with a modern React UI — the minimum viable portfolio demo. Phase 4 adds the analytics that differentiate it. Phase 5 adds the production/professional touches (Swagger, Docker, CI/CD) that impress employers.
- **Separation of "core" from "polish":** Phase 5 is intentionally last for infrastructure polish because Dockerfiles, CI/CD, and Swagger docs are easier to write against a stable, functional codebase than to maintain while the API shape is still evolving.

### Research Flags

**Phases likely needing deeper research during planning (`/gsd-research-phase`):**
- **Phase 1 (Data Model):** Double-entry accounting model implementation (how to structure posting_lines vs. simplified balanced transfer constraint for v1), Flyway migration strategy for dev vs. test, exact `NUMERIC` precision/scale decisions, JavaMoney/Moneta library evaluation vs. raw `BigDecimal`. High stakes — wrong decisions here are expensive to fix.
- **Phase 4 (Budget & Reporting):** Budget period flexibility model (monthly vs. custom), hierarchical category budget rollups, PostgreSQL window functions for running balances and period comparisons, `@Async` event-driven budget alert architecture. Medium stakes — mostly about getting aggregation logic right.

**Phases with well-documented, standard patterns (skip research-phase, go to `discuss → plan`):**
- **Phase 2 (Authentication):** Spring Security + JWT is one of the most documented patterns in the Spring ecosystem. Baeldung, official Spring Security reference, and Context7 all have production-grade examples. The pitfall awareness (token revocation) is the only non-standard element and it's already documented in PITFALLS.md.
- **Phase 3 (React Frontend):** Vite + React + Tailwind + TanStack Query is the current standard SPA stack. Each library has excellent documentation and the integration patterns are well-established. Component structure and routing patterns follow React conventions.
- **Phase 5 (Production Hardening):** Docker Compose, GitHub Actions, OpenAPI/Swagger, and nginx configuration are all infrastructure-as-code with extensive documentation and community examples. No domain-specific complexity.

## Confidence Assessment

| Area | Confidence | Notes |
|------|------------|-------|
| Stack | HIGH | All version numbers verified against official GitHub releases (Apr-May 2026). Compatibility matrix cross-checked with endoflife.date, Spring Initializr, and library changelogs. Alternatives thoroughly evaluated. |
| Features | HIGH | Competitor analysis against YNAB, Actual Budget (open-source codebase reviewed), and Quicken Simplifi. Table stakes validated against PCMag's 2026 finance app comparison. Project constraints verified against PROJECT.md. |
| Architecture | HIGH | Layered architecture is the Spring Boot convention with decades of proven practice. JWT + React SPA pattern verified against Spring Security reference docs and Baeldung reference implementations. Anti-patterns identified from real-world Spring Boot projects. |
| Pitfalls | HIGH | Domain-specific pitfalls drawn from accounting fundamentals (Kleppmann's "Accounting for Computer Scientists"), plain text accounting community (hledger, beancount), and Spring Security production patterns. Recovery strategies mapped to specific migration paths. |

**Overall confidence:** HIGH — all four research dimensions are supported by authoritative, verified sources. The domain (single-user finance tracker) is well-understood with established patterns.

### Gaps to Address

- **Double-entry model depth:** PITFALLS strongly recommends a full double-entry model (posting lines per transaction group with balanced debit/credit constraint), but acknowledges this may be "too heavyweight for v1." The Phase 1 planning discussion must decide: full double-entry from day one, or simplified model (balanced transfer pairs only) with migration path documented. **Resolution:** Decide during Phase 1 discuss/plan. Recommendation: implement the simplified model (paired transfer constraint for account transfers, single posting for income/expense against a system "external" account) to avoid phantom money without full double-entry complexity.

- **Token lifecycle strategy scope:** PITFALLS prescribes short-lived access tokens + refresh token rotation + DB revocation table + JTI deny-list cache. For a single-user portfolio app, the full implementation may be over-engineered. **Resolution:** Phase 2 should implement access tokens (2-hour) + refresh tokens (7-day) with DB-backed revocation table. Skip the JTI deny-list cache (the 2-hour window is short enough for a single-user app; stolen tokens' blast radius is limited). Document the trade-off.

- **Multi-currency schema readiness:** The `accounts` table should include a `currency_code` column (default `'AUD'`) from Phase 1, even though multi-currency UI is deferred to Phase 6. Adding a non-nullable column to a table with live data is a migration headache. **Resolution:** Add `currency_code VARCHAR(3) NOT NULL DEFAULT 'AUD'` to the accounts migration in Phase 1. This costs nothing now and avoids a breaking migration later.

- **Frontend-backend contract testing:** None of the research files explicitly address API contract testing between the React frontend and Spring Boot backend (e.g., OpenAPI-generated TypeScript types, or consumer-driven contract tests). **Resolution:** The Phase 3 plan should evaluate generating TypeScript types from the OpenAPI spec (via `openapi-typescript`) to ensure frontend-backend type safety without manual duplication. If this adds too much complexity, defer to Phase 5 but document the intent.

## Sources

### High Confidence

- [Spring Boot GitHub Releases](https://github.com/spring-projects/spring-boot/releases/latest) — Version 4.0.6 verified (Apr 2026), managed dependency versions (Spring Framework 7.0.7, Spring Security 7.0.5, Hibernate 7.2.12)
- [endoflife.date/spring-boot](https://endoflife.date/spring-boot) — Java compatibility range (17-25 for 4.0.x), OSS support timeline (until Dec 2026)
- [React GitHub Releases](https://github.com/facebook/react/releases/latest) — React 19.2.5 (Apr 2026), concurrent rendering improvements, `use()` hook
- [Vite GitHub Releases](https://github.com/vitejs/vite/releases/latest) — Vite 6.3.x, create-vite@9.0.6 (Apr 2026)
- [React Router GitHub Releases](https://github.com/remix-run/react-router/releases/latest) — React Router 7.14.2 (Apr 2026)
- [TanStack Query GitHub Releases](https://github.com/TanStack/Query/releases/latest) — v5.100.9 (May 2026)
- [PostgreSQL Versioning Policy](https://www.postgresql.org/support/versioning/) — Version 17 supported until Nov 2029
- [Flyway Documentation](https://flywaydb.org/documentation/) — SQL-based versioned migration patterns
- [Spring Security Reference](https://docs.spring.io/spring-security/reference/) — JWT resource server, OAuth2 token validation, CSRF protection
- [Hibernate ORM Documentation](https://github.com/hibernate/hibernate-orm) — `BigDecimal` to `NUMERIC` mapping, `@Column` precision/scale
- [Spring Boot Reference Docs](https://docs.spring.io/spring-boot/docs/current/reference/htmlsingle/) — Layered architecture, auto-configuration, testing
- [Baeldung: Clean Architecture with Spring Boot](https://www.baeldung.com/spring-boot-clean-architecture) — Controller → Service → Repository pattern
- [Baeldung: CRUD with React and Spring Boot](https://www.baeldung.com/spring-boot-react-crud) — Full-stack integration patterns
- [MapStruct Reference Guide](https://mapstruct.org/documentation/stable/reference/html/) — DTO mapping, compile-time code generation
- [YNAB Features Page](https://www.youneedabudget.com/features/) — Competitor feature set, budgeting methodology
- [Actual Budget GitHub](https://github.com/actualbudget/actual) — Open-source competitor codebase and features
- [PCMag: Best Personal Finance Apps 2026](https://www.pcmag.com/picks/the-best-personal-finance-services) — Published Apr 14, 2026, comprehensive 10-app comparison
- [Accounting for Computer Scientists](https://martin.kleppmann.com/2011/03/07/accounting-for-computer-scientists.html) — Martin Kleppmann (2011), double-entry as graph theory
- [hledger Accounting Basics](https://hledger.org/accounting-pta.html) — Chart of accounts, double-entry conventions, signed numbers
- **PROJECT.md** — Project scope, constraints, out-of-scope items (source of truth)

### Medium Confidence

- [Plain Text Accounting Community](https://plaintextaccounting.org) — Ecosystem survey of 30+ finance apps, precision handling, data formats
- [Plain Text Accounting — Don't Sink Your First Attempts](https://plaintextaccounting.org/Dont-Sink-Your-First-Attempts-at-Plaintext-Accounting.html) — Common formatting and precision mistakes
- [Java Money and Currency API (JSR 354)](https://www.baeldung.com/java-money-and-currency) — JavaMoney/Moneta library evaluation
- [Spring Guides: React and Spring Data REST](https://github.com/spring-attic/tut-react-and-spring-data-rest) — Archived but foundational patterns remain valid
- Domain knowledge synthesis — Security patterns for financial apps, UX conventions from YNAB/Mint/Ledger

---

*Research completed: 2026-05-05*
*Ready for roadmap: yes*
