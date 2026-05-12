---
phase: 1
slug: 01-backend-foundation-data-model
status: draft
nyquist_compliant: false
wave_0_complete: false
created: 2026-05-05
---

# Phase 1 — Validation Strategy

> Per-phase validation contract for feedback sampling during execution.

---

## Test Infrastructure

| Property | Value |
|----------|-------|
| **Framework** | JUnit 5 + Spring Boot Test + Mockito |
| **Config file** | `src/test/resources/application-test.yml` (H2 in PostgreSQL mode) |
| **Quick run command** | `mvn test -pl . -Dtest="*Test"` |
| **Full suite command** | `mvn verify` |
| **Estimated runtime** | ~30 seconds |

---

## Sampling Rate

- **After every task commit:** Run `mvn test -Dtest="*Test"`
- **After every plan wave:** Run `mvn verify`
- **Before `/gsd-verify-work`:** Full suite must be green
- **Max feedback latency:** 60 seconds

---

## Per-Task Verification Map

| Task ID | Plan | Wave | Requirement | Threat Ref | Secure Behavior | Test Type | Automated Command | File Exists | Status |
|---------|------|------|-------------|------------|-----------------|-----------|-------------------|-------------|--------|
| 01-01-01 | 01-01 | 1 | — | — | N/A | unit | `mvn compile` | ✅ W0 | ⬜ pending |
| 01-01-02 | 01-01 | 1 | — | — | N/A | unit | `mvn flyway:migrate` | ✅ W0 | ⬜ pending |
| 01-01-03 | 01-01 | 1 | — | — | N/A | unit | `mvn test` | ✅ W0 | ⬜ pending |
| 01-02-01 | 01-02 | 2 | — | — | N/A | unit | `mvn test -Dtest="BaseEntityTest"` | ❌ W0 | ⬜ pending |
| 01-02-02 | 01-02 | 2 | — | — | N/A | unit | `mvn test -Dtest="GlobalExceptionHandlerTest"` | ✅ W0 | ⬜ pending |
| 01-02-03 | 01-02 | 2 | — | — | N/A | unit | `mvn test -Dtest="JacksonConfigTest"` | ❌ W0 | ⬜ pending |
| 01-03-01 | 01-03 | 2 | TRAN-06 | — | BigDecimal + NUMERIC(19,4) enforcement | unit | `mvn test -Dtest="EntityTest"` | ❌ W0 | ⬜ pending |
| 01-03-02 | 01-03 | 2 | TRAN-06 | T-03-01 | @SQLRestriction on all entities | integration | `mvn test -Dtest="RepositoryTest"` | ❌ W0 | ⬜ pending |
| 01-03-03 | 01-03 | 2 | TRAN-06 | T-03-02 | Enum values correct (TransactionType, AccountType) | unit | `mvn test -Dtest="EnumTest"` | ❌ W0 | ⬜ pending |
| 01-04-01 | 01-04 | 3 | CATG-01, CATG-02 | — | Category CRUD endpoints return correct HTTP statuses | integration | `mvn test -Dtest="CategoryControllerTest"` | ❌ W0 | ⬜ pending |
| 01-04-02 | 01-04 | 3 | CATG-03, CATG-04 | — | Category tree grouped by type (INCOME/EXPENSE) | unit | `mvn test -Dtest="CategoryServiceTest"` | ❌ W0 | ⬜ pending |
| 01-04-03 | 01-04 | 3 | CATG-01 | — | Default categories seeded on first startup | integration | `mvn test -Dtest="CategorySeederTest"` | ❌ W0 | ⬜ pending |
| 01-05-01 | 01-05 | 3 | ACCT-01, ACCT-02 | — | Account CRUD with BigDecimal balance | integration | `mvn test -Dtest="AccountControllerTest"` | ❌ W0 | ⬜ pending |
| 01-05-02 | 01-05 | 3 | ACCT-03 | — | Soft-delete preserves transaction history | integration | `mvn test -Dtest="AccountServiceTest"` | ❌ W0 | ⬜ pending |
| 01-05-03 | 01-05 | 3 | ACCT-04 | — | GET /api/accounts returns all with current balances | integration | `mvn test -Dtest="AccountControllerTest"` | ❌ W0 | ⬜ pending |
| 01-06-01 | 01-06 | 3 | TRAN-01, TRAN-02 | — | Transaction CRUD with BigDecimal amounts | integration | `mvn test -Dtest="TransactionControllerTest"` | ❌ W0 | ⬜ pending |
| 01-06-02 | 01-06 | 3 | TRAN-03 | — | Edit transaction updates updatedAt + @Version | integration | `mvn test -Dtest="TransactionServiceTest"` | ❌ W0 | ⬜ pending |
| 01-06-03 | 01-06 | 3 | TRAN-04, TRAN-05 | — | Soft-delete + date-range filtering | integration | `mvn test -Dtest="TransactionControllerTest"` | ❌ W0 | ⬜ pending |

*Status: ⬜ pending · ✅ green · ❌ red · ⚠️ flaky*

---

## Wave 0 Requirements

- [ ] `src/test/resources/application-test.yml` — H2 PostgreSQL mode test config
- [ ] `src/test/java/com/finance/tracker/common/BaseEntityTest.java` — stubs for BaseEntity
- [ ] `src/test/java/com/finance/tracker/common/JacksonConfigTest.java` — stubs for JacksonConfig
- [ ] `src/test/java/com/finance/tracker/common/GlobalExceptionHandlerTest.java` — exists in plan 01-02
- [ ] `src/test/java/com/finance/tracker/category/CategorySeederTest.java` — stubs for seeder
- [ ] `src/test/java/com/finance/tracker/transaction/TransactionServiceTest.java` — stubs for service
- [ ] `src/test/java/com/finance/tracker/account/AccountServiceTest.java` — stubs for service

---

## Manual-Only Verifications

| Behavior | Requirement | Why Manual | Test Instructions |
|----------|-------------|------------|-------------------|
| Default category names in Chinese | CATG-01 | Localization requires human review | Start app, GET /api/categories, verify Chinese names display correctly |
| H2 PostgreSQL mode compatibility | TRAN-06 | Flyway migrations must work on both H2 and real PostgreSQL | Run migrations on H2, verify no syntax errors; Phase 5 will validate against real PostgreSQL |

---

## Validation Sign-Off

- [ ] All tasks have `<verify>` automation or Wave 0 dependencies
- [ ] Sampling continuity: no 3 consecutive tasks without automated verify
- [ ] Wave 0 covers all MISSING references
- [ ] No watch-mode flags
- [ ] Feedback latency < 60s
- [ ] `nyquist_compliant: true` set in frontmatter

**Approval:** pending
