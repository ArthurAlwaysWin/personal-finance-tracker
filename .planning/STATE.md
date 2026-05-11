# Project State: Personal Finance Tracker

**Last updated:** 2026-05-11

## Project Reference

- **What:** A personal finance tracking web application for managing daily income/expenses, multiple accounts, and budgets
- **Core value:** A polished, production-grade full-stack portfolio application demonstrating Java backend depth, React frontend competence, and professional engineering practices for Australian employers
- **Stack:** Spring Boot + PostgreSQL + React + Docker
- **Current focus:** Phase 2 complete — Authentication & Authorization; ready for Phase 3

## Current Position

| Field | Value |
|-------|-------|
| **Phase** | 2 — Authentication & Authorization |
| **Status** | Complete |
| **Progress** | ████████░░░░░░░░░░░░ 2/5 phases built |

## Roadmap Progress

```
[✓] Phase 1: Backend Foundation & Data Model       (6/6 plans, complete)
[✓] Phase 2: Authentication & Authorization         (complete — single commit)
[ ] Phase 3: React Frontend Core                    (0/?)
[ ] Phase 4: Budgets                                (0/?)
[ ] Phase 5: Production Hardening                   (0/?)
```

## Performance Metrics

| Metric | Value |
|--------|-------|
| Requirements covered | 32/32 (100%) |
| Phases defined | 5 |
| Phases complete | 2 |
| Source files | 46 |

## Accumulated Context

### Key Decisions

| Decision | Rationale |
|----------|-----------|
| Bottom-up build order | Database → API → Auth → UI → Budgets → Infra |
| BigDecimal + NUMERIC(19,4) for money | Floating-point corrupts financial data |
| Soft-delete for transactions/accounts | Preserves audit trail and referential integrity |
| DATE type for transaction dates | Prevents timezone-induced date shifts |
| JWT with refresh token rotation | Stateless auth with revocation support (D-27..D-31) |
| BCrypt password hashing | Industry standard, Spring Security native |
| Access token 15min, refresh 7 days | Security vs UX balance for financial app |
| user_id on accounts + transactions | Data ownership — users only see their own data |
| Categories remain shared | System defaults visible to all users |
| AuthPrincipal record as security principal | Lightweight, no UserDetails overhead |
| CORS permissive for dev | Tightened in Phase 5 production hardening |

### Todos

- (none)

### Blockers

- (none)

## Session Continuity

### Last Session

- **Date:** 2026-05-11
- **Activity:** Phase 2 fully executed — JWT auth, Spring Security, user ownership
- **Outcome:** 15 new files, 3 migrations (V5-V7), all existing endpoints secured
- **Compile:** BUILD SUCCESS (46 source files)

### Next Session

- **Recommended action:** `/gsd-autonomous --from 3` — continue autonomous execution from Phase 3
- **Alternative:** `/gsd-discuss-phase 3` — Phase 3 is React Frontend Core (frontend setup needed)
