# Phase 9, Plan 1: Dark Mode Implementation

**Plan ID:** 09-01
**Created:** 2026-05-13
**Status:** Pending

## Objective

Implement a dark mode toggle that allows users to switch between light and dark themes, persists the preference across browser sessions, follows system preference by default, and ensures all components render correctly in both themes.

## Tasks

### 1. Set Up Theme Context and Provider
- File: `src/contexts/ThemeContext.tsx`
- Create React context for theme state (light/dark/system)
- Implement theme persistence using localStorage
- Add system preference detection using `window.matchMedia('(prefers-color-scheme: dark)')`
- Provide theme toggle function via context

### 2. Configure Tailwind CSS for Dark Mode
- File: `tailwind.config.js` (or equivalent for Tailwind v4)
- Enable dark mode with `class` strategy (adds `dark` class to HTML element)
- Ensure all existing utility classes work with dark mode variants
- Add CSS variables for theme-specific colors if needed

### 3. Create Theme Toggle Component
- File: `src/components/ThemeToggle.tsx`
- Implement toggle button with sun/moon icons
- Show current theme state (light/dark/system)
- Add smooth transition animation between themes
- Place in header/sidebar for easy access

### 4. Update Existing Components for Dark Mode
- Files: All component files in `src/components/`
- Add dark mode variants to all UI elements:
  - Background colors (`bg-white dark:bg-gray-900`)
  - Text colors (`text-gray-900 dark:text-gray-100`)
  - Border colors (`border-gray-200 dark:border-gray-700`)
  - Card backgrounds, form inputs, buttons, tables
- Ensure proper contrast ratios for accessibility
- Test all interactive states (hover, focus, active) in dark mode

### 5. Update Layout Components
- Files: `src/components/Layout.tsx`, `src/components/Sidebar.tsx`, `src/components/Header.tsx`
- Apply dark mode styles to main layout structure
- Update navigation elements for dark mode
- Ensure mobile bottom tab works in dark mode

### 6. Update Form Components
- Files: All form components in `src/components/forms/`
- Style input fields, selects, checkboxes for dark mode
- Ensure validation states are visible in dark mode
- Update date pickers and dropdowns

### 7. Update Dashboard Components
- Files: `src/pages/DashboardPage.tsx` and related components
- Apply dark mode to summary cards, statistics, and charts
- Ensure data visualization colors work in both themes

### 8. Add Unit Tests
- File: `src/contexts/__tests__/ThemeContext.test.tsx`
- Test theme persistence in localStorage
- Test system preference detection
- Test theme toggle functionality
- Test default theme behavior

## Verification

1. **Theme Toggle Test:**
   - Click theme toggle button
   - Verify page switches between light and dark themes
   - Verify toggle button icon changes accordingly
   - Verify smooth transition animation

2. **Persistence Test:**
   - Set theme to dark mode
   - Refresh page
   - Verify theme remains dark
   - Close and reopen browser
   - Verify theme persists

3. **System Preference Test:**
   - Set theme to "system" mode
   - Change OS dark mode setting
   - Verify theme updates automatically
   - Verify default follows system preference

4. **Component Rendering Test:**
   - Navigate through all pages in dark mode
   - Verify all text is readable (proper contrast)
   - Verify all interactive elements work
   - Verify no visual glitches or broken layouts

5. **Mobile Responsiveness Test:**
   - Test on mobile viewport
   - Verify bottom tab navigation works in dark mode
   - Verify all touch targets are accessible

## Success Criteria

1. User can toggle between light, dark, and system themes
2. Theme preference persists across browser sessions (localStorage)
3. Default theme follows system preference when no preference is saved
4. All components render correctly in both light and dark themes
5. Proper contrast ratios maintained for accessibility (WCAG AA)
6. Smooth transition animation between themes (<300ms)
7. Theme toggle is easily accessible in header/sidebar
8. All tests pass with >80% coverage on theme context

## Dependencies

- Phase 3: React frontend foundation and component structure
- Tailwind CSS v4 configuration

## Technical Notes

- Use Tailwind's `dark:` variant for theme-specific styles
- Add `dark` class to `<html>` element for class-based dark mode
- Use `localStorage` for persistence with key `theme-preference`
- Use `window.matchMedia('(prefers-color-scheme: dark)')` for system detection
- Consider using CSS custom properties for theme colors if complex theming needed
- Ensure no flash of incorrect theme on page load (add script in index.html)
