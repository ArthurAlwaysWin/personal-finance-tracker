# Phase 1: Backend Foundation & Data Model - Context

**Gathered:** 2026-05-05
**Status:** Ready for planning

<domain>
## Phase Boundary

Financial data can be created, read, updated, and deleted via the REST API with correct monetary precision and data integrity guarantees. Covers PostgreSQL schema, JPA entities, and REST endpoints for categories, accounts, and transactions.

Authentication is out of scope — all endpoints are unauthenticated in this phase. Frontend, budgets, and production hardening are separate phases.
</domain>

<decisions>
## Implementation Decisions

### API Endpoint Design
- **D-01:** Plural noun naming convention (e.g., `/api/accounts`, `/api/transactions`, `/api/categories`)
- **D-02:** Bare JSON responses — no standardized wrapper envelope. HTTP status codes carry state.
- **D-03:** Pagination built-in from the start for transaction lists (`?page=0&size=20`). Default page size: 20.
- **D-04:** Date range filtering via query params: `?from=2026-01-01&to=2026-01-31`. Uses ISO 8601 dates (LocalDate compatible).
- **D-05:** API versioning deferred to Phase 5 (included with Swagger docs). Single v1 for now.

### Data Seeding & Defaults
- **D-06:** Pre-seeded expense categories: Food, Transport, Housing, Entertainment, Shopping, Medical, Education, Utilities, Other Expense
- **D-07:** Pre-seeded income categories: Salary, Investment, Freelance, Other Income
- **D-08:** Flat category structure — no nesting. Categories distinguished by type field (INCOME / EXPENSE).
- **D-09:** Default categories are marked `is_default=true` and cannot be deleted by users (delete endpoint returns 409 for default categories).
- **D-10:** Category seeding runs automatically on first startup when the categories table is empty (Spring `CommandLineRunner` or `ApplicationRunner`).
- **D-11:** All categories are user-visible regardless of who created them (no ownership in Phase 1 — auth is Phase 2).

### Validation & Error Handling
- **D-12:** Spring Boot bean validation annotations for input DTOs: `@NotBlank` for required strings, `@Positive` for monetary amounts, `@NotNull` for IDs.
- **D-13:** Field-level structured error response format:
  ```json
  {
    "errors": {
      "amount": "must be greater than 0",
      "categoryId": "must not be null"
    }
  }
  ```
- **D-14:** Consistent HTTP status codes: 200 for success, 201 for created, 400 for validation errors, 404 for not found, 409 for conflicts (e.g., deleting default category).
- **D-15:** Monetary amount field: `BigDecimal` in Java, `NUMERIC(19,4)` in PostgreSQL. Negative amounts rejected at validation layer.

### Soft Delete Behavior
- **D-16:** Soft-deleted entities use a `deleted_at` timestamp column (nullable). Entities with non-null `deleted_at` are considered deleted.
- **D-17:** Soft-deleted entities are hidden by default in all list/get queries via JPA `@Where(clause = "deleted_at IS NULL")` on entity classes.
- **D-18:** Optional query parameter `?includeDeleted=true` on list endpoints to reveal soft-deleted entities for audit/recovery views.
- **D-19:** Cascading soft-deletes are NOT implemented — when an account is soft-deleted, its associated transactions remain intact preserving referential integrity.
- **D-20:** Deletions record timestamp and are reversible (update `deleted_at` back to null to restore).

### Claude's Discretion
- Exact endpoint paths (e.g., `/api/accounts` vs `/api/v1/accounts`)
- Pagination response metadata format (whether to include `totalElements`, `totalPages`, etc.)
- Specific category names and Chinese translations
- Spring Boot project structure (package layout)
- Database migration tool choice (Flyway vs Liquibase)
- Seed data implementation pattern
</decisions>

<canonical_refs>
## Canonical References

**Downstream agents MUST read these before planning or implementing.**

### Project Requirements
- `.planning/REQUIREMENTS.md` — All v1 requirements; Phase 1 covers ACCT-01 through TRAN-06
- `.planning/ROADMAP.md` §Phase 1 — Success criteria, phase goal, and Phase 2 dependencies

### Project Decisions
- `.planning/PROJECT.md` — Stack decisions (Spring Boot + PostgreSQL + React), constraints on BigDecimal/NUMERIC, soft-delete policy

No external specs or ADRs — requirements fully captured in project documents above.
</canonical_refs>

<code_context>
## Existing Code Insights

### Reusable Assets
- None — greenfield project with no existing code

### Established Patterns
- None — this phase establishes the foundation patterns for all subsequent phases

### Integration Points
- None — Phase 1 is the foundation. Phase 2 (Authentication) and Phase 3 (Frontend) consume these APIs.
</code_context>

<specifics>
## Specific Ideas

- Categories should follow Chinese personal finance norms (Alipay, WeChat accounts; typical Chinese spending categories like Food/餐饮, Transport/交通)
- The API should feel like a professional Spring Boot service — clean, predictable, well-structured
</specifics>

<deferred>
## Deferred Ideas

- Category nesting/hierarchy — flat structure chosen for v1; nesting can be added later if needed
- Transfer between accounts (ACCT-05) — v2 feature, paired transaction tracking
- Bulk transaction import (TRAN-07, TRAN-08) — v2 feature
- API versioning strategy — deferred to Phase 5 with Swagger documentation
</deferred>

---

*Phase: 01-backend-foundation-data-model*
*Context gathered: 2026-05-05*
