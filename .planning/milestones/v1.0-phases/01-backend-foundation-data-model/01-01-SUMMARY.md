---
phase: 01-backend-foundation-data-model
plan: 01-01
subsystem: foundation
status: complete
created: 2026-05-05
tags: [scaffold, maven, flyway, h2, migrations]
key-files:
  created:
    - pom.xml
    - src/main/java/com/finance/tracker/TrackerApplication.java
    - src/main/resources/application.yml
    - src/main/resources/application-h2.yml
    - src/test/resources/application-test.yml
    - src/main/resources/db/migration/V1__create_categories_table.sql
    - src/main/resources/db/migration/V2__create_accounts_table.sql
    - src/main/resources/db/migration/V3__create_transactions_table.sql
    - src/main/resources/db/migration/V4__seed_default_categories.sql
metrics:
  files_created: 9
  commits: 4
---

## Self-Check: PASSED

- [x] `mvn compile` exits 0
- [x] pom.xml has spring-boot-starter-parent:4.0.6
- [x] H2 PostgreSQL mode configured (`MODE=PostgreSQL`)
- [x] Flyway enabled with `ddl-auto: validate`
- [x] Jackson `write-dates-as-timestamps: false`
- [x] 4 Flyway migrations: V1 (categories), V2 (accounts), V3 (transactions), V4 (seed)
- [x] All amount columns use NUMERIC(19,4)
- [x] CHECK constraints on type and amount
- [x] V4 seeds 13 default categories (9 EXPENSE + 4 INCOME)
- [x] INDEX on transactions(date, category_id, account_id)
