# Phase 8, Plan 2: Frontend Export UI

**Plan ID:** 08-02
**Created:** 2026-05-13
**Status:** Pending

## Objective

Implement the user interface for data export functionality, including format selection, date range picker, field selection checkboxes, and file download handling.

## Tasks

### 1. Create Export Dialog Component
- File: `ExportDialog.tsx`
- Modal/dialog with export options
- Format selection: CSV/JSON radio buttons
- Date range picker (optional, default to current filter range)
- Field selection checkboxes (all selected by default)
- Export button with loading state
- Cancel button

### 2. Create Export Field Selection Component
- File: `ExportFieldSelector.tsx`
- Checkbox list for available fields
- Select All / Deselect All toggle
- Fields: Date, Description, Amount, Type, Category, Account, Notes, Created At
- Default: all selected

### 3. Add Export Button to Transaction List Page
- File: `TransactionListPage.tsx`
- Add "Export" button in header/action area
- Open ExportDialog on click
- Pass current filters to export dialog

### 4. Create Export API Client
- File: `exportApi.ts`
- Function: `exportTransactions(request: ExportRequest): Promise<Blob>`
- POST to `/api/transactions/export`
- Handle file download via blob URL
- Support abort/cancel

### 5. Create Export Hook
- File: `useExport.ts`
- Hook for export state management
- Loading state, error handling
- Download progress tracking
- Auto-trigger download on success

### 6. Add Export Types
- File: `export.types.ts`
- ExportRequest interface
- ExportFormat type (CSV | JSON)
- ExportableField enum
- ExportResponse type

### 7. Add Unit Tests
- File: `ExportDialog.test.tsx`
- Test dialog opens/closes
- Test format selection
- Test field selection
- Test date range picker
- Test export button triggers API call

## Verification

1. **Dialog Functionality:**
   - Click Export button opens dialog
   - Format selection toggles between CSV/JSON
   - Field checkboxes work correctly
   - Date range picker filters dates
   - Cancel closes dialog

2. **Export Flow:**
   - Select CSV format, click Export
   - Verify file downloads with correct filename
   - Open CSV in Excel, verify data
   - Select JSON format, click Export
   - Verify file downloads with correct filename
   - Open JSON in code editor, verify structure

3. **Filter Integration:**
   - Apply filters on transaction list
   - Open export dialog
   - Export with current filters
   - Verify exported data matches filtered list

4. **Field Selection:**
   - Deselect some fields
   - Export CSV
   - Verify only selected columns present
   - Export JSON
   - Verify only selected properties present

5. **Error Handling:**
   - Test network error during export
   - Test empty result set
   - Verify error messages display

## Success Criteria

1. Export button visible and accessible in transaction list
2. Dialog allows format selection (CSV/JSON)
3. Dialog allows field selection with checkboxes
4. Date range picker works correctly
5. File downloads automatically after export
6. Downloaded files open correctly in target applications
7. Current filters are respected in export
8. Loading states display during export
9. Error states handled gracefully
10. All tests pass

## Dependencies

- Phase 3: TransactionListPage component
- Phase 7: Filter state management
- Plan 08-01: Backend export API endpoints

## Technical Notes

- Use `Blob` and `URL.createObjectURL` for file download
- Show loading spinner during export API call
- Disable export button while loading
- Use existing date picker component if available
- Follow existing dialog/modal patterns in codebase
- Use React Query for API state management