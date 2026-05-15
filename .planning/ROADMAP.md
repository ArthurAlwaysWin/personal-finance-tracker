# Roadmap: Personal Finance Tracker

**Granularity:** standard
**Created:** 2026-05-05

## Milestones

- ✅ **v1.0 MVP** — Phases 1-5 (shipped 2026-05-12)
- ✅ **v1.1 Feature Enhancements** — Phases 6-9 (shipped 2026-05-13)
- ✅ **v1.1.1 Deferred Items Fix** — Phases 10-13 (shipped 2026-05-15)
- 🚧 **v1.2 Quality Polish** — Phases 14-17 (in progress)

## Phases

<details>
<summary>✅ v1.0 MVP (Phases 1-5) — SHIPPED 2026-05-12</summary>

- [x] Phase 1: Backend Foundation & Data Model (6/6 plans) — completed 2026-05-11
- [x] Phase 2: Authentication & Authorization (single commit) — completed 2026-05-11
- [x] Phase 3: React Frontend Core (7/7 plans) — completed 2026-05-12
- [x] Phase 4: Budgets (3/3 plans) — completed 2026-05-12
- [x] Phase 5: Production Hardening (4/4 plans) — completed 2026-05-12

</details>

<details>
<summary>✅ v1.1 Feature Enhancements (Phases 6-9) — SHIPPED 2026-05-13</summary>

- [x] Phase 6: Backend Data Enhancements (3/3 plans) — completed 2026-05-13
- [x] Phase 7: Transaction Query Enhancements (2/2 plans) — completed 2026-05-13
- [x] Phase 8: Data Export (2/2 plans) — completed 2026-05-13
- [x] Phase 9: Frontend Experience Enhancements (2/2 plans) — completed 2026-05-13

</details>

<details>
<summary>✅ v1.1.1 Deferred Items Fix (Phases 10-13) — SHIPPED 2026-05-15</summary>

- [x] Phase 10: Transfer Frontend UI (3/3 plans) — completed 2026-05-15
- [x] Phase 11: Exchange Rate Frontend UI (3/3 plans) — completed 2026-05-15
- [x] Phase 12: Dashboard API Wiring (2/2 plans) — completed 2026-05-15
- [x] Phase 13: Dark Mode & Chart Fixes (2/2 plans) — completed 2026-05-15

</details>

<details open>
<summary>🚧 v1.2 Quality Polish (Phases 14-17)</summary>

- [x] **Phase 14: Fix Build Errors** — Resolve all TypeScript compilation errors — completed 2026-05-15
- [x] **Phase 15: Chart Component Tests** — Add unit tests for chart and dashboard components — completed 2026-05-15
- [x] **Phase 16: Documentation** — Write README with setup guide and architecture overview — completed 2026-05-15
- [x] **Phase 17: Error Handling** — Add React ErrorBoundary for graceful error recovery — completed 2026-05-15

</details>

### Phase 14: Fix Build Errors
**Goal**: `npm run build` completes with zero errors
**Depends on**: Nothing
**Requirements**: BUILD-01, BUILD-02
**Success Criteria** (what must be TRUE):
  1. `npm run build` exits with code 0
  2. No TypeScript type errors in any source file
**Plans**: TBD

### Phase 15: Chart Component Tests
**Goal**: Chart and dashboard components have unit test coverage
**Depends on**: Phase 14 (build must pass first)
**Requirements**: TEST-01, TEST-02, TEST-03, TEST-04
**Success Criteria** (what must be TRUE):
  1. CategoryPieChart tests pass (render, empty, click)
  2. MonthlyBarChart tests pass (render, empty, loading)
  3. BalanceCard tests pass (display, loading)
  4. BalanceBreakdownCard tests pass (render, empty)
**Plans**: TBD

### Phase 16: Documentation
**Goal**: Professional README for employers reviewing the repository
**Depends on**: Nothing
**Requirements**: DOC-01, DOC-02, DOC-03
**Success Criteria** (what must be TRUE):
  1. README.md has project overview, tech stack, and feature list
  2. Quick start section covers Docker Compose and manual setup
  3. Architecture overview explains system design
**Plans**: TBD

### Phase 17: Error Handling
**Goal**: App catches render errors gracefully instead of white-screening
**Depends on**: Nothing
**Requirements**: ERR-01, ERR-02
**Success Criteria** (what must be TRUE):
  1. ErrorBoundary wraps the app root
  2. Error boundary shows friendly fallback with retry button
**Plans**: TBD

## Progress

| Phase | Milestone | Plans | Status | Completed |
|-------|-----------|-------|--------|-----------|
| 1. Backend Foundation & Data Model | v1.0 | 6/6 | Complete | 2026-05-11 |
| 2. Authentication & Authorization | v1.0 | 1/1 | Complete | 2026-05-11 |
| 3. React Frontend Core | v1.0 | 7/7 | Complete | 2026-05-12 |
| 4. Budgets | v1.0 | 3/3 | Complete | 2026-05-12 |
| 5. Production Hardening | v1.0 | 4/4 | Complete | 2026-05-12 |
| 6. Backend Data Enhancements | v1.1 | 3/3 | Complete | 2026-05-13 |
| 7. Transaction Query Enhancements | v1.1 | 2/2 | Complete | 2026-05-13 |
| 8. Data Export | v1.1 | 2/2 | Complete | 2026-05-13 |
| 9. Frontend Experience Enhancements | v1.1 | 2/2 | Complete | 2026-05-13 |
| 10. Transfer Frontend UI | v1.1.1 | 3/3 | Complete | 2026-05-15 |
| 11. Exchange Rate Frontend UI | v1.1.1 | 3/3 | Complete | 2026-05-15 |
| 12. Dashboard API Wiring | v1.1.1 | 2/2 | Complete | 2026-05-15 |
| 13. Dark Mode & Chart Fixes | v1.1.1 | 2/2 | Complete | 2026-05-15 |
| 14. Fix Build Errors | v1.2 | 1/1 | Complete | 2026-05-15 |
| 15. Chart Component Tests | v1.2 | 1/1 | Complete | 2026-05-15 |
| 16. Documentation | v1.2 | 1/1 | Complete | 2026-05-15 |
| 17. Error Handling | v1.2 | 1/1 | Complete | 2026-05-15 |
