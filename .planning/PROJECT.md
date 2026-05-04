# Personal Finance Tracker

## What This Is

A personal finance tracking web application for managing daily income/expenses, multiple accounts, and budgets. Built as a full-stack portfolio project to demonstrate Java Spring Boot + React expertise for the Sydney job market. Designed for self-use but built to professional production standards.

## Core Value

A polished, production-grade full-stack application that demonstrates Java backend depth, React frontend competence, and professional engineering practices — serving as compelling evidence of capability for Australian employers.

## Requirements

### Validated

(None yet — ship to validate)

### Active

- [ ] User can record daily income and expense transactions with categories
- [ ] User can manage multiple accounts (bank cards, Alipay, WeChat, etc.) and track fund flows
- [ ] User can set monthly budget targets and receive overspend alerts
- [ ] User can login with username/password via JWT authentication
- [ ] REST API is fully documented with Swagger/OpenAPI
- [ ] Application is Docker containerized with production-ready configuration
- [ ] Backend has comprehensive unit and integration test coverage
- [ ] CI/CD pipeline automates build, test, and deployment

### Out of Scope

- Mobile app — web-first, React responsive design as initial platform
- Multi-user / team accounting — single user only for portfolio scope
- Bank API integration — manual entry only, avoids third-party complexity
- Advanced analytics / charts — basic statistics sufficient for v1

## Context

- **Purpose:** Portfolio project to demonstrate Java full-stack capability for Sydney developer roles
- **Target employers:** Australian companies hiring Java backend or full-stack developers
- **Quality bar:** Must meet professional standards — clean code, comprehensive tests, proper CI/CD, production-grade configuration
- **Timeline:** Quality-first, no hard deadline; targeting completion in 2-3 months

## Constraints

- **Tech stack:** Spring Boot backend, PostgreSQL database, React frontend — non-negotiable
- **Platform:** Web application, responsive design
- **Language:** Java for backend, TypeScript/JavaScript for frontend
- **Quality:** Must include tests, Docker, CI/CD, API documentation
- **Budget:** Self-hosted; zero cloud service costs for MVP

## Key Decisions

| Decision | Rationale | Outcome |
|----------|-----------|---------|
| Spring Boot + PostgreSQL + React | User's chosen stack for Sydney job market positioning | — Pending |
| JWT + Spring Security for auth | Industry standard, demonstrates security competence | — Pending |
| Docker containerization | Shows DevOps awareness, expected by Australian employers | — Pending |
| Manual transaction entry (no bank sync) | Avoids third-party API complexity for portfolio scope | — Pending |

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
*Last updated: 2026-05-05 after initialization*
