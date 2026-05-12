# Phase 1 Report: Backend Foundation & Data Model

**Project:** Personal Finance Tracker
**Phase:** 1 of 5
**Status:** Complete
**Executed:** 2026-05-05

---

## Goal

Financial data can be created, read, updated, and deleted via the REST API with correct monetary precision and data integrity guarantees.

## Execution Summary

| Metric | Value |
|--------|-------|
| Plans executed | 6/6 |
| Source files created | 31 |
| Git commits | 19 |
| Flyway migrations | 4 (V1–V4) |
| Requirements covered | 14/14 (CATG-01–04, ACCT-01–04, TRAN-01–06) |
| Self-check pass rate | 6/6 plans PASSED |

## Deliverables by Plan

### Plan 01-01: Project Scaffold & Database Migrations
- Spring Boot 4.0.6 Maven project with H2 PostgreSQL mode
- Flyway migrations: categories (V1), accounts (V2), transactions (V3), seed data (V4)
- All monetary columns use `NUMERIC(19,4)` — no floating-point
- CHECK constraints on type enums and positive amounts
- Index on `transactions(date, category_id, account_id)`
- 13 default categories seeded (9 EXPENSE + 4 INCOME)

### Plan 01-02: Common Infrastructure
- `BaseEntity` — `@MappedSuperclass` with auto-managed `createdAt`/`updatedAt`
- `SoftDeletable` interface — `isDeleted()`, `softDelete()`, `restore()`
- `GlobalExceptionHandler` — validation errors → 400, not found → 404, generic → 500
- `JacksonConfig` — ISO date format, non-null serialization
- Unit test for exception handler (3/3 pass)

### Plan 01-03: JPA Entities & Repositories
- **Category**: `name`/`nameEn`, `CategoryType` enum, `isDefault` flag
- **Account**: `BigDecimal` initialBalance, `AccountType` (5 values), currency
- **Transaction**: `BigDecimal` amount, `LocalDate` date, `@Version` optimistic locking, LAZY relationships
- `@SQLRestriction` on all entities for automatic soft-delete filtering
- All repositories include `findByIdIncludingDeleted` + `findAllIncludingDeleted`
- `TransactionRepository` extends `JpaSpecificationExecutor` for dynamic queries

### Plan 01-04: Category Domain (CATG-01–04)
- DTOs: `CreateCategoryRequest`, `UpdateCategoryRequest`, `CategoryResponse`
- `CategoryService`: CRUD + soft-delete (409 for defaults) + restore
- `CategorySeeder`: seeds 13 defaults on empty database
- `CategoryController`: `GET /api/categories?type=`, `POST`, `PUT`, `DELETE`

### Plan 01-05: Account Domain (ACCT-01–04)
- DTOs: `CreateAccountRequest`, `UpdateAccountRequest`, `AccountResponse`
- `AccountService`: CRUD + soft-delete (no cascade) + restore
- `AccountController`: `GET /api/accounts?includeDeleted=&page=&size=`, `POST`, `PUT`, `DELETE`
- `BigDecimal(19,4)` enforced at entity + DTO level

### Plan 01-06: Transaction Domain (TRAN-01–06)
- DTOs: `CreateTransactionRequest`, `UpdateTransactionRequest`, `TransactionResponse`
- `TransactionService`: CRUD + Specification-based date filtering + soft-delete + restore
- `TransactionController`: `GET /api/transactions?from=&to=&includeDeleted=&page=&size=`
- Date-range filtering via JPA Specification
- `@Positive @Digits` validation on amount

## REST API Surface

| Endpoint | Methods | Features |
|----------|---------|----------|
| `/api/categories` | GET, POST, PUT, DELETE | Type filtering, default protection |
| `/api/accounts` | GET, POST, PUT, DELETE | Pagination, includeDeleted |
| `/api/transactions` | GET, POST, PUT, DELETE | Date-range filter, pagination, includeDeleted |

## Key Technical Decisions

| Decision | Rationale |
|----------|-----------|
| `BigDecimal` + `NUMERIC(19,4)` | Floating-point corrupts financial data |
| Soft-delete for all entities | Preserves audit trail and referential integrity |
| `LocalDate` for transaction dates | Prevents timezone-induced date shifts |
| `@SQLRestriction` (not `@Where`) | Modern Hibernate 6.x approach |
| H2 PostgreSQL mode for dev | Fast local dev, production parity |
| `JpaSpecificationExecutor` for transactions | Dynamic query composition for date/type/account filtering |
| Optimistic locking (`@Version`) on transactions | Concurrent edit safety for financial records |

## Deviations from Plan

1. **JacksonConfig**: Omitted `JavaTimeModule` registration — Spring Boot 4.0.6 handles date serialization via `application.yml` property instead
2. **GlobalExceptionHandler test**: Simplified from `@WebMvcTest` to direct Validator-based unit test due to Spring Boot test annotation changes

## Success Criteria Verification

- [x] API accepts/persists transactions with correct monetary precision (no rounding errors)
- [x] API pre-seeds 13 default categories (9 EXPENSE + 4 INCOME) on first startup
- [x] User can create, edit, view, and soft-delete accounts via API
- [x] Transaction dates stored/retrieved correctly without timezone shifts (`LocalDate`)
- [x] API returns proper validation errors for invalid data (400 with field-level messages)

## What's Next

Phase 2: Authentication & Authorization — JWT-based auth with registration, login, refresh token rotation, and endpoint protection. All Phase 1 endpoints will be secured behind authentication.
