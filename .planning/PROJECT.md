# Personal Finance Tracker

## What This Is

A personal finance tracking web application for managing daily income/expenses, multiple accounts, budgets, transfers, and multi-currency transactions. Full-stack portfolio project built with Java Spring Boot + React, demonstrating professional engineering practices for the Australian job market.

## Core Value

A polished, production-grade full-stack application that demonstrates Java backend depth, React frontend competence, and professional engineering practices — serving as compelling evidence of capability for Australian employers.

## Current Milestone: v1.2 Quality Polish

**Goal:** Fix build errors, add missing tests, write README — make the project employer-ready.

**Target features:**
- Fix TypeScript build errors
- Add unit tests for chart components
- Write professional README
- Add React ErrorBoundary

## Current State

**Shipped:** v1.1.1 Deferred Items Fix (2026-05-15)
**Stack:** Spring Boot 4.0.6 + PostgreSQL + React 19 + TypeScript + Tailwind CSS v4 + Docker + Recharts
**Codebase:** 70+ backend Java files, 65+ frontend TS/TSX files, 104+ tests
**Requirements:** 77/77 v1.0 + v1.1 + v1.1.1 requirements complete (100%)

### What's Working

- Full CRUD for categories, accounts, and transactions via REST API
- JWT authentication with refresh token rotation
- React SPA with dashboard, transaction management, account/category CRUD
- Monthly budget tracking with real-time progress updates and visual alerts
- Account transfers with linked debit/credit transactions
- Multi-currency support with user-configurable exchange rates (AUD, CNY, USD, EUR, GBP)
- Transaction search with 300ms debounce and text highlighting
- Advanced filtering by category, account, amount range, date range with active filter chips
- Data export to CSV (RFC 4180) and JSON with field selection
- Dark mode with system preference detection and localStorage persistence
- Dashboard charts: category pie chart and monthly income/expense bar chart
- Transfer frontend UI with create form, list page, and pair detail modal
- Exchange rate management page with create/edit functionality
- Dashboard wired to /api/dashboard for real multi-currency balance data
- Click-to-filter from pie chart to transaction list with URL params
- Docker Compose single-command startup (backend + frontend + nginx + postgres)
- Swagger/OpenAPI documentation at /swagger-ui.html
- GitHub Actions CI/CD pipeline with quality gates
- Responsive design (sidebar on desktop, bottom tab on mobile)

### Known Technical Debt

- Phase 2 missing formal PLAN.md and SUMMARY.md artifacts (code exists)
- Phase 4 missing 04-02-SUMMARY.md, Phase 5 missing 05-02/05-03-SUMMARY.md
- No VERIFICATION.md files for any phase
- MonthlyBarChart uses mock data for 6-month history (no backend endpoint)
- Chart components have no unit tests
- Pre-existing TypeScript build errors in chart components (Recharts type issues)

## Requirements

### Validated

- ✓ User can register, login, logout with JWT auth — v1.0
- ✓ CRUD for accounts, categories, transactions — v1.0
- ✓ Monthly budget limits with 80%/100% visual alerts — v1.0
- ✓ Dashboard with balance, income/expense, recent transactions, top categories — v1.0
- ✓ All monetary amounts use BigDecimal / NUMERIC(19,4) — v1.0
- ✓ Docker containerized with single-command startup — v1.0
- ✓ Swagger/OpenAPI API documentation — v1.0
- ✓ CI/CD pipeline with build, test, lint — v1.0
- ✓ Responsive design for mobile and desktop — v1.0
- ✓ Account transfers with linked tracking — v1.1
- ✓ Multi-currency support with AUD/CNY conversion — v1.1
- ✓ Full-text search across transaction descriptions — v1.1
- ✓ Advanced filtering by category, account, amount range — v1.1
- ✓ Data export to CSV and JSON — v1.1
- ✓ Dark mode toggle — v1.1
- ✓ Basic charts (pie/bar) for category breakdown — v1.1
- ✓ Transfer frontend UI (create, list, pair detail) — v1.1.1
- ✓ Exchange rate frontend UI (list, create, edit) — v1.1.1
- ✓ Dashboard API wiring for real multi-currency data — v1.1.1
- ✓ Dark mode classes for TransactionSearchBar, TransactionFilterPanel, ActiveFilterChips, ExportFieldSelector — v1.1.1
- ✓ Click-to-filter URL param pre-population — v1.1.1

### Active

- [ ] Fix TypeScript build errors (Recharts type issues)
- [ ] Add unit tests for chart and dashboard components
- [ ] Write README with setup guide and architecture overview
- [ ] Add React ErrorBoundary for graceful error handling

### Out of Scope

- Mobile app — web-first, React responsive design as initial platform
- Multi-user / team accounting — single user only for portfolio scope
- Bank API integration — manual entry only, avoids third-party complexity
- Investment portfolio tracking — requires real-time market data
- AI-powered spending insights — LLM integration adds cost and unpredictability
- Real-time exchange rates — requires third-party API, adds cost
- Export to PDF — CSV/JSON sufficient, PDF adds complexity
- Historical monthly chart data — requires new backend endpoint for 6-month aggregation

## Context

- **Purpose:** Portfolio project to demonstrate Java full-stack capability for Sydney developer roles
- **Target employers:** Australian companies hiring Java backend or full-stack developers
- **Quality bar:** Must meet professional standards — clean code, comprehensive tests, proper CI/CD, production-grade configuration
- **Timeline:** v1.0 completed in 7 days (2026-05-05 → 2026-05-12), v1.1 in 1 day (2026-05-12 → 2026-05-13), v1.1.1 in 1 day (2026-05-15)

## Constraints

- **Tech stack:** Spring Boot backend, PostgreSQL database, React frontend — non-negotiable
- **Platform:** Web application, responsive design
- **Language:** Java for backend, TypeScript/JavaScript for frontend
- **Quality:** Must include tests, Docker, CI/CD, API documentation
- **Budget:** Self-hosted; zero cloud service costs for MVP

## Key Decisions

| Decision | Rationale | Outcome |
|----------|-----------|---------|
| Spring Boot + PostgreSQL + React | User's chosen stack for Sydney job market positioning | ✅ v1.0 Shipped |
| JWT + Spring Security for auth | Industry standard, demonstrates security competence | ✅ v1.0 Shipped |
| Docker containerization | Shows DevOps awareness, expected by Australian employers | ✅ v1.0 Shipped |
| Manual transaction entry (no bank sync) | Avoids third-party API complexity for portfolio scope | ✅ v1.0 Shipped |
| BigDecimal + NUMERIC(19,4) for money | Floating-point corrupts financial data | ✅ v1.0 Shipped |
| Soft-delete for transactions/accounts | Preserves audit trail and referential integrity | ✅ v1.0 Shipped |
| JWT with refresh token rotation | Stateless auth with revocation support | ✅ v1.0 Shipped |
| Vite + React + TypeScript + Tailwind v4 | Fast HMR, type safety, utility-first CSS | ✅ v1.0 Shipped |
| React Query for server state | Optimistic updates, cache invalidation | ✅ v1.0 Shipped |
| Docker Compose (postgres + backend + frontend + nginx) | Single-command full stack startup | ✅ v1.0 Shipped |
| JPA Specification for dynamic queries | Flexible, type-safe filter composition | ✅ v1.1 Shipped |
| Recharts for charting | Lightweight, React-native, good documentation | ✅ v1.1 Shipped |
| Tailwind CSS dark mode with CSS variables | Built-in support, easy to maintain | ✅ v1.1 Shipped |
| localStorage for theme persistence | No server dependency, persists across sessions | ✅ v1.1 Shipped |
| RFC 4180 CSV with BOM for Excel | Industry standard, Excel compatibility | ✅ v1.1 Shipped |
| Modal + react-hook-form for forms | Consistent UX, type-safe validation | ✅ v1.1.1 Shipped |
| Table layout for list pages | Consistent with existing patterns | ✅ v1.1.1 Shipped |

## Evolution

This document evolves at phase transitions and milestone boundaries.

**After each phase transition** (via `/gsd-transition`):
1. Requirements invalidated? → Move to Out of Scope with reason
2. Requirements validated? → Move to Validated with phase reference
3. New requirements emerged? → Add to Active
4. Decisions to log? → Add to Key Decisions
5. "What This Is" still accurate? → Update if drifted

**After each milestone** (via `/gsd-complete-milestone`):
1. Full review of all sections
2. Core Value check — still the right priority?
3. Audit Out of Scope — reasons still valid?
4. Update Context with current state

---
*Last updated: 2026-05-15 after v1.2 Quality Polish milestone start*
