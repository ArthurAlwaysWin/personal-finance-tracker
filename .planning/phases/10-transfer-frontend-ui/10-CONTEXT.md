# Phase 10: Transfer Frontend UI - Context

**Gathered:** 2026-05-15
**Status:** Ready for planning

<domain>
## Phase Boundary

Wire transfer creation, history, and pair views to existing backend APIs. This phase connects the frontend to the fully-implemented Transfer backend:

1. **Transfer Form** — Modal dialog to create transfers between two accounts
2. **Transfer History** — Dedicated page listing all transfers with source→dest flow
3. **Transfer Pair Detail** — Modal showing debit + credit transaction pair side by side

</domain>

<decisions>
## Implementation Decisions

### Transfer Form UX
- Modal dialog — consistent with TransactionFormModal, AccountFormModal pattern
- Two separate Select dropdowns for source/destination accounts
- Plain number input for amount — backend validates min 0.01, BigDecimal handles precision
- Close modal, toast, refresh list after successful transfer

### Transfer History Display
- Table rows layout — similar to TransactionListPage, shows source→dest, amount, date
- "Account A → Account B" with arrow for transfer direction
- New "Transfers" tab in Sidebar + BottomTabBar — dedicated section
- Account filter dropdown — matches backend `?accountId=` param

### Transfer Pair Detail View
- Modal overlay — click transfer row to open pair detail modal
- Side-by-side debit + credit transaction cards — shows both transactions with full details
- "View in Transactions" links — jump to each transaction in the transaction list
- New route `/transfers` with dedicated page — TransferListPage as main entry

</decisions>

<code_context>
## Existing Code Insights

### Reusable Assets
- `api/client.ts` — Axios instance with auth interceptors
- `components/shared/Modal.tsx` — Portal-based modal with escape/backdrop
- `components/shared/Select.tsx` — ForwardRef select with label/error
- `components/shared/Button.tsx` — Primary/secondary/destructive variants
- `components/shared/Input.tsx` — ForwardRef input with label/error
- `components/shared/Toast.tsx` — Auto-dismiss toast notifications
- `components/shared/EmptyState.tsx` — Empty state display
- `components/shared/Skeleton.tsx` — Loading placeholders
- `types/pagination.ts` — `PageResponse<T>` generic type
- `types/account.ts` — `AccountResponse` type for dropdowns
- `types/transaction.ts` — `TransactionResponse` for pair details

### Established Patterns
- API layer: thin axios wrappers returning `.then(res => res.data)`
- Page structure: useState + useToast + useEffect fetch + Skeleton + EmptyState + header
- Form pattern: react-hook-form + Modal + Select + server error mapping (400 → setError)
- Routing: PrivateRoute > AppLayout > PageComponent
- Nav: synchronized Sidebar `navItems` + BottomTabBar `tabs` arrays
- Account dropdowns: `listAccounts({ size: 100 })` → map to `{ value: String(id), label: name }`

### Integration Points
- `App.tsx` — add `/transfers` route with PrivateRoute + AppLayout
- `Sidebar.tsx` — add Transfers nav item to `navItems` array
- `BottomTabBar.tsx` — add Transfers tab to `tabs` array
- Backend `TransferController` — POST/GET `/api/transfers`, GET `/api/transfers/{id}/pair`

</code_context>

<specifics>
## Specific Ideas

### Transfer Form
- Two account dropdowns (source/destination) loaded from `listAccounts({ size: 100 })`
- Amount input with decimal support
- Optional description field (max 500 chars)
- Validation: source ≠ destination, source has sufficient balance

### Transfer List
- Table with columns: Date, From, To, Amount, Description
- Arrow indicator: "Account A → Account B"
- Account filter dropdown at top
- Pagination matching existing `PageResponse<T>` pattern

### Transfer Pair Detail
- Side-by-side cards: Debit transaction | Credit transaction
- Each card shows: account, amount, date, description
- "View in Transactions" link on each card

</specifics>

<deferred>
## Deferred Ideas

- Transfer editing/deletion (backend doesn't support yet)
- Bulk transfers
- Transfer templates/recurring transfers
- Transfer categories (currently uses "Transfer" category)

</deferred>
