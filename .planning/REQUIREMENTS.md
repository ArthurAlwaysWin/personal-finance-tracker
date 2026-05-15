# Requirements: Personal Finance Tracker

**Defined:** 2026-05-15
**Core Value:** A polished, production-grade full-stack application that demonstrates Java backend depth, React frontend competence, and professional engineering practices for Australian employers.

## v1.2 Requirements

### Build Health

- [ ] **BUILD-01**: `npm run build` completes with zero TypeScript errors
- [ ] **BUILD-02**: All pre-existing Recharts type errors resolved

### Testing

- [ ] **TEST-01**: CategoryPieChart has unit tests (renders data, handles empty, click handler)
- [ ] **TEST-02**: MonthlyBarChart has unit tests (renders data, handles empty, loading state)
- [ ] **TEST-03**: BalanceCard has unit tests (displays balance, loading state)
- [ ] **TEST-04**: BalanceBreakdownCard has unit tests (renders currencies, empty state)

### Documentation

- [ ] **DOC-01**: README.md with project overview, tech stack, and screenshots
- [ ] **DOC-02**: Quick start guide (Docker Compose + manual setup)
- [ ] **DOC-03**: API documentation link and architecture overview

### Error Handling

- [ ] **ERR-01**: React ErrorBoundary component wraps app (catches render errors gracefully)
- [ ] **ERR-02**: Error boundary shows user-friendly fallback UI with retry option

## Out of Scope

| Feature | Reason |
|---------|--------|
| E2E tests | Deferred — requires Cypress/Playwright setup |
| Security audit | Deferred — no production deployment yet |
| Performance optimization | Deferred — no performance issues reported |
| i18n | Deferred — single-language portfolio is fine |
| PWA | Deferred — not core to portfolio value |

## Traceability

| Requirement | Phase | Status |
|-------------|-------|--------|
| BUILD-01 | Phase 14 | Pending |
| BUILD-02 | Phase 14 | Pending |
| TEST-01 | Phase 15 | Pending |
| TEST-02 | Phase 15 | Pending |
| TEST-03 | Phase 15 | Pending |
| TEST-04 | Phase 15 | Pending |
| DOC-01 | Phase 16 | Pending |
| DOC-02 | Phase 16 | Pending |
| DOC-03 | Phase 16 | Pending |
| ERR-01 | Phase 17 | Pending |
| ERR-02 | Phase 17 | Pending |

**Coverage:**
- v1.2 requirements: 11 total
- Mapped to phases: 11
- Unmapped: 0 ✅

---
*Requirements defined: 2026-05-15*
*Last updated: 2026-05-15 after initial definition*
