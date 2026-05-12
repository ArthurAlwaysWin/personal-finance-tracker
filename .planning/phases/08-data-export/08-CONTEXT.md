# Phase 8: Data Export - Context

**Gathered:** 2026-05-13
**Status:** Ready for planning

<domain>
## Phase Boundary

Enable users to export their financial data in standard formats. This phase adds data portability:

1. **CSV Export** — Download transactions as CSV file for Excel/spreadsheet applications
2. **JSON Export** — Download transactions as structured JSON for developers/data analysis

</domain>

<decisions>
## Implementation Decisions

### Export Formats
- **Recommended:** CSV and JSON as primary formats
- **Rationale:** CSV for business users (Excel), JSON for developers (structured data)
- **Alternative:** PDF reports (more complex, out of scope)

### Export Scope
- **Recommended:** Export respects current filters (filtered results)
- **Rationale:** Users can export exactly what they see on screen
- **Alternative:** Export all transactions always (simpler but less useful)

### Field Selection
- **Recommended:** User can select which fields to include
- **Rationale:** Flexibility for different use cases (accounting vs analysis)
- **Alternative:** Fixed field set (simpler but less flexible)

### File Generation
- **Recommended:** Server-side generation with streaming response
- **Rationale:** Handles large datasets efficiently, proper CSV formatting
- **Alternative:** Client-side generation (limited by browser memory)

</decisions>

<code_context>
## Existing Code Insights

**Backend Structure:**
- Transaction entity with all required fields
- TransactionSearchRequest for filtering
- TransactionService with search capabilities
- Spring Boot streaming response support

**Frontend Structure:**
- TransactionListPage with active filters
- API client with authentication
- File download utilities

**Integration Points:**
- TransactionController — add export endpoints
- TransactionService — add export methods
- TransactionListPage — add export buttons

</code_context>

<specifics>
## Specific Ideas

### Export UI
- Export button in transaction list header
- Dropdown for format selection (CSV/JSON)
- Field selection checkboxes (optional)
- Date range selector for export scope
- Download progress indicator

### Export File Format
- CSV: Standard RFC 4180 format with headers
- JSON: Array of transaction objects with metadata
- Filename: `transactions_YYYY-MM-DD.{format}`

</specifics>

<deferred>
## Deferred Ideas

- Scheduled exports (future feature)
- Export to accounting software (QuickBooks, Xero)
- Email export as attachment

</deferred>
