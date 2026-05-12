# Requirements: Personal Finance Tracker

**Defined:** 2026-05-05
**Core Value:** A polished, production-grade full-stack application that demonstrates Java backend depth, React frontend competence, and professional engineering practices.
**Status:** v1.0 COMPLETE — 32/32 requirements shipped (2026-05-12)

## v1 Requirements — SHIPPED

### Authentication

- [x] **AUTH-01**: User can register with username/email and password — Phase 2
- [x] **AUTH-02**: User can login with credentials and receive a JWT token — Phase 2
- [x] **AUTH-03**: User session persists with JWT refresh token rotation — Phase 2
- [x] **AUTH-04**: User can logout (token revoked on server side) — Phase 2
- [x] **AUTH-05**: All financial data endpoints are protected (401 for unauthenticated requests) — Phase 2

### Accounts

- [x] **ACCT-01**: User can create financial accounts (bank card, Alipay, WeChat, cash, etc.) — Phase 1
- [x] **ACCT-02**: User can edit account name, type, initial balance, and currency — Phase 1
- [x] **ACCT-03**: User can delete accounts (soft-delete to preserve transaction history) — Phase 1
- [x] **ACCT-04**: User can view all accounts with current balances — Phase 1

### Categories

- [x] **CATG-01**: System pre-seeds default categories (Food, Transport, Housing, Entertainment, etc.) — Phase 1
- [x] **CATG-02**: User can create custom income and expense categories — Phase 1
- [x] **CATG-03**: User can edit and delete custom categories — Phase 1
- [x] **CATG-04**: User can view category tree grouped by type (income / expense) — Phase 1

### Transactions

- [x] **TRAN-01**: User can record an income transaction with amount, category, account, date, and notes — Phase 1
- [x] **TRAN-02**: User can record an expense transaction with amount, category, account, date, and notes — Phase 1
- [x] **TRAN-03**: User can edit their own transactions (with audit trail) — Phase 1
- [x] **TRAN-04**: User can delete their own transactions (soft-delete) — Phase 1
- [x] **TRAN-05**: User can view transaction list with date-range filtering — Phase 1
- [x] **TRAN-06**: All monetary amounts use exact numeric types (BigDecimal / NUMERIC(19,4)), never floating-point — Phase 1

### Budgets

- [x] **BUDG-01**: User can set a monthly budget limit per category — Phase 4
- [x] **BUDG-02**: User can view budget progress with spent-vs-remaining indicators — Phase 4
- [x] **BUDG-03**: User receives visual alert when spending exceeds 80% and 100% of budget — Phase 4

### Dashboard

- [x] **DASH-01**: User sees total balance across all accounts on landing page — Phase 3
- [x] **DASH-02**: User sees current month income vs expense summary — Phase 3
- [x] **DASH-03**: User sees recent transactions (last 10) — Phase 3
- [x] **DASH-04**: User sees top spending categories for current month — Phase 3

### API Documentation

- [x] **APID-01**: All REST endpoints are documented with Swagger/OpenAPI — Phase 5
- [x] **APID-02**: Swagger UI is accessible at `/swagger-ui.html` — Phase 5

### Production Readiness

- [x] **PROD-01**: Application is Docker containerized (`docker compose up` runs full stack) — Phase 5
- [x] **PROD-02**: Backend has unit and integration tests with meaningful coverage — Phase 5
- [x] **PROD-03**: CI/CD pipeline runs build, test, and lint on push — Phase 5
- [x] **PROD-04**: Responsive design works on mobile and desktop viewports — Phase 3

## v2 Requirements

Deferred to future release. Tracked but not in current roadmap.

### Accounts

- **ACCT-05**: User can create account transfers with linked tracking (paired transactions)
- **ACCT-06**: Multi-currency support with AUD/CNY conversion

### Transactions

- **TRAN-07**: Full-text search across transaction descriptions
- **TRAN-08**: Advanced filtering by category, account, amount range
- **TRAN-09**: Quick-entry workflow with autocomplete and "add similar"

### Budgets

- **BUDG-04**: Budget progress bar visualization with color thresholds
- **BUDG-05**: Month-over-month budget comparison views

### Dashboard

- **DASH-05**: Basic charts (pie/bar) for category breakdown
- **DASH-06**: Period-over-period comparison (this month vs last)

### Data

- **DATA-01**: Data export to CSV and JSON
- **DATA-02**: File import (CSV, OFX)

### UI

- **UI-01**: Dark mode toggle
- **UI-02**: PWA support (offline cache, Add to Home Screen)

## Out of Scope

| Feature | Reason |
|---------|--------|
| Bank API integration / auto-sync | Third-party dependency (Plaid/Yodlee), massive scope, not portfolio-relevant |
| Investment portfolio tracking | Requires real-time market data, unrelated to core CRUD portfolio goals |
| Multi-user / household sharing | Adds RBAC complexity, explicitly excluded per PROJECT.md |
| Native iOS/Android apps | Separate tech stack, contradicts Java/React portfolio focus |
| AI-powered spending insights | LLM integration adds cost and unpredictability, minimal portfolio value |
| Bill payment / ACH | Regulatory complexity (PCI), different product domain entirely |
| Receipt scanning / OCR | Expensive APIs, complex image handling pipeline |
| Push notifications | Requires WebSocket + FCM/APNs infrastructure |
| Credit score monitoring | Requires bureau API integration, unrelated to budget tracking |

## Traceability

| Requirement | Phase | Status |
|-------------|-------|--------|
| AUTH-01 | Phase 2 | ✅ Complete |
| AUTH-02 | Phase 2 | ✅ Complete |
| AUTH-03 | Phase 2 | ✅ Complete |
| AUTH-04 | Phase 2 | ✅ Complete |
| AUTH-05 | Phase 2 | ✅ Complete |
| ACCT-01 | Phase 1 | ✅ Complete |
| ACCT-02 | Phase 1 | ✅ Complete |
| ACCT-03 | Phase 1 | ✅ Complete |
| ACCT-04 | Phase 1 | ✅ Complete |
| CATG-01 | Phase 1 | ✅ Complete |
| CATG-02 | Phase 1 | ✅ Complete |
| CATG-03 | Phase 1 | ✅ Complete |
| CATG-04 | Phase 1 | ✅ Complete |
| TRAN-01 | Phase 1 | ✅ Complete |
| TRAN-02 | Phase 1 | ✅ Complete |
| TRAN-03 | Phase 1 | ✅ Complete |
| TRAN-04 | Phase 1 | ✅ Complete |
| TRAN-05 | Phase 1 | ✅ Complete |
| TRAN-06 | Phase 1 | ✅ Complete |
| BUDG-01 | Phase 4 | ✅ Complete |
| BUDG-02 | Phase 4 | ✅ Complete |
| BUDG-03 | Phase 4 | ✅ Complete |
| DASH-01 | Phase 3 | ✅ Complete |
| DASH-02 | Phase 3 | ✅ Complete |
| DASH-03 | Phase 3 | ✅ Complete |
| DASH-04 | Phase 3 | ✅ Complete |
| APID-01 | Phase 5 | ✅ Complete |
| APID-02 | Phase 5 | ✅ Complete |
| PROD-01 | Phase 5 | ✅ Complete |
| PROD-02 | Phase 5 | ✅ Complete |
| PROD-03 | Phase 5 | ✅ Complete |
| PROD-04 | Phase 3 | ✅ Complete |

**Coverage:**
- v1 requirements: 32 total
- Shipped: 32 (100%)
- Mapped to phases: 32
- Unmapped: 0 ✓

---
*Requirements defined: 2026-05-05*
*Last updated: 2026-05-12 — v1.0 milestone complete (32/32 shipped)*
