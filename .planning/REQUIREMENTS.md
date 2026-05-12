# Requirements: Personal Finance Tracker

**Defined:** 2026-05-12
**Core Value:** A polished, production-grade full-stack application that demonstrates Java backend depth, React frontend competence, and professional engineering practices — serving as compelling evidence of capability for Australian employers.

## v1.1 Requirements

### Account Transfers

- [ ] **ACCT-05**: User can transfer funds between two accounts with linked tracking
- [ ] **ACCT-05a**: Transfer creates two linked transactions (debit from source, credit to destination)
- [ ] **ACCT-05b**: User can view transfer history with linked transaction pairs
- [ ] **ACCT-05c**: Transfer preserves total balance across accounts (no money created/lost)

### Multi-Currency

- [ ] **ACCT-06**: User can set account currency (AUD, CNY, USD, EUR, GBP)
- [ ] **ACCT-06a**: User can record transactions in account's native currency
- [ ] **ACCT-06b**: Dashboard shows total balance converted to primary currency (AUD)
- [ ] **ACCT-06c**: Exchange rates configurable by user (static rates, not real-time)

### Transaction Search

- [ ] **TRAN-07**: User can search transactions by description text
- [ ] **TRAN-07a**: Search results update as user types (debounced)
- [ ] **TRAN-07b**: Search highlights matching text in results
- [ ] **TRAN-07c**: Search works across description and notes fields

### Advanced Filtering

- [ ] **TRAN-08**: User can filter transactions by category
- [ ] **TRAN-08a**: User can filter transactions by account
- [ ] **TRAN-08b**: User can filter by amount range (min/max)
- [ ] **TRAN-08c**: User can filter by date range
- [ ] **TRAN-08d**: Multiple filters can be combined
- [ ] **TRAN-08e**: Active filters displayed as removable chips

### Data Export

- [ ] **DATA-01**: User can export transactions to CSV format
- [ ] **DATA-01a**: User can export transactions to JSON format
- [ ] **DATA-01b**: User can select date range for export
- [ ] **DATA-01c**: User can select which fields to include in export
- [ ] **DATA-01d**: Export respects current filters (export filtered results)

### Dark Mode

- [ ] **UI-01**: User can toggle between light and dark mode
- [ ] **UI-01a**: Dark mode persists across browser sessions
- [ ] **UI-01b**: All components render correctly in dark mode
- [ ] **UI-01c**: Dark mode follows system preference by default

### Dashboard Charts

- [ ] **DASH-05**: Dashboard shows category breakdown pie chart for current month
- [ ] **DASH-05a**: Dashboard shows monthly income/expense bar chart (last 6 months)
- [ ] **DASH-05b**: Charts are responsive and work on mobile
- [ ] **DASH-05c**: User can click chart segment to filter transactions

## Out of Scope

| Feature | Reason |
|---------|--------|
| Real-time exchange rates | Requires third-party API, adds cost and complexity |
| Multi-user transfers | Single-user app, no peer-to-peer transfers |
| Custom chart types | Pie and bar sufficient for v1.1, defer advanced charts |
| Export to PDF | CSV/JSON sufficient, PDF generation adds complexity |
| Import from bank CSV | Manual entry only, avoids parsing complexity |

## Traceability

| Requirement | Phase | Status |
|-------------|-------|--------|
| ACCT-05 | 6. Backend Data Enhancements | Pending |
| ACCT-05a | 6. Backend Data Enhancements | Pending |
| ACCT-05b | 6. Backend Data Enhancements | Pending |
| ACCT-05c | 6. Backend Data Enhancements | Pending |
| ACCT-06 | 6. Backend Data Enhancements | Pending |
| ACCT-06a | 6. Backend Data Enhancements | Pending |
| ACCT-06b | 6. Backend Data Enhancements | Pending |
| ACCT-06c | 6. Backend Data Enhancements | Pending |
| TRAN-07 | 7. Transaction Query Enhancements | Pending |
| TRAN-07a | 7. Transaction Query Enhancements | Pending |
| TRAN-07b | 7. Transaction Query Enhancements | Pending |
| TRAN-07c | 7. Transaction Query Enhancements | Pending |
| TRAN-08 | 7. Transaction Query Enhancements | Pending |
| TRAN-08a | 7. Transaction Query Enhancements | Pending |
| TRAN-08b | 7. Transaction Query Enhancements | Pending |
| TRAN-08c | 7. Transaction Query Enhancements | Pending |
| TRAN-08d | 7. Transaction Query Enhancements | Pending |
| TRAN-08e | 7. Transaction Query Enhancements | Pending |
| DATA-01 | 8. Data Export | Pending |
| DATA-01a | 8. Data Export | Pending |
| DATA-01b | 8. Data Export | Pending |
| DATA-01c | 8. Data Export | Pending |
| DATA-01d | 8. Data Export | Pending |
| UI-01 | 9. Frontend Experience Enhancements | Pending |
| UI-01a | 9. Frontend Experience Enhancements | Pending |
| UI-01b | 9. Frontend Experience Enhancements | Pending |
| UI-01c | 9. Frontend Experience Enhancements | Pending |
| DASH-05 | 9. Frontend Experience Enhancements | Pending |
| DASH-05a | 9. Frontend Experience Enhancements | Pending |
| DASH-05b | 9. Frontend Experience Enhancements | Pending |
| DASH-05c | 9. Frontend Experience Enhancements | Pending |

**Coverage:**
- v1.1 requirements: 31 total
- Mapped to phases: 31
- Unmapped: 0 ✓

---
*Requirements defined: 2026-05-12*
*Last updated: 2026-05-12 after initial definition*
