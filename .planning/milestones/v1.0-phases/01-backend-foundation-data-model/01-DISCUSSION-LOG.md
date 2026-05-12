# Phase 01: Backend Foundation & Data Model - Discussion Log

> **Audit trail only.** Do not use as input to planning, research, or execution agents.
> Decisions are captured in CONTEXT.md — this log preserves the alternatives considered.

**Date:** 2026-05-05
**Phase:** 01-backend-foundation-data-model
**Areas discussed:** API Endpoint Design, Data Seeding & Defaults, Validation & Error Handling, Soft Delete Behavior

---

## API Endpoint Design

| Option | Description | Selected |
|--------|-------------|----------|
| Plural nouns | REST convention: `/api/transactions`, `/api/accounts` | ✓ |
| Singular nouns | Less conventional, ambiguous for collections | |

| Option | Description | Selected |
|--------|-------------|----------|
| Bare JSON | Direct responses, no wrapper | ✓ |
| Standardized wrapper | `{ "data": ..., "meta": ... }` envelope | |

| Option | Description | Selected |
|--------|-------------|----------|
| Pagination from start | `?page=0&size=20`, production-grade from day one | ✓ |
| Simple list, paginate later | Return all, add pagination when needed | |

| Option | Description | Selected |
|--------|-------------|----------|
| Query params: `?from=&to=` | Standard, flexible, LocalDate compatible | ✓ |
| Path-based: `/2026/01` | Cleaner URLs, less flexible | |

**User's choice:** Delegated all API design decisions to Claude.
**Notes:** Standard Spring Boot REST conventions applied. User opted to skip all interactive questioning — all areas decided by Claude with standard defaults.

---

## Data Seeding & Defaults

| Option | Description | Selected |
|--------|-------------|----------|
| Auto-seed on empty table | Spring CommandLineRunner checks, seeds defaults automatically | ✓ |
| Migration-based seeding | Flyway/Liquibase migration scripts for seed data | |

| Option | Description | Selected |
|--------|-------------|----------|
| Flat structure | Categories grouped by type (INCOME/EXPENSE), no nesting | ✓ |
| Hierarchical tree | Parent-child category relationships | |

| Option | Description | Selected |
|--------|-------------|----------|
| Defaults undeletable | `is_default=true`, delete returns 409 | ✓ |
| Defaults editable/deletable | Users can modify or remove defaults | |

**User's choice:** Delegated to Claude.
**Notes:** 9 expense + 4 income default categories. Chinese finance norms noted in specifics.

---

## Validation & Error Handling

| Option | Description | Selected |
|--------|-------------|----------|
| Field-level structured errors | `{ "errors": { "field": "message" } }` | ✓ |
| Single error message | One error string per response | |

| Option | Description | Selected |
|--------|-------------|----------|
| Spring Boot bean validation | `@NotBlank`, `@Positive`, `@NotNull` on DTOs | ✓ |
| Manual validation | Imperative validation in service layer | |

**User's choice:** Delegated to Claude.
**Notes:** Consistent HTTP status codes mapped to failure modes. BigDecimal enforcement for monetary fields.

---

## Soft Delete Behavior

| Option | Description | Selected |
|--------|-------------|----------|
| Hidden by default | JPA `@Where("deleted_at IS NULL")`, optional `?includeDeleted=true` filter | ✓ |
| Always visible | Soft-deleted items appear normally, UI distinguishes them | |

| Option | Description | Selected |
|--------|-------------|----------|
| No cascade delete | Child records preserved when parent soft-deleted | ✓ |
| Cascade soft-delete | Soft-deleting an account soft-deletes its transactions | |

**User's choice:** Delegated to Claude.
**Notes:** `deleted_at` timestamp column, reversible. Preserves referential integrity for account-transaction relationships.

---

## Claude's Discretion

- Exact endpoint paths and package structure
- Pagination response metadata fields
- Specific default category names and Chinese labels
- Database migration tool (Flyway vs Liquibase)
- Seed data implementation pattern
