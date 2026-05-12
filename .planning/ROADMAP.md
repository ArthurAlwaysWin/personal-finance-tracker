# Roadmap: Personal Finance Tracker

**Granularity:** standard
**Created:** 2026-05-05

## Milestones

- ✅ **v1.0 MVP** — Phases 1-5 (shipped 2026-05-12)
- 🚧 **v1.1 Feature Enhancements** — Phases 6-9 (in progress)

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
<summary>🚧 v1.1 Feature Enhancements (Phases 6-9)</summary>

### Phase 6: Backend Data Enhancements
**Goal:** Extend the data model to support account transfers and multi-currency transactions
**Requirements:** ACCT-05, ACCT-05a, ACCT-05b, ACCT-05c, ACCT-06, ACCT-06a, ACCT-06b, ACCT-06c (8 total)
**Plans:** 2 (backend data model, frontend integration)
**Depends on:** Phase 1 (data model), Phase 2 (auth)
**Status:** Complete (2026-05-13)

### Phase 7: Transaction Query Enhancements
**Goal:** Add powerful search and filtering capabilities to transaction management
**Requirements:** TRAN-07, TRAN-07a, TRAN-07b, TRAN-07c, TRAN-08, TRAN-08a, TRAN-08b, TRAN-08c, TRAN-08d, TRAN-08e (10 total)
**Plans:** 2 (backend search API, frontend filter UI)
**Depends on:** Phase 3 (transaction UI)
**Status:** Complete (2026-05-13)

### Phase 8: Data Export
**Goal:** Enable users to export their financial data in standard formats
**Requirements:** DATA-01, DATA-01a, DATA-01b, DATA-01c, DATA-01d (5 total)
**Plans:** 2 (backend export API, frontend export UI)
**Depends on:** Phase 7 (filtering for export)

### Phase 9: Frontend Experience Enhancements
**Goal:** Improve visual experience with dark mode and data visualization
**Requirements:** UI-01, UI-01a, UI-01b, UI-01c, DASH-05, DASH-05a, DASH-05b, DASH-05c (8 total)
**Plans:** 2 (dark mode, dashboard charts)
**Depends on:** Phase 3 (frontend foundation), Phase 6 (multi-currency for charts)

</details>

## Progress

| Phase | Milestone | Requirements | Status | Completed |
|-------|-----------|--------------|--------|-----------|
| 1. Backend Foundation & Data Model | v1.0 | 6/6 | Complete | 2026-05-11 |
| 2. Authentication & Authorization | v1.0 | 1/1 | Complete | 2026-05-11 |
| 3. React Frontend Core | v1.0 | 7/7 | Complete | 2026-05-12 |
| 4. Budgets | v1.0 | 3/3 | Complete | 2026-05-12 |
| 5. Production Hardening | v1.0 | 4/4 | Complete | 2026-05-12 |
| 6. Backend Data Enhancements | v1.1 | 8/8 | Complete | 2026-05-13 |
| 7. Transaction Query Enhancements | v1.1 | 10/10 | Complete | 2026-05-13 |
| 8. Data Export | v1.1 | 5/5 | Complete | 2026-05-13 |
| 9. Frontend Experience Enhancements | v1.1 | 0/8 | Planned | — |

## Phase Success Criteria

### Phase 6: Backend Data Enhancements
1. User can transfer funds between two accounts and see linked debit/credit transactions
2. Transfer history page shows paired transactions with source/destination clearly labeled
3. Account balances remain consistent after transfers (no money created/lost)
4. User can set currency for each account (AUD, CNY, USD, EUR, GBP)
5. Dashboard displays total balance converted to primary currency (AUD)

### Phase 7: Transaction Query Enhancements
1. User can type in search box and see results update within 300ms
2. Matching text is highlighted in search results
3. User can filter by category, account, amount range, and date range simultaneously
4. Active filters display as removable chips above the transaction list
5. Combined filters produce correct intersection results

### Phase 8: Data Export
1. User can download CSV file with all visible transactions
2. User can download JSON file with structured transaction data
3. Export respects current date range and filter selections
4. User can select which fields to include before export
5. Exported file opens correctly in Excel (CSV) or code editor (JSON)

### Phase 9: Frontend Experience Enhancements
1. User can toggle dark mode and preference persists across sessions
2. All pages render correctly in both light and dark themes
3. Dashboard shows category breakdown pie chart for current month
4. Dashboard shows monthly income/expense bar chart for last 6 months
5. Charts are responsive and readable on mobile devices
