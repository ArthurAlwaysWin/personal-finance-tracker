# Phase 4: Budgets - Context

**Gathered:** 2026-05-12
**Status:** Ready for planning

<domain>
## Phase Boundary

Users can set monthly budget limits for categories and receive visual alerts when spending approaches or exceeds targets. Covers backend budget entity and API, frontend budget management UI with progress visualization, and real-time budget updates.

Backend changes: New Budget entity with CRUD API. Frontend changes: Budget summary on dashboard, dedicated /budgets page with detailed progress bars, and optimistic UI updates.

Depends on Phase 1 (backend foundation, transaction data) and Phase 3 (React frontend core, dashboard integration). Production hardening (Docker, CI/CD) is Phase 5.

</domain>

<decisions>
## Implementation Decisions

### Backend Data Model
- **D-70:** Budget entity with user+category+month unique constraint
  - Fields: `id`, `user_id`, `category_id`, `year_month` (YYYY-MM format), `amount` (BigDecimal)
  - One budget per category per month per user
  - `year_month` stored as string (e.g., "2026-05") for simplicity
- **D-71:** Only expense categories support budgets
  - Income categories excluded from budget creation
  - Aligns with common personal finance practices
- **D-72:** Fixed monthly cycle (1st to end of month)
  - Budget period matches natural calendar month
  - Simple implementation, no custom cycle configuration

### API Design
- **D-73:** Embedded progress in budget responses
  - `GET /api/budgets?yearMonth=YYYY-MM` returns budget list with `spent` and `remaining` fields
  - Reduces API calls by including calculated progress in single response
- **D-74:** Budget CRUD endpoints
  - `POST /api/budgets` — create/update budget (upsert based on unique constraint)
  - `GET /api/budgets/{id}` — single budget with progress
  - `DELETE /api/budgets/{id}` — remove budget
- **D-75:** Budget calculation based on transaction_date
  - Uses `transaction_date` field from transactions table
  - Matches user intuition for monthly budget tracking

### Frontend UI Design
- **D-76:** Mixed dashboard + dedicated page approach
  - Dashboard shows budget summary (total budget vs total spent)
  - Separate `/budgets` page shows detailed per-category progress
- **D-77:** Progress bar visualization with color thresholds
  - Green: 0-79% of budget used
  - Yellow: 80-99% of budget used
  - Red: 100%+ of budget used (over budget)
- **D-78:** Visual warnings at 80% and 100% thresholds
  - Color change + icon warning (AlertTriangle from Lucide)
  - Immediate visual feedback without hover/interaction

### Real-time Updates
- **D-79:** Optimistic UI updates
  - Frontend updates budget progress immediately after transaction creation
  - No waiting for server response for better UX
  - Rollback if server request fails
- **D-80:** Budget summary on dashboard updates with transaction changes
  - Dashboard budget card reflects new transactions instantly
  - Consistent with transaction list optimistic updates

### Claude's Discretion
- Budget form layout and validation UX
- Budget list sorting/filtering options
- Empty state design for no budgets set
- Budget deletion confirmation flow
- Error handling for budget creation conflicts

</decisions>

<code_context>
## Existing Code Insights

### Reusable Assets
- Transaction entity with `transaction_date` field (DATE type)
- Category entity with `type` field (INCOME/EXPENSE enum)
- BigDecimal for monetary amounts (NUMERIC(19,4))
- User authentication context (AuthContext)
- Dashboard card components (BalanceCard, MonthlySummaryCard)
- Modal and form components (Modal, Input, Select)
- Toast notification system
- Axios API client with JWT interceptor

### Established Patterns
- Backend: Spring Boot + JPA + PostgreSQL
- API: plural nouns (`/api/budgets`), bare JSON responses, Spring Page pagination
- Frontend: React + TypeScript + Tailwind CSS v4
- State: React Context + useReducer pattern
- Forms: React Hook Form with inline validation
- UI: Lucide icons, responsive sidebar + bottom tab bar

### Integration Points
- Transactions table has `transaction_date` (DATE) and `amount` (NUMERIC(19,4))
- Categories table has `type` column (INCOME/EXPENSE)
- Users table linked via `user_id` foreign key
- Existing dashboard structure can accommodate budget summary card
- Existing routing structure can add `/budgets` route

</code_context>

<specifics>
## Specific Ideas

- Portfolio project — demonstrate clean budget feature implementation
- Chinese personal finance context — budget categories may include Chinese names
- Financial precision — budget amounts use same BigDecimal precision as transactions
- Progress bar should be smooth animation, not jarring color jumps
- Consider budget vs actual comparison on dashboard for quick insights
- Budget creation should suggest expense categories automatically
- Empty budget state should encourage users to set their first budget

</specifics>

<deferred>
## Deferred Ideas

- Budget progress bar visualization with color thresholds — v2 (BUDG-04)
- Month-over-month budget comparison views — v2 (BUDG-05)
- Budget templates or copying previous month's budgets
- Budget alerts via notification system (requires WebSocket)
- Budget reports and analytics
- Multi-currency budget support
- Budget categories grouping or tagging

</deferred>

---

*Phase: 04-budgets*
*Context gathered: 2026-05-12*