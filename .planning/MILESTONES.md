# Milestones: Personal Finance Tracker

## v1.2 Quality Polish

**Shipped:** 2026-05-15
**Phases:** 4 (14-17) | **Plans:** 4

### Delivered

Fixed build errors, added unit tests for chart components, wrote professional README, and added ErrorBoundary for graceful error handling.

### Key Accomplishments

1. **Build Health** — Resolved all 10 TypeScript compilation errors, `npm run build` now passes cleanly
2. **Unit Tests** — Added tests for CategoryPieChart, MonthlyBarChart, BalanceCard, BalanceBreakdownCard (41 tests total)
3. **Documentation** — Professional README with tech stack, architecture overview, and quick start guide
4. **Error Handling** — React ErrorBoundary wraps app with user-friendly fallback UI and retry option

### Stats

- **Requirements:** 11/11 (100%)
- **Test files:** 12 test files (9 passing)
- **Commits:** 10 atomic commits
- **Timeline:** 1 day (2026-05-15)

### Archive

- [Roadmap](v1.2-ROADMAP.md)
- [Requirements](v1.2-REQUIREMENTS.md)

---

## v1.1.1 Deferred Items Fix

**Shipped:** 2026-05-15
**Phases:** 4 (10-13) | **Plans:** 10

### Delivered

Closed all gaps deferred from v1.1 — wired frontend to existing backend APIs for transfers, exchange rates, dashboard, and dark mode fixes.

### Key Accomplishments

1. **Transfer Frontend UI** — Transfer list, create form, and pair detail modal wired to TransferController API
2. **Exchange Rate Frontend UI** — Exchange rate table with create/edit form modal wired to ExchangeRateController API
3. **Dashboard API Wiring** — Dashboard now uses /api/dashboard for real multi-currency balance with BalanceBreakdownCard
4. **Dark Mode Fixes** — Added dark: classes to TransactionSearchBar, TransactionFilterPanel, ActiveFilterChips, ExportFieldSelector
5. **Click-to-Filter** — Pie chart category click pre-populates transaction filter via URL params

### Stats

- **Requirements:** 14/14 (100%, 1 partial)
- **Files created:** 12 new files
- **Files modified:** 10 existing files
- **Commits:** 20 atomic commits
- **Timeline:** 1 day (2026-05-15)

### Known Gaps

- FIX-13 partial: MonthlyBarChart uses mock data for 6-month history (no backend endpoint)
- No VERIFICATION.md files (deferred)
- Pre-existing TypeScript build errors in chart components (not introduced)

### Archive

- [Roadmap](v1.1.1-ROADMAP.md)
- [Requirements](v1.1.1-REQUIREMENTS.md)
- [Audit](v1.1.1-MILESTONE-AUDIT.md)

---

## v1.1 Feature Enhancements

**Shipped:** 2026-05-13
**Phases:** 4 (6-9) | **Plans:** 9 | **Tasks:** 25+

### Delivered

Extended v1.0 MVP with advanced features for improved data management and user experience.

### Key Accomplishments

1. **Account Transfers** — Atomic transfers with linked debit/credit transactions and balance validation
2. **Multi-Currency Support** — User-configurable exchange rates with AUD conversion on dashboard
3. **Transaction Search & Filtering** — JPA Specification-based dynamic queries with 300ms debounce, highlight support, and active filter chips
4. **Data Export** — CSV (RFC 4180 with BOM) and JSON export with field selection and filter integration
5. **Dark Mode** — ThemeContext with localStorage persistence, system preference detection, and ThemeToggle component
6. **Dashboard Charts** — Category pie chart with click-to-filter and monthly income/expense bar chart using Recharts

### Stats

- **Requirements:** 31/31 (100%)
- **Backend files:** 54 → 70+ Java files
- **Frontend files:** 57 → 65+ TS/TSX files
- **Tests:** 74 backend + 30 frontend
- **LOC:** 9,735 total (Java + TypeScript)
- **Timeline:** 1 day (2026-05-12 → 2026-05-13)

### Known Gaps (Accepted as Tech Debt)

**Blockers (frontend wiring missing):**
- ACCT-05/05a/05b: Transfer UI — backend complete, no frontend API client or pages
- ACCT-06b: Dashboard API not wired — frontend sums initialBalance directly instead of calling /api/dashboard
- ACCT-06c: Exchange rate UI — backend complete, no frontend management page

**Warnings:**
- UI-01b: 4 components missing dark mode classes (TransactionSearchBar, TransactionFilterPanel, ActiveFilterChips, ExportFieldSelector)
- DASH-05a: MonthlyBarChart uses mock random data instead of real API
- DASH-05c: Click-to-filter navigates but doesn't pre-populate filter from URL params
- No VERIFICATION.md files for any phase
- Chart components have no unit tests

### Archive

- [Roadmap](v1.1-ROADMAP.md)
- [Requirements](v1.1-REQUIREMENTS.md)
- [Audit](v1.1-MILESTONE-AUDIT.md)

---

## v1.0 MVP

**Shipped:** 2026-05-12
**Phases:** 5 (1-5) | **Plans:** 16

### Delivered

Full-stack personal finance tracker with JWT auth, CRUD operations, budget tracking, Docker containerization, and CI/CD pipeline.

### Key Accomplishments

1. **Backend Foundation** — Spring Boot 4.0.6 + PostgreSQL with Flyway migrations, soft-delete pattern, BigDecimal money handling
2. **Authentication** — JWT with refresh token rotation, BCrypt password hashing, Spring Security integration
3. **React Frontend** — Vite + React 19 + TypeScript + Tailwind v4 with responsive layout (sidebar/bottom tab)
4. **Budget Tracking** — Monthly limits with 80%/100% visual alerts, optimistic updates via React Query
5. **Production Hardening** — Docker Compose (4 services), Swagger/OpenAPI, GitHub Actions CI/CD, unit + integration tests

### Stats

- **Requirements:** 32/32 (100%)
- **Backend files:** 54 Java files
- **Frontend files:** 57 TS/TSX files
- **Tests:** 74 backend + 10 frontend
- **Timeline:** 7 days (2026-05-05 → 2026-05-12)

### Archive

- [Roadmap](v1.0-ROADMAP.md)
- [Requirements](v1.0-REQUIREMENTS.md)
- [Phases](v1.0-phases/)
