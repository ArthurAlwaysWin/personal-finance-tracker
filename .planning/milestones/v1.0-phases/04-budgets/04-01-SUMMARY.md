# Plan 04-01 Summary: Backend Budget API

**Phase:** 4 — Budgets
**Plan:** 01 of 03
**Completed:** 2026-05-12

## What Was Built

Budget entity, repository, service, and REST controller with embedded progress calculation for monthly budget limits per category.

## Files Created/Modified

### New Files
| File | Description |
|------|-------------|
| `src/main/resources/db/migration/V8__create_budgets.sql` | Flyway migration for `budgets` table |
| `src/main/java/.../budget/Budget.java` | JPA entity with user/category/yearMonth/amount |
| `src/main/java/.../budget/BudgetRepository.java` | Spring Data JPA repository |
| `src/main/java/.../budget/dto/CreateBudgetRequest.java` | Create/upsert request DTO |
| `src/main/java/.../budget/dto/UpdateBudgetRequest.java` | Update amount request DTO |
| `src/main/java/.../budget/dto/BudgetResponse.java` | Response with embedded spent/remaining/progress |
| `src/main/java/.../budget/BudgetService.java` | Business logic with progress calculation |
| `src/main/java/.../budget/BudgetController.java` | REST endpoints at `/api/budgets` |

### Modified Files
| File | Change |
|------|--------|
| `src/main/java/.../transaction/TransactionRepository.java` | Added `sumByUserAndCategoryAndTypeAndDateRange` query |

## Commits (6 atomic commits)

1. `6eaffc9` — V8 migration for budgets table
2. `b2741d6` — Budget JPA entity
3. `d1bd696` — BudgetRepository interface
4. `95ed8f9` — Budget DTOs
5. `28bfb4e` — BudgetService with progress calculation
6. `5243d0b` — BudgetController REST endpoints

## API Endpoints

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/budgets` | Create/upsert budget |
| GET | `/api/budgets/{id}` | Get single budget with progress |
| GET | `/api/budgets?yearMonth=YYYY-MM` | List budgets for month with progress |
| PUT | `/api/budgets/{id}` | Update budget amount |
| DELETE | `/api/budgets/{id}` | Delete budget |

## Key Design Decisions

- **Upsert pattern:** POST creates or updates existing budget (same user/category/month)
- **Embedded progress:** Each response includes `spent`, `remaining`, `progressPercentage`
- **Expense-only validation:** Budgets can only be created for EXPENSE categories
- **yearMonth format:** "YYYY-MM" string (e.g., "2026-05")
- **BigDecimal precision:** NUMERIC(19,4) for all monetary amounts
- **Authorization:** User can only access their own budgets via `userId` filtering

## Verification

- Build compiles successfully (`mvn compile`)
- All 6 tasks committed atomically
- Follows existing codebase patterns (entity, repository, service, controller, DTOs)
