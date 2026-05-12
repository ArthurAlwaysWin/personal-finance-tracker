---
phase: 01-backend-foundation-data-model
plan: 01-05
subsystem: account
status: complete
created: 2026-05-05
tags: [account, crud, bigdecimal, dto, controller]
key-files:
  created:
    - src/main/java/com/finance/tracker/account/dto/CreateAccountRequest.java
    - src/main/java/com/finance/tracker/account/dto/UpdateAccountRequest.java
    - src/main/java/com/finance/tracker/account/dto/AccountResponse.java
    - src/main/java/com/finance/tracker/account/AccountService.java
    - src/main/java/com/finance/tracker/account/AccountController.java
requirements: [ACCT-01, ACCT-02, ACCT-03, ACCT-04]
metrics:
  files_created: 5
  commits: 1
---

## Self-Check: PASSED

- [x] `mvn compile` exits 0
- [x] CreateAccountRequest: @NotBlank name, @NotNull accountType, @DecimalMin BigDecimal initialBalance
- [x] UpdateAccountRequest: all fields updatable
- [x] AccountService: CRUD + softDelete (no cascade per D-19) + restore
- [x] AccountController: GET /api/accounts?includeDeleted=&page=&size=, POST, PUT, DELETE
- [x] ACCT-01: create accounts via POST
- [x] ACCT-02: edit accounts via PUT
- [x] ACCT-03: soft-delete via DELETE
- [x] ACCT-04: list all non-deleted accounts via GET
- [x] D-15: BigDecimal initialBalance(19,4) enforced at entity + DTO
- [x] D-18: ?includeDeleted=true filter
