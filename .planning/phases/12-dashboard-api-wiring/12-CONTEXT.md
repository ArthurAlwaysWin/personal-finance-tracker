# Phase 12: Dashboard API Wiring - Context

**Gathered:** 2026-05-15
**Status:** Ready for planning

<domain>
## Phase Boundary

Connect dashboard to the existing /api/dashboard endpoint for real multi-currency data:

1. **Dashboard API Client** — Add API function to call GET /api/dashboard
2. **BalanceCard Update** — Use totalBalanceAUD from API instead of summing initialBalance
3. **Currency Breakdown Card** — New card showing balances by currency

</domain>

<decisions>
## Implementation Decisions

### Balance Display
- Use totalBalanceAUD from DashboardResponse — real multi-currency conversion
- Keep existing BalanceCard structure, just change data source
- Show account count from API response

### Currency Breakdown
- New BalanceBreakdownCard component
- Display each currency's total from balancesByCurrency map
- Format: currency code + amount per line

### Data Fetching
- Add dashboard API call to DashboardPage useEffect
- Replace account-based balance calculation with API response
- Keep existing transaction fetching for charts and recent transactions

</decisions>

<code_context>
## Existing Code Insights

### Reusable Assets
- `api/client.ts` — Axios instance
- `components/shared/Skeleton.tsx` — Loading placeholders
- `pages/dashboard/BalanceCard.tsx` — Current balance card (needs data source change)
- `components/shared/AmountDisplay.tsx` — Currency formatting

### Established Patterns
- API layer: thin axios wrappers returning `.then(res => res.data)`
- Dashboard cards: accept data props + isLoading boolean

### Integration Points
- `pages/dashboard/DashboardPage.tsx` — main dashboard, needs API call added
- `pages/dashboard/BalanceCard.tsx` — needs new props from dashboard API
- Backend `DashboardController` — GET `/api/dashboard`

</code_context>

<specifics>
## Specific Ideas

### BalanceCard Changes
- Accept totalBalanceAUD and accountCount as props instead of accounts array
- Display converted AUD balance
- Show account count from API

### New BalanceBreakdownCard
- Accept balancesByCurrency map as prop
- Display each currency with its total
- Simple list layout with currency code and amount

</specifics>

<deferred>
## Deferred Ideas

- Monthly income/expense from API (currently fetched from transactions)
- Historical monthly data API endpoint (for real chart data)

</deferred>
