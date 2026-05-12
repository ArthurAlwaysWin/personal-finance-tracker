# Personal Finance Tracker

## What This Is

A personal finance tracking web application for managing daily income/expenses, multiple accounts, and budgets. Full-stack portfolio project built with Java Spring Boot + React, demonstrating professional engineering practices for the Australian job market.

## Core Value

A polished, production-grade full-stack application that demonstrates Java backend depth, React frontend competence, and professional engineering practices — serving as compelling evidence of capability for Australian employers.

## Current Milestone: v1.1 Feature Enhancements

**Goal:** Add advanced features to improve user experience and data management capabilities

**Target features:**
- Account transfers with linked tracking (ACCT-05)
- Multi-currency support with AUD/CNY conversion (ACCT-06)
- Full-text search across transaction descriptions (TRAN-07)
- Advanced filtering by category, account, amount range (TRAN-08)
- Data export to CSV and JSON (DATA-01)
- Dark mode toggle (UI-01)
- Basic charts (pie/bar) for category breakdown (DASH-05)

## Current State

**Shipped:** v1.0 MVP (2026-05-12)
**Stack:** Spring Boot 4.0.6 + PostgreSQL + React 19 + TypeScript + Tailwind CSS v4 + Docker
**Codebase:** 54 backend Java files, 57 frontend TS/TSX files, 10 test files
**Requirements:** 32/32 v1 requirements complete (100%)
**Current Phase:** Phase 9 - Frontend Experience Enhancements (Planned)

### What's Working

- Full CRUD for categories, accounts, and transactions via REST API
- JWT authentication with refresh token rotation
- React SPA with dashboard, transaction management, account/category CRUD
- Monthly budget tracking with real-time progress updates and visual alerts
- Docker Compose single-command startup (backend + frontend + nginx + postgres)
- Swagger/OpenAPI documentation at /swagger-ui.html
- GitHub Actions CI/CD pipeline with quality gates
- Responsive design (sidebar on desktop, bottom tab on mobile)

### Known Technical Debt

- Phase 2 missing formal PLAN.md and SUMMARY.md artifacts (code exists)
- Phase 4 missing 04-02-SUMMARY.md, Phase 5 missing 05-02/05-03-SUMMARY.md
- No VERIFICATION.md files for any phase
- VALIDATION.md shows nyquist_compliant: false for Phase 1

## Requirements

### Validated (v1.0)

- ✓ User can register, login, logout with JWT auth — v1.0
- ✓ CRUD for accounts, categories, transactions — v1.0
- ✓ Monthly budget limits with 80%/100% visual alerts — v1.0
- ✓ Dashboard with balance, income/expense, recent transactions, top categories — v1.0
- ✓ All monetary amounts use BigDecimal / NUMERIC(19,4) — v1.0
- ✓ Docker containerized with single-command startup — v1.0
- ✓ Swagger/OpenAPI API documentation — v1.0
- ✓ CI/CD pipeline with build, test, lint — v1.0
- ✓ Responsive design for mobile and desktop — v1.0

### Active (v2 Candidates)

- [ ] Account transfers with linked tracking (ACCT-05)
- [ ] Multi-currency support with AUD/CNY conversion (ACCT-06)
- [ ] Full-text search across transaction descriptions (TRAN-07)
- [ ] Advanced filtering by category, account, amount range (TRAN-08)
- [ ] Data export to CSV and JSON (DATA-01)
- [ ] Dark mode toggle (UI-01)
- [ ] Basic charts (pie/bar) for category breakdown (DASH-05)

### Out of Scope

- Mobile app — web-first, React responsive design as initial platform
- Multi-user / team accounting — single user only for portfolio scope
- Bank API integration — manual entry only, avoids third-party complexity
- Investment portfolio tracking — requires real-time market data
- AI-powered spending insights — LLM integration adds cost and unpredictability

## Context

- **Purpose:** Portfolio project to demonstrate Java full-stack capability for Sydney developer roles
- **Target employers:** Australian companies hiring Java backend or full-stack developers
- **Quality bar:** Must meet professional standards — clean code, comprehensive tests, proper CI/CD, production-grade configuration
- **Timeline:** v1.0 completed in 7 days (2026-05-05 → 2026-05-12)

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
*Last updated: 2026-05-12 after v1.0 MVP milestone*
