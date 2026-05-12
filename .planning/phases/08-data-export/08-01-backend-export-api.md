# Phase 8, Plan 1: Backend Export API

**Plan ID:** 08-01
**Created:** 2026-05-13
**Status:** Pending

## Objective

Implement server-side data export endpoints that generate CSV and JSON files from transaction data with support for filtering, date range selection, and field selection.

## Tasks

### 1. Create Export Request DTO
- File: `TransactionExportRequest.java`
- Fields: `format` (CSV/JSON), `startDate`, `endDate`, `fields[]`, `filters` (reuse from TransactionSearchRequest)
- Validation: format required, date range optional, fields optional (default to all)

### 2. Create Export Service
- File: `TransactionExportService.java`
- Method: `exportTransactions(ExportRequest, UserId)` returns `byte[]`
- Support CSV generation using OpenCSV or manual RFC 4180 formatting
- Support JSON generation using Jackson
- Apply filters from request (reuse existing search logic)
- Apply date range filtering
- Apply field selection (dynamic column/header mapping)

### 3. Add Export Endpoints to TransactionController
- `POST /api/transactions/export` - Main export endpoint
- Accept `TransactionExportRequest` in request body
- Return `ResponseEntity<Resource>` with proper content-type and filename
- Set Content-Disposition header for file download
- Handle streaming for large datasets

### 4. Create Export Field Enum
- File: `ExportableField.java`
- Enum values: DATE, DESCRIPTION, AMOUNT, TYPE, CATEGORY, ACCOUNT, NOTES, CREATED_AT
- Include display names for CSV headers

### 5. Add Unit Tests
- File: `TransactionExportServiceTest.java`
- Test CSV generation with all fields
- Test CSV generation with selected fields
- Test JSON generation with all fields
- Test JSON generation with selected fields
- Test date range filtering
- Test filter application
- Test empty result handling

## Verification

1. **CSV Export Test:**
   - Call export endpoint with format=CSV
   - Verify response has Content-Type: text/csv
   - Verify Content-Disposition includes filename
   - Verify CSV has correct headers and data rows

2. **JSON Export Test:**
   - Call export endpoint with format=JSON
   - Verify response has Content-Type: application/json
   - Verify JSON is valid array of transaction objects
   - Verify metadata (export date, count) included

3. **Filter Integration Test:**
   - Apply filters (category, account, amount range)
   - Export with same filters
   - Verify exported data matches filtered transaction list

4. **Date Range Test:**
   - Set date range (e.g., last 30 days)
   - Verify only transactions within range exported

5. **Field Selection Test:**
   - Select specific fields (DATE, DESCRIPTION, AMOUNT)
   - Verify CSV has only those columns
   - Verify JSON objects have only those properties

## Success Criteria

1. CSV export generates valid RFC 4180 file readable by Excel
2. JSON export generates valid JSON array with transaction objects
3. Export respects all active filters from TransactionSearchRequest
4. Date range filtering works correctly
5. Field selection reduces output columns as specified
6. Large datasets (>1000 transactions) export without memory issues
7. All tests pass with >80% coverage on export service

## Dependencies

- Phase 1: Transaction entity and repository
- Phase 2: JWT authentication for endpoint security
- Phase 7: TransactionSearchRequest for filter reuse

## Technical Notes

- Use `StreamingResponseBody` for large dataset handling
- CSV filename: `transactions_YYYY-MM-DD.csv`
- JSON filename: `transactions_YYYY-MM-DD.json`
- Reuse existing `TransactionSearchSpecification` for filtering
- Use Jackson for JSON serialization with custom field filtering