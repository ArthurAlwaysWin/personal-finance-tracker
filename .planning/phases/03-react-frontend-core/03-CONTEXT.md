# Phase 3: React Frontend Core - Context

**Gathered:** 2026-05-11
**Status:** Ready for planning

<domain>
## Phase Boundary

Users can manage their finances through a responsive web interface with a dashboard providing at-a-glance financial overview. Covers React SPA setup, authentication UI (login/register), dashboard with summary cards, transaction management (list/add/edit/delete), and account/category CRUD UIs.

Backend API changes are out of scope — all endpoints exist from Phases 1-2. Budgets UI is Phase 4. Production hardening (Docker, CI/CD) is Phase 5.

</domain>

<decisions>
## Implementation Decisions

### Project Setup & Tooling
- **D-51:** Vite + React + TypeScript for project scaffolding (fast HMR, CORS already configured for :5173)
- **D-52:** Tailwind CSS for styling — utility-first, responsive built-in, fast prototyping
- **D-53:** Axios for HTTP client — interceptors enable transparent JWT refresh flow
- **D-54:** React Router v6 for SPA routing

### State Management & Auth Flow
- **D-55:** React Context + useReducer for global state management (auth state, user info)
- **D-56:** JWT tokens stored in localStorage — persists across browser restarts (satisfies SC-5: session persistence)
- **D-57:** Axios response interceptor auto-refreshes on 401 — calls /api/auth/refresh, retries original request transparently
- **D-58:** PrivateRoute wrapper component — redirects to /login if no token, wraps all protected routes

### Dashboard & Layout Design
- **D-59:** Sidebar navigation (desktop) + bottom tab bar (mobile) — standard finance app pattern
- **D-60:** Dashboard uses 4-card grid layout: Total Balance, Monthly Income/Expense, Recent Transactions (last 10), Top Spending Categories
- **D-61:** Dashboard date range defaults to current month
- **D-62:** Illustrated empty states with CTA buttons — "No transactions yet → Add your first transaction"

### Transaction & CRUD UX
- **D-63:** Transaction add/edit uses modal dialog — quick entry without leaving current page
- **D-64:** React Hook Form for form validation with inline per-field error messages
- **D-65:** Confirmation dialog before soft-delete operations — prevents accidental data loss
- **D-66:** Transaction list grouped by date with infinite scroll — natural grouping for daily finance tracking

### Claude's Discretion
- Component file organization (feature-based vs type-based folders)
- Tailwind color palette and theme customization
- Icon library choice (Heroicons, Lucide, etc.)
- Loading skeleton vs spinner patterns
- Toast notification library for success/error feedback
- Exact responsive breakpoints beyond Tailwind defaults

</decisions>

<code_context>
## Existing Code Insights

### Reusable Assets
- None — greenfield React project, no frontend code exists yet

### Established Patterns
- Backend API convention: plural nouns (`/api/accounts`, `/api/transactions`, `/api/categories`)
- Bare JSON responses, no wrapper envelope — HTTP status codes carry state
- Pagination: `?page=0&size=20` with Spring Page response
- Date filtering: `?from=YYYY-MM-DD&to=YYYY-MM-DD`
- Auth: Bearer token in Authorization header
- Error format: `{ "errors": { "field": "message" } }` for validation, `{ "message": "..." }` for auth

### Integration Points
- Backend runs on port 8080, CORS allows localhost:5173
- Auth endpoints: POST /api/auth/register, /login, /refresh, /logout; GET /api/auth/me
- Protected endpoints: /api/accounts, /api/categories, /api/transactions (all CRUD)
- AuthResponse format: `{ accessToken, refreshToken, tokenType: "Bearer" }`
- All financial data filtered by authenticated user's ID server-side

</code_context>

<specifics>
## Specific Ideas

- This is a portfolio project — demonstrate React competence with clean component architecture
- Chinese personal finance context — category names may appear in Chinese (Food/餐饮, Transport/交通)
- Financial precision matters — display monetary amounts with proper formatting (2 decimal places)
- Responsive design is a hard requirement (PROD-04) — must work on mobile and desktop

</specifics>

<deferred>
## Deferred Ideas

- Budget progress bars and overspend alerts — Phase 4
- Charts and data visualizations (pie/bar for spending) — v2 (DASH-05, DASH-06)
- Dark mode toggle — v2 (UI-01)
- PWA support / offline — v2 (UI-02)
- Advanced filtering (by category, amount range) — v2 (TRAN-08)
- Quick-entry with autocomplete — v2 (TRAN-09)

</deferred>

---

*Phase: 03-react-frontend-core*
*Context gathered: 2026-05-11*
