# Requirements: Personal Finance Tracker

**Defined:** 2026-05-13
**Core Value:** A polished, production-grade full-stack application that demonstrates Java backend depth, React frontend competence, and professional engineering practices for Australian employers.

## v1.1.1 Requirements

### Transfer Frontend UI

Backend APIs exist (TransferController, TransferService). Frontend wiring needed.

- [x] **FIX-01**: User can create a transfer between two accounts via frontend form
- [x] **FIX-02**: User can view transfer history with linked debit/credit transactions
- [x] **FIX-03**: User can view transfer pair details (debit + credit transactions)

### Exchange Rate Frontend UI

Backend APIs exist (ExchangeRateController, ExchangeRateService). Frontend wiring needed.

- [x] **FIX-04**: User can view configured exchange rates
- [x] **FIX-05**: User can create a new exchange rate
- [x] **FIX-06**: User can update an existing exchange rate

### Dashboard API Wiring

Backend API exists (DashboardController, DashboardService). Frontend doesn't call it.

- [x] **FIX-07**: Dashboard displays total balance converted to AUD using /api/dashboard
- [x] **FIX-08**: Dashboard shows balance breakdown by currency

### Dark Mode Fixes

4 components missing dark mode CSS classes.

- [x] **FIX-09**: TransactionSearchBar renders correctly in dark mode
- [x] **FIX-10**: TransactionFilterPanel renders correctly in dark mode
- [x] **FIX-11**: ActiveFilterChips renders correctly in dark mode
- [x] **FIX-12**: ExportFieldSelector renders correctly in dark mode

### Chart Data Fixes

MonthlyBarChart uses mock random data. Click-to-filter doesn't pre-populate.

- [x] **FIX-13**: MonthlyBarChart displays real monthly income/expense data from API (current month via dashboard API; historical mock data remains — no backend endpoint for 6-month history)
- [x] **FIX-14**: Clicking pie chart segment pre-populates transaction filter from URL params

## Out of Scope

| Feature | Reason |
|---------|--------|
| New backend APIs | All backend APIs already exist from v1.1 |
| New features | This milestone only fixes deferred gaps |
| Chart unit tests | Deferred to future milestone |
| VERIFICATION.md files | Deferred to future milestone |

## Traceability

| Requirement | Phase | Status |
|-------------|-------|--------|
| FIX-01 | Phase 10 | Complete |
| FIX-02 | Phase 10 | Complete |
| FIX-03 | Phase 10 | Complete |
| FIX-04 | Phase 11 | Complete |
| FIX-05 | Phase 11 | Complete |
| FIX-06 | Phase 11 | Complete |
| FIX-07 | Phase 12 | Complete |
| FIX-08 | Phase 12 | Complete |
| FIX-09 | Phase 13 | Complete |
| FIX-10 | Phase 13 | Complete |
| FIX-11 | Phase 13 | Complete |
| FIX-12 | Phase 13 | Complete |
| FIX-13 | Phase 13 | Complete (partial — current month only) |
| FIX-14 | Phase 13 | Complete |

**Coverage:**
- v1.1.1 requirements: 14 total
- Mapped to phases: 14
- Unmapped: 0 ✅

---
*Requirements defined: 2026-05-13*
*Last updated: 2026-05-13 after initial definition*
