# Phase 11: Exchange Rate Frontend UI - Context

**Gathered:** 2026-05-15
**Status:** Ready for planning

<domain>
## Phase Boundary

Build exchange rate management page wired to existing backend APIs. This phase connects the frontend to the fully-implemented ExchangeRate backend:

1. **Exchange Rate List** — Table showing all configured rates (fromCurrency → toCurrency, rate, active status)
2. **Create Exchange Rate** — Modal form to add new rates
3. **Edit Exchange Rate** — Modal form to update existing rate value and active status

</domain>

<decisions>
## Implementation Decisions

### Page Layout
- Table layout — consistent with TransferListPage, AccountListPage, TransactionListPage pattern
- Columns: From Currency, To Currency, Rate, Active status, Created date, Actions (edit)
- New "Exchange Rates" nav item in Sidebar + BottomTabBar

### Form UX
- Modal dialog for both create and edit — reuses Modal.tsx component
- Create modal: fromCurrency input, toCurrency input, rate input
- Edit modal: pre-filled with current rate and active toggle
- Close modal, toast, refresh list after success

### Currency Selection
- Text input with 3-char max validation — backend requires exactly 3 chars (CreateExchangeRateRequest @Size(min=3, max=3))
- Uppercase conversion on input

### Edit Behavior
- Edit modal pre-filled with current rate and active toggle — consistent with AccountFormModal pattern
- Only rate and active are editable (fromCurrency/toCurrency are immutable per UpdateExchangeRateRequest)

</decisions>

<code_context>
## Existing Code Insights

### Reusable Assets
- `api/client.ts` — Axios instance with auth interceptors
- `components/shared/Modal.tsx` — Portal-based modal with escape/backdrop
- `components/shared/Input.tsx` — ForwardRef input with label/error
- `components/shared/Button.tsx` — Primary/secondary/destructive variants
- `components/shared/Toast.tsx` — Auto-dismiss toast notifications
- `components/shared/EmptyState.tsx` — Empty state display
- `components/shared/Skeleton.tsx` — Loading placeholders

### Established Patterns
- API layer: thin axios wrappers returning `.then(res => res.data)`
- Page structure: useState + useToast + useEffect fetch + Skeleton + EmptyState + header
- Form pattern: react-hook-form + Modal + Input + server error mapping (400 → setError)
- Routing: PrivateRoute > AppLayout > PageComponent
- Nav: synchronized Sidebar `navItems` + BottomTabBar `tabs` arrays

### Integration Points
- `App.tsx` — add `/exchange-rates` route with PrivateRoute + AppLayout
- `Sidebar.tsx` — add Exchange Rates nav item to `navItems` array
- `BottomTabBar.tsx` — add Exchange Rates tab to `tabs` array
- Backend `ExchangeRateController` — POST/PUT/GET `/api/exchange-rates`

</code_context>

<specifics>
## Specific Ideas

### Exchange Rate List
- Table with columns: From, To, Rate, Active (badge), Created, Actions
- Currency pair display: "AUD → CNY" with arrow
- Active badge: green for active, gray for inactive
- Empty state: "No exchange rates configured" with "Add Rate" button
- New sidebar nav item with currency icon

### Create Form
- From Currency input (3 chars, uppercase)
- To Currency input (3 chars, uppercase)
- Rate input (decimal, min 0.000001)
- Validation: fromCurrency ≠ toCurrency

### Edit Form
- Pre-filled rate input
- Active toggle switch
- Read-only from/to currency display

</specifics>

<deferred>
## Deferred Ideas

- Delete exchange rate (backend doesn't have DELETE endpoint)
- Bulk import/export rates
- Rate history tracking
- Real-time rate fetching from external API

</deferred>
