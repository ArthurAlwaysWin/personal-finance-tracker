# Roadmap: Personal Finance Tracker

**Milestone:** v1.0
**Granularity:** standard
**Created:** 2026-05-05

## Phases

- [ ] **Phase 1: Backend Foundation & Data Model** — PostgreSQL schema, JPA entities, REST API for categories, accounts, and transactions with correct monetary precision
- [ ] **Phase 2: Authentication & Authorization** — JWT-based auth with registration, login, refresh token rotation, and endpoint protection
- [ ] **Phase 3: React Frontend Core** — Responsive SPA with dashboard, transaction management, and account/category CRUD UIs
- [ ] **Phase 4: Budgets** — Monthly budget limits per category with overspend detection and visual alerts
- [ ] **Phase 5: Production Hardening** — Docker containerization, CI/CD pipeline, Swagger API docs, and comprehensive test coverage

## Phase Details

### Phase 1: Backend Foundation & Data Model
**Goal**: Financial data can be created, read, updated, and deleted via the REST API with correct monetary precision and data integrity guarantees.
**Depends on**: Nothing (foundation)
**Requirements**: CATG-01, CATG-02, CATG-03, CATG-04, ACCT-01, ACCT-02, ACCT-03, ACCT-04, TRAN-01, TRAN-02, TRAN-03, TRAN-04, TRAN-05, TRAN-06
**Success Criteria** (what must be TRUE):
  1. API accepts and persists income/expense transactions with correct monetary precision (no floating-point rounding errors)
  2. API pre-seeds default categories (Food, Transport, Housing, Entertainment, etc.) that are immediately queryable after first startup
  3. User can create, edit, view, and soft-delete financial accounts via the API
  4. Transaction dates are stored and retrieved correctly without timezone-induced date shifts
  5. API returns proper validation errors for invalid data (negative amounts, missing required fields, nonexistent categories)
**Plans**: 6 plans

Plans:
- [ ] 01-01-PLAN.md — Project scaffold, Maven config, H2 PostgreSQL mode, Flyway migrations (V1-V4)
- [ ] 01-02-PLAN.md — Common infrastructure: BaseEntity, SoftDeletable, GlobalExceptionHandler, JacksonConfig
- [ ] 01-03-PLAN.md — JPA entities (Category, Account, Transaction) with @SQLRestriction, enums, repositories
- [ ] 01-04-PLAN.md — Category domain: DTOs, service, seeder, controller (CATG-01 through CATG-04)
- [ ] 01-05-PLAN.md — Account domain: DTOs, service, controller (ACCT-01 through ACCT-04)
- [ ] 01-06-PLAN.md — Transaction domain: DTOs, service, controller (TRAN-01 through TRAN-06)

### Phase 2: Authentication & Authorization
**Goal**: Only authenticated users can access financial data; sessions are secure with token lifecycle management including refresh and revocation.
**Depends on**: Phase 1
**Requirements**: AUTH-01, AUTH-02, AUTH-03, AUTH-04, AUTH-05
**Success Criteria** (what must be TRUE):
  1. User can register with username/email and password, receiving immediate API access
  2. User can login with credentials and receive a JWT that grants access to protected endpoints
  3. Protected financial endpoints return HTTP 401 for requests without valid tokens
  4. User can logout and their refresh token is revoked (cannot be used to obtain new access tokens)
  5. User session persists across browser sessions via refresh token rotation without requiring re-login
**Plans**: TBD

### Phase 3: React Frontend Core
**Goal**: Users can manage their finances through a responsive web interface with a dashboard providing at-a-glance financial overview.
**Depends on**: Phase 1, Phase 2
**Requirements**: DASH-01, DASH-02, DASH-03, DASH-04, PROD-04
**Success Criteria** (what must be TRUE):
  1. User sees a dashboard with total balance across all accounts, current month income vs expense summary, recent transactions (last 10), and top spending categories
  2. User can record income and expense transactions through a web form with inline validation feedback
  3. User can manage accounts and categories (create, edit, delete) through the web UI
  4. Application is usable on both mobile and desktop viewports with appropriate layout and touch targets
  5. User remains logged in across page refreshes and browser restarts without interruption
**Plans**: 7 plans
**UI hint**: yes

Plans:
- [ ] 03-01-PLAN.md — Project scaffold, Vite config, Tailwind v4, Vitest setup
- [ ] 03-02-PLAN.md — TypeScript types, API client with JWT interceptor, AuthContext + useAuth
- [ ] 03-03-PLAN.md — Shared UI components (Button, Input, Modal, Toast, PrivateRoute, etc.)
- [ ] 03-04-PLAN.md — AppLayout (sidebar/bottom tab), App.tsx routing, Login/Register pages
- [ ] 03-05-PLAN.md — Dashboard page (balance, monthly summary, recent transactions, top categories) + tests
- [ ] 03-06-PLAN.md — Transaction management (date-grouped list, infinite scroll, add/edit/delete)
- [ ] 03-07-PLAN.md — Account & Category CRUD pages (list, add/edit/delete)

### Phase 4: Budgets
**Goal**: Users can set monthly budget limits for categories and receive visual alerts when spending approaches or exceeds targets.
**Depends on**: Phase 1, Phase 3
**Requirements**: BUDG-01, BUDG-02, BUDG-03
**Success Criteria** (what must be TRUE):
  1. User can set a monthly budget limit for any category (income or expense)
  2. User sees spent-vs-remaining indicators for each budgeted category
  3. User receives a visual warning when category spending reaches 80% of the budget limit
  4. User receives a visual alert when category spending exceeds 100% of the budget limit
  5. Budget progress updates immediately after recording a new transaction without page refresh
**Plans**: TBD
**UI hint**: yes

### Phase 5: Production Hardening
**Goal**: The application is production-ready with single-command startup, automated CI/CD, comprehensive API documentation, and meaningful test coverage.
**Depends on**: Phase 1, Phase 2, Phase 3, Phase 4
**Requirements**: APID-01, APID-02, PROD-01, PROD-02, PROD-03
**Success Criteria** (what must be TRUE):
  1. Full application stack (backend, frontend, database, reverse proxy) starts with a single `docker compose up` command
  2. All REST API endpoints are documented and interactively explorable via Swagger UI at `/swagger-ui.html`
  3. CI/CD pipeline runs build, tests, and lint automatically on every push to the repository
  4. Backend test suite covers core business logic (transaction creation, balance calculation, budget alerts) with meaningful assertions
  5. Application serves correctly behind nginx reverse proxy in production configuration without exposing backend ports
**Plans**: TBD

## Progress

| Phase | Plans Complete | Status | Completed |
|-------|----------------|--------|-----------|
| 1. Backend Foundation & Data Model | 6 | Not started | - |
| 2. Authentication & Authorization | 0 | Not started | - |
| 3. React Frontend Core | 0 | Not started | - |
| 4. Budgets | 0 | Not started | - |
| 5. Production Hardening | 0 | Not started | - |
