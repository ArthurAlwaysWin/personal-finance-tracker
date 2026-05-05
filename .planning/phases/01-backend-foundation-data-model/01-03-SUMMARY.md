---
phase: 01-backend-foundation-data-model
plan: 01-03
subsystem: domain
status: complete
created: 2026-05-05
tags: [entities, jpa, repositories, soft-delete, bigdecimal]
key-files:
  created:
    - src/main/java/com/finance/tracker/category/CategoryType.java
    - src/main/java/com/finance/tracker/category/Category.java
    - src/main/java/com/finance/tracker/category/CategoryRepository.java
    - src/main/java/com/finance/tracker/account/AccountType.java
    - src/main/java/com/finance/tracker/account/Account.java
    - src/main/java/com/finance/tracker/account/AccountRepository.java
    - src/main/java/com/finance/tracker/transaction/TransactionType.java
    - src/main/java/com/finance/tracker/transaction/Transaction.java
    - src/main/java/com/finance/tracker/transaction/TransactionRepository.java
metrics:
  files_created: 9
  commits: 3
---

## Self-Check: PASSED

- [x] `mvn compile` exits 0 (15 source files total)
- [x] @SQLRestriction on all 3 entities (zero @Where usage)
- [x] All entities extend BaseEntity, implement SoftDeletable
- [x] Category: name + nameEn, CategoryType enum, isDefault flag
- [x] Account: BigDecimal initialBalance(19,4), AccountType(5 values), currency
- [x] Transaction: BigDecimal amount(19,4), LocalDate date, @Version, LAZY relationships
- [x] All 3 repositories have findByIdIncludingDeleted + findAllIncludingDeleted (D-18)
- [x] TransactionRepository extends JpaSpecificationExecutor (TRAN-05)
- [x] TransactionRepository has JOIN FETCH queries (byId, byDateRange)
- [x] Zero javax.* imports (all jakarta.*)
