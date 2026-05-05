# Project State: Personal Finance Tracker

**Last updated:** 2026-05-05

## Project Reference

- **What:** A personal finance tracking web application for managing daily income/expenses, multiple accounts, and budgets
- **Core value:** A polished, production-grade full-stack portfolio application demonstrating Java backend depth, React frontend competence, and professional engineering practices for Australian employers
- **Stack:** Spring Boot + PostgreSQL + React + Docker
- **Current focus:** Phase 1 context captured, ready for planning

## Current Position

| Field | Value |
|-------|-------|
| **Phase** | 1 — Backend Foundation & Data Model |
| **Plan** | N/A (context gathered, not yet planned) |
| **Status** | Context captured, awaiting planning |
| **Progress** | ░░░░░░░░░░░░░░░░░░░░ 0/5 phases complete |

## Roadmap Progress

```
[~] Phase 1: Backend Foundation & Data Model       (0/? — context done)
[ ] Phase 2: Authentication & Authorization         (0/?)
[ ] Phase 3: React Frontend Core                    (0/?)
[ ] Phase 4: Budgets                                (0/?)
[ ] Phase 5: Production Hardening                   (0/?)
```

## Performance Metrics

| Metric | Value |
|--------|-------|
| Requirements covered | 32/32 (100%) |
| Phases defined | 5 |
| Phases complete | 0 |
| UAT items outstanding | 0 |

## Accumulated Context

### Key Decisions

| Decision | Rationale |
|----------|-----------|
| Bottom-up build order | Database → API → Auth → UI → Budgets → Infra. Each phase produces something the next consumes |
| BigDecimal + NUMERIC(19,4) for money | Floating-point corrupts financial data; enforced from Phase 1 schema |
| Soft-delete for transactions/accounts | Preserves audit trail and referential integrity |
| DATE type for transaction dates | Prevents timezone-induced date shifts in monthly reports |
| JWT with refresh token rotation | Stateless auth with revocation support for financial data security |
| PROD-04 (responsive design) in Phase 3 | Built into frontend from day one, not retrofitted |
| API documented in Phase 5 | Swagger docs are easier to write against a stable, completed codebase |

### Todos

- (none yet)

### Blockers

- (none)

## Session Continuity

### Last Session

- **Date:** 2026-05-05
- **Activity:** Phase 1 context gathering (discuss-phase)
- **Outcome:** CONTEXT.md created with 20 decisions across API design, data seeding, validation, and soft delete
- **Resume file:** `.planning/phases/01-backend-foundation-data-model/01-CONTEXT.md`

### Next Session

- **Recommended action:** `/gsd-plan-phase 1` to plan Backend Foundation & Data Model
