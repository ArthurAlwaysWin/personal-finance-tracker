# Phase 13: Dark Mode & Chart Fixes - Context

**Gathered:** 2026-05-15
**Status:** Ready for planning

<domain>
## Phase Boundary

Fix dark mode rendering and chart data issues:

1. **Dark Mode Fixes** — 4 components missing dark: CSS variants
2. **Click-to-Filter** — Pie chart category click pre-populates transaction filter via URL params

</domain>

<decisions>
## Implementation Decisions

### Dark Mode Approach
- Add `dark:bg-gray-800`, `dark:text-gray-100`, `dark:border-gray-700` variants to all affected elements
- Use `dark:hover:bg-gray-700` for hover states
- Chip colors: add dark variants (dark:bg-blue-900, dark:text-blue-200, etc.)

### Click-to-Filter
- CategoryPieChart already has onCategoryClick prop
- TransactionListPage already reads ?category= from URL
- Need to wire the URL param to pre-populate the filter state

</decisions>

<code_context>
## Existing Code Insights

### Reusable Assets
- Tailwind dark: prefix classes
- useSearchParams from react-router-dom (already used)

### Established Patterns
- Dark mode: `dark:bg-gray-800 dark:text-gray-100` pattern throughout app
- URL params: useSearchParams for filter state

### Integration Points
- TransactionSearchBar.tsx — input dark mode
- TransactionFilterPanel.tsx — panel, inputs, labels dark mode
- ActiveFilterChips.tsx — chip colors dark mode
- ExportFieldSelector.tsx — labels, hover states dark mode
- TransactionListPage.tsx — URL param reading for category pre-population

</code_context>

<specifics>
## Specific Ideas

### Dark Mode Fixes
- TransactionSearchBar: input border, focus ring, background
- TransactionFilterPanel: panel background, labels, select/input borders
- ActiveFilterChips: chip color classes for each filter type
- ExportFieldSelector: labels, hover states, checkbox area

</specifics>

<deferred>
## Deferred Ideas

- Chart unit tests (deferred per REQUIREMENTS.md)
- Real monthly data API for bar chart (would need new backend endpoint)

</deferred>
