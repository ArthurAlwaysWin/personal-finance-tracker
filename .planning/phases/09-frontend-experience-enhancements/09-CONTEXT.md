# Phase 9: Frontend Experience Enhancements - Context

**Gathered:** 2026-05-13
**Status:** Ready for planning

<domain>
## Phase Boundary

Improve visual experience with dark mode and data visualization. This phase enhances the user interface:

1. **Dark Mode** — Toggle between light and dark themes with persistence
2. **Dashboard Charts** — Category breakdown pie chart and monthly income/expense bar chart

</domain>

<decisions>
## Implementation Decisions

### Dark Mode Implementation
- **Recommended:** Tailwind CSS dark mode with CSS variables
- **Rationale:** Built-in Tailwind support, easy to maintain
- **Alternative:** CSS-in-JS (adds complexity)

### Theme Persistence
- **Recommended:** localStorage for theme preference
- **Rationale:** Persists across sessions, no server dependency
- **Alternative:** User profile on server (requires auth)

### Chart Library
- **Recommended:** Recharts (React charting library)
- **Rationale:** Lightweight, React-native, good documentation
- **Alternative:** Chart.js (heavier, requires wrapper)

### Chart Responsiveness
- **Recommended:** Responsive containers with breakpoint-based sizing
- **Rationale:** Works on all screen sizes
- **Alternative:** Fixed sizes (poor mobile experience)

</decisions>

<code_context>
## Existing Code Insights

**Frontend Structure:**
- Tailwind CSS v4 with utility classes
- React 19 with TypeScript
- Dashboard with balance and summary cards
- Responsive layout (sidebar/bottom tab)

**Integration Points:**
- Tailwind config — add dark mode settings
- DashboardPage — add chart components
- Theme context — add dark mode state management

</code_context>

<specifics>
## Specific Ideas

### Dark Mode UI
- Toggle button in header/sidebar
- Smooth transition between themes
- System preference detection (optional)
- Dark mode for all components (forms, cards, tables)

### Dashboard Charts
- Pie chart for category breakdown (current month)
- Bar chart for monthly income/expense (last 6 months)
- Interactive tooltips with details
- Responsive sizing for mobile

</specifics>

<deferred>
## Deferred Ideas

- Custom theme colors (future feature)
- Chart export to image
- Advanced chart types (line, area)

</deferred>
