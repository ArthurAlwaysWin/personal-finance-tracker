# Phase 14: Fix Build Errors - Context

**Gathered:** 2026-05-15
**Status:** Ready for planning
**Mode:** Infrastructure phase — skipped discuss

<domain>
## Phase Boundary

Resolve all TypeScript compilation errors so `npm run build` completes with zero errors.

</domain>

<decisions>
## Implementation Decisions

### the agent's Discretion
All implementation choices are at the agent's discretion — pure infrastructure phase. Fix type errors in chart components and transaction pages.

</decisions>

<code_context>
## Existing Code Insights

### Known Errors
- CategoryPieChart.tsx: Recharts Tooltip formatter type mismatch
- MonthlyBarChart.tsx: Recharts Tooltip formatter and labelFormatter type mismatch
- ActiveFilterChips.tsx: type-only import needed for ActiveFilter
- TransactionFilterPanel.tsx: type-only import needed for TransactionSearchRequest
- TransactionListPage.tsx: Button variant "outline" doesn't exist, type mismatch
- TransferFormModal.tsx: string/number comparison type mismatch
- transfer.ts: type-only import needed for TransactionResponse

</code_context>

<specifics>
## Specific Ideas

Fix each error by:
1. Adding type assertions for Recharts formatter functions
2. Using `import type` syntax for type-only imports
3. Changing "outline" to "secondary" for Button variant
4. Fixing string/number comparison with proper casting

</specifics>

<deferred>
## Deferred Ideas

None

</deferred>
