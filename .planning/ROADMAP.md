# Roadmap: Personal Finance Tracker

**Granularity:** standard
**Created:** 2026-05-05

## Milestones

- ✅ **v1.0 MVP** — Phases 1-5 (shipped 2026-05-12)
- ✅ **v1.1 Feature Enhancements** — Phases 6-9 (shipped 2026-05-13)
- 🚧 **v1.1.1 Deferred Items Fix** — Phases 10-13 (in progress)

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

<details open>
<summary>🚧 v1.1.1 Deferred Items Fix (Phases 10-13)</summary>

- [x] **Phase 10: Transfer Frontend UI** — Wire transfer creation, history, and pair views to existing backend — completed 2026-05-15
- [x] **Phase 11: Exchange Rate Frontend UI** — Build exchange rate management page — completed 2026-05-15
- [x] **Phase 12: Dashboard API Wiring** — Connect dashboard to /api/dashboard for real multi-currency data — completed 2026-05-15
- [x] **Phase 13: Dark Mode & Chart Fixes** — Fix 4 components' dark mode + real chart data + click-to-filter — completed 2026-05-15

</details>

### Phase 10: Transfer Frontend UI
**Goal**: Users can create transfers and view transfer history from the frontend
**Depends on**: Nothing (backend APIs already exist)
**Requirements**: FIX-01, FIX-02, FIX-03
**Success Criteria** (what must be TRUE):
  1. User can open a transfer form, select source/destination accounts, enter amount, and submit — transfer appears in both accounts' transaction lists
  2. User can navigate to a transfer history page and see all transfers with linked debit/credit transaction pairs
  3. User can click a transfer to view its pair details (debit + credit transactions side by side)
**Plans**: TBD

### Phase 11: Exchange Rate Frontend UI
**Goal**: Users can manage exchange rates through the frontend
**Depends on**: Nothing (backend APIs already exist)
**Requirements**: FIX-04, FIX-05, FIX-06
**Success Criteria** (what must be TRUE):
  1. User can navigate to an exchange rates page and see all configured rates in a table
  2. User can create a new exchange rate (source currency, target currency, rate) via a form
  3. User can edit an existing exchange rate's value and save the change
**Plans**: 3/3 complete

### Phase 12: Dashboard API Wiring
**Goal**: Dashboard shows real multi-currency balance data from the backend
**Depends on**: Nothing (backend API already exists)
**Requirements**: FIX-07, FIX-08
**Success Criteria** (what must be TRUE):
  1. Dashboard displays total balance converted to AUD using /api/dashboard response (not local calculation)
  2. Dashboard shows balance breakdown by currency (each currency's total displayed separately)
**Plans**: 2/2 complete

### Phase 13: Dark Mode & Chart Fixes
**Goal**: All components render correctly in dark mode and charts display real data
**Depends on**: Nothing (CSS + data wiring fixes)
**Requirements**: FIX-09, FIX-10, FIX-11, FIX-12, FIX-13, FIX-14
**Success Criteria** (what must be TRUE):
  1. TransactionSearchBar, TransactionFilterPanel, ActiveFilterChips, and ExportFieldSelector display correct colors in dark mode (no white backgrounds, unreadable text, or missing contrast)
  2. MonthlyBarChart shows real monthly income/expense data from the API instead of random mock data
  3. Clicking a pie chart segment navigates to the transactions page with the category filter pre-populated
**Plans**: 2/2 complete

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
