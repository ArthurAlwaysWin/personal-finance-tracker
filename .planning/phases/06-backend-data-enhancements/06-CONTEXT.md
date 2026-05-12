# Phase 6: Backend Data Enhancements - Context

**Gathered:** 2026-05-13
**Status:** Ready for planning

<domain>
## Phase Boundary

Extend the data model to support account transfers and multi-currency transactions. This phase adds two major capabilities:

1. **Account Transfers** — Users can move funds between accounts with linked tracking (debit/credit pairs)
2. **Multi-Currency** — Users can set currency per account and see balances converted to primary currency (AUD)

</domain>

<decisions>
## Implementation Decisions

### Transfer Model
- **Recommended:** Linked transaction pairs (debit from source, credit to destination)
- **Rationale:** Maintains double-entry bookkeeping integrity, easy to audit
- **Alternative:** Single transfer entity (simpler but loses transaction history)

### Currency Storage
- **Recommended:** Store amounts in account's native currency, convert on display
- **Rationale:** Preserves original transaction context, flexible for multi-currency users
- **Alternative:** Store all amounts in AUD (simpler but loses currency context)

### Exchange Rate Handling
- **Recommended:** User-configurable static rates (no real-time API)
- **Rationale:** Avoids third-party dependency, sufficient for portfolio demo
- **Alternative:** Fixed rates hardcoded in system (simpler but inflexible)

### Transfer Validation
- **Recommended:** Validate sufficient balance before transfer
- **Rationale:** Prevents negative balances, maintains data integrity
- **Alternative:** Allow overdraft (more flexible but complex)

</decisions>

<code_context>
## Existing Code Insights

**Backend Structure:**
- Spring Boot 4.0.6 with JPA/Hibernate
- Account entity exists with balance field
- Transaction entity exists with type (INCOME/EXPENSE)
- BigDecimal + NUMERIC(19,4) for monetary amounts
- Soft-delete pattern for accounts and transactions

**Frontend Structure:**
- React 19 with TypeScript
- Account management pages exist
- Transaction management pages exist
- Dashboard with balance display exists

**Integration Points:**
- AccountRepository — extend for transfer queries
- TransactionRepository — extend for linked transactions
- AccountService — add transfer method
- DashboardService — add multi-currency conversion

</code_context>

<specifics>
## Specific Ideas

### Transfer UI
- Transfer modal with source/destination account selectors
- Amount input with currency conversion preview
- Transfer history page showing linked transaction pairs
- Visual indicators for transfer transactions (arrows, colors)

### Multi-Currency Display
- Currency selector on account creation/edit form
- Currency symbol display in account cards
- Dashboard total balance with currency conversion
- Exchange rate configuration in settings

</specifics>

<deferred>
## Deferred Ideas

- Real-time exchange rates (requires third-party API)
- Transfer between different currencies (complex conversion logic)
- Transfer fees (out of scope for v1.1)
- Recurring transfers (future feature)

</deferred>
