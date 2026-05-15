# Project State: Personal Finance Tracker

**Last updated:** 2026-05-15 (Phase 12 complete)

## Project Reference

- **What:** A personal finance tracking web application for managing daily income/expenses, multiple accounts, budgets, transfers, and multi-currency transactions
- **Core value:** A polished, production-grade full-stack portfolio application demonstrating Java backend depth, React frontend competence, and professional engineering practices for Australian employers
- **Stack:** Spring Boot + PostgreSQL + React + Docker + Recharts
- **Current focus:** v1.1.1 Deferred Items Fix — wiring frontend to existing backend APIs

## Current Position

| Field | Value |
|-------|-------|
| **Milestone** | v1.1.1 Deferred Items Fix |
| **Status** | Phase 12 complete — proceeding to Phase 13 |
| **Progress** | ████████░░ 75% |

## Roadmap Progress

```
[x] Phase 1-5: v1.0 MVP (shipped 2026-05-12)
[x] Phase 6-9: v1.1 Feature Enhancements (shipped 2026-05-13)
[x] Phase 10: Transfer Frontend UI (completed 2026-05-15)
[x] Phase 11: Exchange Rate Frontend UI (completed 2026-05-15)
[x] Phase 12: Dashboard API Wiring (completed 2026-05-15)
[ ] Phase 13: Dark Mode & Chart Fixes (not started)
```

## Performance Metrics

| Metric | Value |
|--------|-------|
| Total requirements | 63/63 shipped |
| Backend source files | 70+ |
| Frontend source files | 65+ |
| Test files | 104+ tests |

## Accumulated Context

### Key Decisions

| Decision | Rationale | Outcome |
|----------|-----------|---------|
| Bottom-up build order | Database → API → Auth → UI → Budgets → Infra | ✅ v1.0 |
| BigDecimal + NUMERIC(19,4) for money | Floating-point corrupts financial data | ✅ v1.0 |
| JPA Specification for dynamic queries | Flexible, type-safe filter composition | ✅ v1.1 |
| Recharts for charting | Lightweight, React-native, good docs | ✅ v1.1 |

### Technical Debt

- Phase 2 missing formal PLAN.md and SUMMARY.md artifacts
- Phase 4 missing 04-02-SUMMARY.md
- Phase 5 missing 05-02-SUMMARY.md and 05-03-SUMMARY.md
- No VERIFICATION.md files for any phase

### Todos

- (none)

### Blockers

- (none)

## Session Continuity

### Last Session

- **Date:** 2026-05-15
- **Activity:** Phase 12 Dashboard API Wiring — complete
- **Outcome:** Dashboard now uses /api/dashboard for real multi-currency balance, new BalanceBreakdownCard shows currency breakdown

### Next Session

- **Recommended action:** Proceed to Phase 13: Dark Mode & Chart Fixes
- **Status:** Ready to plan Phase 13
