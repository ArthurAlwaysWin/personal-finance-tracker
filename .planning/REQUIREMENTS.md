# Requirements: Personal Finance Tracker

**Defined:** 2026-05-05
**Core Value:** A polished, production-grade full-stack application that demonstrates Java backend depth, React frontend competence, and professional engineering practices.

## v1 Requirements

Requirements for initial release. Each maps to roadmap phases.

### Authentication

- [ ] **AUTH-01**: User can register with username/email and password
- [ ] **AUTH-02**: User can login with credentials and receive a JWT token
- [ ] **AUTH-03**: User session persists with JWT refresh token rotation
- [ ] **AUTH-04**: User can logout (token revoked on server side)
- [ ] **AUTH-05**: All financial data endpoints are protected (401 for unauthenticated requests)

### Accounts

- [ ] **ACCT-01**: User can create financial accounts (bank card, Alipay, WeChat, cash, etc.)
- [ ] **ACCT-02**: User can edit account name, type, initial balance, and currency
- [ ] **ACCT-03**: User can delete accounts (soft-delete to preserve transaction history)
- [ ] **ACCT-04**: User can view all accounts with current balances

### Categories

- [ ] **CATG-01**: System pre-seeds default categories (Food, Transport, Housing, Entertainment, etc.)
- [ ] **CATG-02**: User can create custom income and expense categories
- [ ] **CATG-03**: User can edit and delete custom categories
- [ ] **CATG-04**: User can view category tree grouped by type (income / expense)

### Transactions

- [ ] **TRAN-01**: User can record an income transaction with amount, category, account, date, and notes
- [ ] **TRAN-02**: User can record an expense transaction with amount, category, account, date, and notes
- [ ] **TRAN-03**: User can edit their own transactions (with audit trail)
- [ ] **TRAN-04**: User can delete their own transactions (soft-delete)
- [ ] **TRAN-05**: User can view transaction list with date-range filtering
- [ ] **TRAN-06**: All monetary amounts use exact numeric types (BigDecimal / NUMERIC(19,4)), never floating-point

### Budgets

- [ ] **BUDG-01**: User can set a monthly budget limit per category
- [ ] **BUDG-02**: User can view budget progress with spent-vs-remaining indicators
- [ ] **BUDG-03**: User receives visual alert when spending exceeds 80% and 100% of budget

### Dashboard

- [ ] **DASH-01**: User sees total balance across all accounts on landing page
- [ ] **DASH-02**: User sees current month income vs expense summary
- [ ] **DASH-03**: User sees recent transactions (last 10)
- [ ] **DASH-04**: User sees top spending categories for current month

### API Documentation

- [ ] **APID-01**: All REST endpoints are documented with Swagger/OpenAPI
- [ ] **APID-02**: Swagger UI is accessible at `/swagger-ui.html`

### Production Readiness

- [ ] **PROD-01**: Application is Docker containerized (`docker compose up` runs full stack)
- [ ] **PROD-02**: Backend has unit and integration tests with meaningful coverage
- [ ] **PROD-03**: CI/CD pipeline runs build, test, and lint on push
- [ ] **PROD-04**: Responsive design works on mobile and desktop viewports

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
| AUTH-01 | Pending | Pending |
| AUTH-02 | Pending | Pending |
| AUTH-03 | Pending | Pending |
| AUTH-04 | Pending | Pending |
| AUTH-05 | Pending | Pending |
| ACCT-01 | Pending | Pending |
| ACCT-02 | Pending | Pending |
| ACCT-03 | Pending | Pending |
| ACCT-04 | Pending | Pending |
| CATG-01 | Pending | Pending |
| CATG-02 | Pending | Pending |
| CATG-03 | Pending | Pending |
| CATG-04 | Pending | Pending |
| TRAN-01 | Pending | Pending |
| TRAN-02 | Pending | Pending |
| TRAN-03 | Pending | Pending |
| TRAN-04 | Pending | Pending |
| TRAN-05 | Pending | Pending |
| TRAN-06 | Pending | Pending |
| BUDG-01 | Pending | Pending |
| BUDG-02 | Pending | Pending |
| BUDG-03 | Pending | Pending |
| DASH-01 | Pending | Pending |
| DASH-02 | Pending | Pending |
| DASH-03 | Pending | Pending |
| DASH-04 | Pending | Pending |
| APID-01 | Pending | Pending |
| APID-02 | Pending | Pending |
| PROD-01 | Pending | Pending |
| PROD-02 | Pending | Pending |
| PROD-03 | Pending | Pending |
| PROD-04 | Pending | Pending |

**Coverage:**
- v1 requirements: 32 total
- Mapped to phases: 0
- Unmapped: 32 ⚠️

---
*Requirements defined: 2026-05-05*
*Last updated: 2026-05-05 after initial definition*
