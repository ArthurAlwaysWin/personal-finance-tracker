# Phase 9, Plan 2: Dashboard Charts Implementation

**Plan ID:** 09-02
**Created:** 2026-05-13
**Status:** Pending

## Objective

Implement interactive dashboard charts that display category breakdown pie chart for current month and monthly income/expense bar chart for last 6 months, with responsive design for mobile devices and click-to-filter functionality.

## Tasks

### 1. Install and Configure Chart Library
- Install Recharts package (`npm install recharts`)
- Set up responsive container components
- Configure chart themes for light/dark mode compatibility

### 2. Create Chart Data API Endpoints
- File: `DashboardController.java` (backend)
- Add endpoint: `GET /api/dashboard/charts/category-breakdown?month={month}`
  - Returns: category name, total amount, percentage for current month
- Add endpoint: `GET /api/dashboard/charts/monthly-summary?months={count}`
  - Returns: monthly income/expense totals for last N months
- Create DTOs for chart data responses
- Add service methods to aggregate transaction data

### 3. Create Pie Chart Component
- File: `src/components/charts/CategoryPieChart.tsx`
- Implement pie chart using Recharts `PieChart` component
- Show category breakdown for current month
- Add interactive tooltips with category name and amount
- Implement click handler to filter transactions by category
- Add legend with category names and percentages
- Ensure responsive sizing for mobile

### 4. Create Bar Chart Component
- File: `src/components/charts/MonthlyBarChart.tsx`
- Implement grouped bar chart using Recharts `BarChart` component
- Show income (green) and expense (red) bars for last 6 months
- Add interactive tooltips with exact amounts
- Format month labels (e.g., "Jan 2026")
- Ensure responsive sizing for mobile
- Add total amounts in chart header

### 5. Create Chart Container Components
- File: `src/components/charts/ChartContainer.tsx`
- Implement responsive container with proper aspect ratios
- Add loading states and error handling
- Implement dark mode compatible styling
- Add chart title and description sections

### 6. Integrate Charts into Dashboard
- File: `src/pages/DashboardPage.tsx`
- Add chart section below existing summary cards
- Implement responsive grid layout (1 column mobile, 2 columns desktop)
- Add "View Transactions" button that links to filtered transaction list
- Ensure charts load asynchronously without blocking dashboard

### 7. Implement Click-to-Filter Functionality
- Update pie chart click handler to navigate to transactions page
- Pass category filter as URL parameter
- Update transaction list to read filter from URL
- Add visual indicator of active filter from chart

### 8. Add Dark Mode Support for Charts
- Update chart colors for dark mode compatibility
- Ensure tooltips are readable in both themes
- Add proper contrast for chart labels and legends
- Test chart visibility in both light and dark modes

### 9. Add Unit Tests
- File: `src/components/charts/__tests__/CategoryPieChart.test.tsx`
- File: `src/components/charts/__tests__/MonthlyBarChart.test.tsx`
- Test chart rendering with sample data
- Test click handler functionality
- Test responsive behavior
- Test dark mode styling

## Verification

1. **Pie Chart Test:**
   - Navigate to dashboard
   - Verify pie chart shows category breakdown for current month
   - Hover over segments to see tooltips
   - Click on segment to filter transactions
   - Verify transaction list shows filtered results

2. **Bar Chart Test:**
   - Verify bar chart shows last 6 months of data
   - Hover over bars to see income/expense amounts
   - Verify month labels are correct
   - Verify colors distinguish income vs expense

3. **Responsive Design Test:**
   - Resize browser to mobile width
   - Verify charts stack vertically
   - Verify charts remain readable
   - Test on actual mobile device

4. **Dark Mode Test:**
   - Switch to dark mode
   - Verify chart colors adapt appropriately
   - Verify tooltips are readable
   - Verify labels have proper contrast

5. **Data Accuracy Test:**
   - Compare pie chart totals with transaction list
   - Compare bar chart totals with monthly summaries
   - Verify calculations are correct

## Success Criteria

1. Dashboard displays category breakdown pie chart for current month
2. Dashboard displays monthly income/expense bar chart for last 6 months
3. Charts are responsive and readable on mobile devices
4. User can click pie chart segment to filter transactions by category
5. Charts integrate with dark mode theme
6. Charts load asynchronously without blocking dashboard
7. All interactive elements (tooltips, clicks) work correctly
8. Chart data matches transaction data accurately
9. All tests pass with >80% coverage on chart components

## Dependencies

- Phase 1: Transaction data model and repository
- Phase 3: Dashboard page structure
- Phase 6: Multi-currency support for accurate chart calculations
- Phase 9 Plan 1: Dark mode for theme compatibility

## Technical Notes

- Use Recharts `ResponsiveContainer` for automatic sizing
- Implement chart data caching to avoid repeated API calls
- Use consistent color palette across charts
- Consider using CSS custom properties for theme-aware colors
- Implement proper error boundaries for chart components
- Use React Query for chart data fetching with stale-while-revalidate
