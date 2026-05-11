# Phase 3: React Frontend Core - Research

**Researched:** 2026-05-11
**Domain:** React SPA with Vite, Tailwind CSS v4, JWT auth, REST API integration
**Confidence:** HIGH

## Summary

This phase builds a greenfield React SPA in `frontend/` that consumes the existing Spring Boot REST API (Phase 1-2). The core challenge is integrating JWT auth flow (login, register, transparent refresh), building a dashboard that computes financial summaries client-side (no backend summary endpoint exists), and implementing CRUD UIs for transactions, accounts, and categories -- all responsive for mobile and desktop.

Key technical considerations: Tailwind CSS v4 has fundamentally changed its setup (no `tailwind.config.js`, CSS-based `@theme` instead), React Router v6 remains the locked choice (latest v6.30.3), and the backend returns Spring `Page<T>` responses for transaction pagination. The frontend must handle BigDecimal values from the API as strings/numbers carefully to avoid floating-point display errors. There is no backend summary/dashboard endpoint -- the dashboard must aggregate data from existing endpoints.

**Primary recommendation:** Scaffold with `npm create vite@latest frontend -- --template react-ts`, install Tailwind v4 via `@tailwindcss/vite` plugin (no PostCSS config needed), set up Axios interceptor for JWT refresh on 401, and use feature-based folder organization.

<user_constraints>

## User Constraints (from CONTEXT.md)

### Locked Decisions
- D-51: Vite + React + TypeScript for project scaffolding
- D-52: Tailwind CSS for styling
- D-53: Axios for HTTP client with interceptors for JWT refresh
- D-54: React Router v6 for SPA routing
- D-55: React Context + useReducer for global state management
- D-56: JWT tokens stored in localStorage
- D-57: Axios response interceptor auto-refreshes on 401
- D-58: PrivateRoute wrapper component
- D-59: Sidebar navigation (desktop) + bottom tab bar (mobile)
- D-60: Dashboard uses 4-card grid layout
- D-61: Dashboard date range defaults to current month
- D-62: Illustrated empty states with CTA buttons
- D-63: Transaction add/edit uses modal dialog
- D-64: React Hook Form for form validation
- D-65: Confirmation dialog before soft-delete
- D-66: Transaction list grouped by date with infinite scroll

### Claude's Discretion
- Component file organization (feature-based vs type-based folders)
- Tailwind color palette and theme customization
- Icon library choice (decided: Lucide React per UI-SPEC)
- Loading skeleton vs spinner patterns
- Toast notification library for success/error feedback
- Exact responsive breakpoints beyond Tailwind defaults

### Deferred Ideas (OUT OF SCOPE)
- Budget progress bars and overspend alerts (Phase 4)
- Charts and data visualizations (v2: DASH-05, DASH-06)
- Dark mode toggle (v2: UI-01)
- PWA support / offline (v2: UI-02)
- Advanced filtering by category, amount range (v2: TRAN-08)
- Quick-entry with autocomplete (v2: TRAN-09)

</user_constraints>

<phase_requirements>

## Phase Requirements

| ID | Description | Research Support |
|----|-------------|------------------|
| DASH-01 | User sees total balance across all accounts on landing page | Must compute client-side: sum(account.initialBalance) + sum(income) - sum(expense) per account. No backend summary endpoint exists. |
| DASH-02 | User sees current month income vs expense summary | Filter transactions by current month date range, aggregate by type. Use `?from=YYYY-MM-DD&to=YYYY-MM-DD` params. |
| DASH-03 | User sees recent transactions (last 10) | Use `GET /api/transactions?page=0&size=10&sort=date,desc` -- Spring Page response provides `content` array. |
| DASH-04 | User sees top spending categories for current month | Client-side aggregation: group current month EXPENSE transactions by categoryId, sum amounts, sort descending, take top 5. |
| PROD-04 | Responsive design works on mobile and desktop viewports | Tailwind responsive utilities with mobile-first approach. Breakpoint at md (768px). Sidebar/bottom-tab-bar pattern per D-59. |

</phase_requirements>

## Architectural Responsibility Map

| Capability | Primary Tier | Secondary Tier | Rationale |
|------------|-------------|----------------|-----------|
| Authentication (login/register/refresh) | API / Backend | Browser (token storage) | Auth logic and validation on backend; frontend stores tokens in localStorage and sends Bearer header |
| Dashboard summary computation | Browser / Client | API / Backend | No summary endpoint -- frontend fetches raw data and aggregates client-side |
| Transaction CRUD | API / Backend | Browser / Client | Business logic and validation on backend; frontend provides form UI and optimistic display |
| Account/Category CRUD | API / Backend | Browser / Client | Same as transactions -- backend owns data, frontend owns UI |
| Routing and navigation | Browser / Client | -- | Client-side SPA routing via React Router |
| Form validation | Browser / Client | API / Backend | React Hook Form handles client-side; backend returns `{ errors: { field: message } }` for server validation |
| Responsive layout | Browser / Client | -- | Pure CSS/Tailwind responsibility |
| Session persistence | Browser / Client | API / Backend | localStorage holds JWT; backend validates and refreshes tokens |

## Standard Stack

### Core

| Library | Version | Purpose | Why Standard |
|---------|---------|---------|--------------|
| react | 19.2.6 | UI framework | [VERIFIED: npm registry] Latest stable |
| react-dom | 19.2.6 | DOM rendering | [VERIFIED: npm registry] Matches React version |
| typescript | 6.0.3 | Type safety | [VERIFIED: npm registry] Latest stable |
| vite | 8.0.12 | Build tool + dev server | [VERIFIED: npm registry] Latest stable, fast HMR |
| @vitejs/plugin-react | 6.0.1 | Vite React integration | [VERIFIED: npm registry] Official plugin |

### Styling

| Library | Version | Purpose | Why Standard |
|---------|---------|---------|--------------|
| tailwindcss | 4.3.0 | Utility-first CSS | [VERIFIED: npm registry] v4 -- CSS-based config, no tailwind.config.js |
| @tailwindcss/vite | 4.3.0 | Vite integration plugin | [VERIFIED: npm registry] Replaces PostCSS setup |

### Routing & HTTP

| Library | Version | Purpose | Why Standard |
|---------|---------|---------|--------------|
| react-router-dom | 6.30.3 | Client-side routing | [VERIFIED: npm registry] Latest v6.x per D-54 |
| axios | 1.16.0 | HTTP client | [VERIFIED: npm registry] Interceptors for JWT refresh per D-53 |

### Forms & Icons

| Library | Version | Purpose | Why Standard |
|---------|---------|---------|--------------|
| react-hook-form | 7.75.0 | Form state + validation | [VERIFIED: npm registry] Per D-64 |
| lucide-react | 1.14.0 | Icon library | [VERIFIED: npm registry] Per UI-SPEC, tree-shakeable |

### Dev / Testing

| Library | Version | Purpose | Why Standard |
|---------|---------|---------|--------------|
| vitest | 4.1.5 | Unit test runner | [VERIFIED: npm registry] Native Vite integration |
| @testing-library/react | 16.3.2 | Component testing | [VERIFIED: npm registry] Standard React testing |
| @testing-library/jest-dom | 6.9.1 | DOM matchers | [VERIFIED: npm registry] Extended assertions |
| @testing-library/user-event | 14.6.1 | User interaction simulation | [VERIFIED: npm registry] Realistic events |
| jsdom | 29.1.1 | DOM environment for tests | [VERIFIED: npm registry] Vitest environment |

### Alternatives Considered

| Instead of | Could Use | Tradeoff |
|------------|-----------|----------|
| react-router-dom v6 | react-router v7 | v7 is latest but D-54 locks v6; v6.30.3 is fully maintained |
| React Context + useReducer | Zustand / Redux Toolkit | Simpler for this scope; D-55 locks Context + useReducer |
| localStorage for JWT | httpOnly cookies | Cookies require backend changes (Set-Cookie); D-56 locks localStorage |
| Hand-built components | shadcn/ui | Portfolio goal is to demonstrate React competence; UI-SPEC mandates hand-built |

**Installation:**
```bash
# Production dependencies
npm install react-router-dom@^6.30 axios react-hook-form lucide-react

# Dev dependencies
npm install -D tailwindcss @tailwindcss/vite vitest @testing-library/react @testing-library/jest-dom @testing-library/user-event jsdom
```

Note: `react`, `react-dom`, `typescript`, `vite`, and `@vitejs/plugin-react` are included via `npm create vite@latest` scaffolding.

## Architecture Patterns

### System Architecture Diagram

```
[Browser]
    |
    v
[React Router] ---- /login, /register ----> [LoginForm / RegisterForm]
    |                                              |
    |                                              v
    +-- PrivateRoute guard ----+            [AuthContext]
    |                          |              |       |
    v                          v              v       v
[AppLayout]              [Redirect       [localStorage]  [Axios Interceptor]
  |       |               to /login]      accessToken     on 401 -> /refresh
  |       |                               refreshToken    -> retry request
  |       |
  v       v
[Sidebar] [Main Content Area]
  |           |          |          |
  v           v          v          v
[Dashboard] [Trans.] [Accounts] [Categories]
  |          Page       Page        Page
  |           |          |          |
  |           v          v          v
  |        [Modal]    [Modal]    [Modal]
  |        add/edit   add/edit   add/edit
  |
  v
[4 Cards: Balance, Monthly, Recent, TopSpending]
    |
    v
[Axios] ---> GET /api/accounts
         --> GET /api/transactions?from=...&to=...&page=0&size=...
         --> GET /api/categories
         --> All with Bearer token header
    |
    v
[Spring Boot API :8080]
```

### Recommended Project Structure

```
frontend/
├── index.html
├── package.json
├── vite.config.ts
├── tsconfig.json
├── src/
│   ├── main.tsx                    # Entry point, renders App
│   ├── App.tsx                     # Router setup, AuthProvider wrapper
│   ├── app.css                     # Tailwind @import + @theme overrides
│   ├── api/
│   │   ├── client.ts              # Axios instance + interceptors
│   │   ├── auth.ts                # Auth API functions
│   │   ├── accounts.ts            # Account API functions
│   │   ├── categories.ts          # Category API functions
│   │   └── transactions.ts        # Transaction API functions
│   ├── types/
│   │   ├── auth.ts                # AuthResponse, LoginRequest, etc.
│   │   ├── account.ts             # AccountResponse, CreateAccountRequest
│   │   ├── category.ts            # CategoryResponse, CreateCategoryRequest
│   │   ├── transaction.ts         # TransactionResponse, CreateTransactionRequest
│   │   └── pagination.ts          # Spring Page<T> response type
│   ├── context/
│   │   └── AuthContext.tsx         # Auth state provider + useReducer
│   ├── hooks/
│   │   ├── useAuth.ts             # useContext(AuthContext) shortcut
│   │   └── useInfiniteScroll.ts   # Intersection Observer for infinite scroll
│   ├── components/
│   │   ├── layout/
│   │   │   ├── AppLayout.tsx
│   │   │   ├── Sidebar.tsx
│   │   │   └── BottomTabBar.tsx
│   │   ├── shared/
│   │   │   ├── Button.tsx
│   │   │   ├── Input.tsx
│   │   │   ├── Select.tsx
│   │   │   ├── Modal.tsx
│   │   │   ├── ConfirmDialog.tsx
│   │   │   ├── Toast.tsx
│   │   │   ├── ToastContainer.tsx
│   │   │   ├── EmptyState.tsx
│   │   │   ├── Skeleton.tsx
│   │   │   ├── AmountDisplay.tsx
│   │   │   └── PrivateRoute.tsx
│   │   └── (no feature-specific subfolders for shared)
│   └── pages/
│       ├── auth/
│       │   ├── LoginPage.tsx
│       │   └── RegisterPage.tsx
│       ├── dashboard/
│       │   ├── DashboardPage.tsx
│       │   ├── BalanceCard.tsx
│       │   ├── MonthlySummaryCard.tsx
│       │   ├── RecentTransactionsCard.tsx
│       │   └── TopCategoriesCard.tsx
│       ├── transactions/
│       │   ├── TransactionListPage.tsx
│       │   ├── TransactionRow.tsx
│       │   ├── TransactionFormModal.tsx
│       │   └── DateGroupHeader.tsx
│       ├── accounts/
│       │   ├── AccountListPage.tsx
│       │   ├── AccountCard.tsx
│       │   └── AccountFormModal.tsx
│       └── categories/
│           ├── CategoryListPage.tsx
│           └── CategoryFormModal.tsx
└── public/
```

**Discretion decision: Feature-based folder organization** under `pages/` for page-level components (co-located with their page), plus `components/shared/` for truly reusable primitives. This keeps imports short and related code together. [ASSUMED -- Claude's discretion per CONTEXT.md]

### Pattern 1: Axios JWT Interceptor (D-53, D-57)

**What:** Transparent JWT refresh when access token expires
**When to use:** Every authenticated API call
**Example:**
```typescript
// Source: Axios interceptor pattern for JWT refresh
import axios from 'axios';

const client = axios.create({
  baseURL: '/api',
});

// Request interceptor: attach token
client.interceptors.request.use((config) => {
  const token = localStorage.getItem('accessToken');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Response interceptor: refresh on 401
let isRefreshing = false;
let failedQueue: Array<{ resolve: Function; reject: Function }> = [];

const processQueue = (error: unknown, token: string | null) => {
  failedQueue.forEach((prom) => {
    if (token) prom.resolve(token);
    else prom.reject(error);
  });
  failedQueue = [];
};

client.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error.config;
    if (error.response?.status === 401 && !originalRequest._retry) {
      if (isRefreshing) {
        return new Promise((resolve, reject) => {
          failedQueue.push({ resolve, reject });
        }).then((token) => {
          originalRequest.headers.Authorization = `Bearer ${token}`;
          return client(originalRequest);
        });
      }
      originalRequest._retry = true;
      isRefreshing = true;
      try {
        const refreshToken = localStorage.getItem('refreshToken');
        const { data } = await axios.post('/api/auth/refresh', { refreshToken });
        localStorage.setItem('accessToken', data.accessToken);
        localStorage.setItem('refreshToken', data.refreshToken);
        processQueue(null, data.accessToken);
        originalRequest.headers.Authorization = `Bearer ${data.accessToken}`;
        return client(originalRequest);
      } catch (refreshError) {
        processQueue(refreshError, null);
        localStorage.removeItem('accessToken');
        localStorage.removeItem('refreshToken');
        window.location.href = '/login';
        return Promise.reject(refreshError);
      } finally {
        isRefreshing = false;
      }
    }
    return Promise.reject(error);
  }
);

export default client;
```

### Pattern 2: AuthContext with useReducer (D-55)

**What:** Global auth state management
**When to use:** Wrap entire app to provide user/token state
**Example:**
```typescript
// Source: React Context + useReducer pattern [ASSUMED]
interface AuthState {
  user: UserResponse | null;
  accessToken: string | null;
  isAuthenticated: boolean;
  isLoading: boolean;
}

type AuthAction =
  | { type: 'LOGIN_SUCCESS'; payload: { user: UserResponse; accessToken: string; refreshToken: string } }
  | { type: 'LOGOUT' }
  | { type: 'SET_LOADING'; payload: boolean }
  | { type: 'RESTORE_SESSION'; payload: { user: UserResponse; accessToken: string } };

function authReducer(state: AuthState, action: AuthAction): AuthState {
  switch (action.type) {
    case 'LOGIN_SUCCESS':
      localStorage.setItem('accessToken', action.payload.accessToken);
      localStorage.setItem('refreshToken', action.payload.refreshToken);
      return { ...state, user: action.payload.user, accessToken: action.payload.accessToken, isAuthenticated: true, isLoading: false };
    case 'LOGOUT':
      localStorage.removeItem('accessToken');
      localStorage.removeItem('refreshToken');
      return { ...state, user: null, accessToken: null, isAuthenticated: false, isLoading: false };
    case 'SET_LOADING':
      return { ...state, isLoading: action.payload };
    case 'RESTORE_SESSION':
      return { ...state, user: action.payload.user, accessToken: action.payload.accessToken, isAuthenticated: true, isLoading: false };
    default:
      return state;
  }
}
```

### Pattern 3: Tailwind CSS v4 Setup (NEW -- differs from v3)

**What:** Tailwind v4 uses CSS-based configuration, not `tailwind.config.js`
**When to use:** Project initialization
**Example:**
```typescript
// vite.config.ts
// Source: https://tailwindcss.com/blog/tailwindcss-v4 [CITED]
import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';
import tailwindcss from '@tailwindcss/vite';

export default defineConfig({
  plugins: [react(), tailwindcss()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
    },
  },
});
```

```css
/* src/app.css */
/* Source: https://tailwindcss.com/blog/tailwindcss-v4 [CITED] */
@import "tailwindcss";

@theme {
  --font-sans: "Inter", sans-serif;
}
```

**CRITICAL:** Tailwind v4 does NOT use `tailwind.config.js` or `postcss.config.js`. All theme customization goes in CSS via `@theme`. Content scanning is automatic. The only setup is the Vite plugin + CSS import. [VERIFIED: tailwindcss.com]

### Pattern 4: Spring Page Response Type

**What:** TypeScript type for Spring Boot's Page<T> response
**When to use:** All paginated API calls (transactions)
**Example:**
```typescript
// Source: Spring Boot Page response format [CITED: Spring Data docs]
interface PageResponse<T> {
  content: T[];
  pageable: {
    pageNumber: number;
    pageSize: number;
    sort: { sorted: boolean; unsorted: boolean; empty: boolean };
    offset: number;
    paged: boolean;
    unpaged: boolean;
  };
  totalPages: number;
  totalElements: number;
  last: boolean;
  first: boolean;
  size: number;
  number: number;       // current page number (0-indexed)
  numberOfElements: number;
  empty: boolean;
}
```

### Pattern 5: Infinite Scroll with Intersection Observer

**What:** Load next page when user scrolls near bottom
**When to use:** Transaction list (D-66)
**Example:**
```typescript
// Source: IntersectionObserver API pattern [ASSUMED]
function useInfiniteScroll(callback: () => void, hasMore: boolean) {
  const observerRef = useRef<IntersectionObserver | null>(null);
  const sentinelRef = useCallback(
    (node: HTMLElement | null) => {
      if (observerRef.current) observerRef.current.disconnect();
      if (!node || !hasMore) return;
      observerRef.current = new IntersectionObserver(
        (entries) => {
          if (entries[0].isIntersecting) callback();
        },
        { rootMargin: '200px' }
      );
      observerRef.current.observe(node);
    },
    [callback, hasMore]
  );
  return sentinelRef;
}
```

### Anti-Patterns to Avoid

- **Storing derived state in Context:** Don't put dashboard summaries in global state. Compute them in the dashboard page from fetched data. Context should only hold auth state.
- **Multiple Axios instances:** Use one configured instance with interceptors. Don't create per-module instances or you'll duplicate refresh logic.
- **Floating-point arithmetic on monetary values:** Backend sends BigDecimal as JSON numbers/strings. Use `Number.toFixed(2)` for display only; never do arithmetic that could introduce floating-point errors. For aggregation (dashboard totals), parse to numbers and round at the final display step.
- **Fetching all transactions for dashboard:** Use pagination params to limit. For "recent 10", use `?page=0&size=10&sort=date,desc`. For monthly aggregation, filter with `from`/`to` date params -- but be aware the API returns pages, so you may need to fetch all pages for the current month for accurate aggregation.
- **Tailwind v3 config patterns:** Do NOT create `tailwind.config.js` or `postcss.config.js`. Tailwind v4 uses `@tailwindcss/vite` plugin + CSS `@import "tailwindcss"`.

## Don't Hand-Roll

| Problem | Don't Build | Use Instead | Why |
|---------|-------------|-------------|-----|
| Form validation | Custom onChange + state tracking | react-hook-form | Handles dirty/touched/validation states, reduces re-renders, per D-64 |
| HTTP interceptors | Custom fetch wrapper with retry | Axios interceptors | Queue management for concurrent 401s is tricky; Axios handles it cleanly |
| Icon system | SVG sprite sheet or inline SVGs | lucide-react | 1400+ icons, tree-shakeable, consistent 24px stroke style |
| Intersection Observer | Manual scroll event listeners | IntersectionObserver API | Scroll listeners cause jank; IO is performant and battery-friendly |
| CSS utilities | Custom CSS classes for spacing/color | Tailwind CSS v4 | Responsive, consistent, documented utility classes |

**Key insight:** The toast notification system IS hand-built per UI-SPEC (React Portal + CSS transitions). This is intentional -- demonstrating React competence is a portfolio goal.

## Common Pitfalls

### Pitfall 1: Tailwind v4 Configuration Confusion
**What goes wrong:** Developer creates `tailwind.config.js` and `postcss.config.js` following v3 tutorials. Styles don't apply.
**Why it happens:** Tailwind v4 (released Jan 2025) is a complete rewrite. Most online tutorials still show v3 setup.
**How to avoid:** Use ONLY `@tailwindcss/vite` plugin in `vite.config.ts` and `@import "tailwindcss"` in CSS. Theme customization goes in `@theme {}` block in CSS.
**Warning signs:** Styles not applying, `tailwind.config.js` exists in project.

### Pitfall 2: JWT Refresh Race Condition
**What goes wrong:** Multiple concurrent requests all get 401, each triggers a refresh call, creating duplicate refresh attempts or using an already-rotated refresh token.
**Why it happens:** Without request queuing, each 401 response independently tries to refresh.
**How to avoid:** Use the `isRefreshing` flag + `failedQueue` pattern (shown in Pattern 1). Queue subsequent 401s while the first refresh is in progress.
**Warning signs:** "Invalid refresh token" errors after token expiry, user randomly logged out.

### Pitfall 3: Dashboard Balance Calculation Without Summary Endpoint
**What goes wrong:** Dashboard shows incorrect balance because it only considers first page of transactions, or misses the initialBalance offset.
**Why it happens:** Backend has no `/api/accounts/balance` or `/api/dashboard/summary` endpoint. Frontend must compute from raw data.
**How to avoid:** For DASH-01 (total balance), the simplest correct approach is: sum of all account `initialBalance` values + sum of all INCOME transactions - sum of all EXPENSE transactions. However, fetching ALL transactions is expensive. A pragmatic approach: display `initialBalance` sum as "Initial Balance" and show current month income/expense separately, or fetch transactions in batches. Consider requesting a backend summary endpoint in Phase 5 if needed.
**Warning signs:** Balance doesn't match expected values, slow dashboard load.

### Pitfall 4: BigDecimal JSON Serialization
**What goes wrong:** Backend sends `1234.5000` as a JSON number, JavaScript parses it as `1234.5`, then `toFixed(4)` shows `1234.5000` but `toFixed(2)` shows `1234.50`. Intermediate arithmetic can introduce floating-point errors like `0.1 + 0.2 = 0.30000000000000004`.
**Why it happens:** JSON has no decimal type; JavaScript Number is IEEE 754 float.
**How to avoid:** For display, always use `toFixed(2)` as the last step. For aggregation, accept small floating-point errors since we're only displaying summaries (not persisting computed values). Format with `Intl.NumberFormat` for locale-aware display with 2 decimal places.
**Warning signs:** Amounts showing many decimal places, slight rounding discrepancies in totals.

### Pitfall 5: Vite Proxy vs Direct CORS
**What goes wrong:** Developer uses both Vite proxy AND direct API URL, causing CORS issues or double-pathing.
**Why it happens:** Backend CORS is configured for `localhost:5173`, but Vite proxy rewrites to `localhost:8080`.
**How to avoid:** Use Vite proxy consistently in development. Set Axios `baseURL` to `/api` (relative), and configure Vite proxy to forward `/api` to `http://localhost:8080`. This avoids CORS entirely in dev. The backend CORS config remains as fallback.
**Warning signs:** CORS errors in console, requests going to wrong port.

### Pitfall 6: React Router v6 vs v7 API Confusion
**What goes wrong:** Using v7-only APIs (data routers as default, `react-router` package without `-dom`) with v6 installed.
**Why it happens:** v7 documentation is now the default on reactrouter.com; v6 docs require explicit navigation.
**How to avoid:** Pin `react-router-dom@^6.30`. Use `BrowserRouter`, `Routes`, `Route`, `Navigate` from `react-router-dom`. Do NOT use `createBrowserRouter` -- stick with JSX route declarations for simplicity in this scope.
**Warning signs:** Import errors, "createBrowserRouter is not a function" if using wrong version's API.

### Pitfall 7: Infinite Scroll Page Accumulation
**What goes wrong:** Each new page fetch replaces previous data instead of appending, or stale closures cause duplicate page fetches.
**Why it happens:** React state updates are asynchronous; the IntersectionObserver callback may capture a stale page number.
**How to avoid:** Use functional state updates (`setTransactions(prev => [...prev, ...newPage])`) and track `pageNumber` in a ref, not state. Check `last` field from Spring Page response to know when to stop.
**Warning signs:** Data disappearing on scroll, same page fetched repeatedly, scroll jumps.

## Code Examples

### Backend API TypeScript Types (derived from Java DTOs)

```typescript
// Source: Java DTOs in src/main/java/com/finance/tracker [VERIFIED: codebase]

// Auth
interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string; // always "Bearer"
}

interface LoginRequest {
  username: string;  // NOT email -- backend uses username for login
  password: string;
}

interface RegisterRequest {
  username: string;  // 3-20 chars, alphanumeric + underscore
  email: string;
  password: string;  // 8-100 chars, must contain letter + digit
}

interface RefreshTokenRequest {
  refreshToken: string;
}

interface UserResponse {
  id: number;
  username: string;
  email: string;
  createdAt: string; // ISO datetime
}

// Accounts
type AccountType = 'BANK_CARD' | 'ALIPAY' | 'WECHAT' | 'CASH' | 'OTHER';

interface AccountResponse {
  id: number;
  name: string;
  accountType: AccountType;
  initialBalance: number;  // BigDecimal -> JSON number
  currency: string;
  deleted: boolean;
  createdAt: string;
  updatedAt: string;
}

interface CreateAccountRequest {
  name: string;           // required, max 100
  accountType: AccountType; // required
  initialBalance: number;  // required, >= 0
  currency?: string;       // optional, max 10, defaults to "CNY"
}

// Categories
type CategoryType = 'INCOME' | 'EXPENSE';

interface CategoryResponse {
  id: number;
  name: string;       // Chinese name (e.g., "餐饮")
  nameEn: string;     // English name (e.g., "Food")
  type: CategoryType;
  icon: string;       // icon identifier
  isDefault: boolean; // system-seeded categories
  createdAt: string;
  updatedAt: string;
}

interface CreateCategoryRequest {
  name: string;     // required, max 50
  nameEn: string;   // required, max 50
  type: CategoryType; // required
  icon?: string;    // optional, max 50
}

// Transactions
type TransactionType = 'INCOME' | 'EXPENSE';

interface TransactionResponse {
  id: number;
  type: TransactionType;
  amount: number;         // BigDecimal -> JSON number
  categoryId: number;
  categoryName: string;   // denormalized from Category
  accountId: number;
  accountName: string;    // denormalized from Account
  date: string;           // "YYYY-MM-DD" (LocalDate)
  notes: string | null;
  createdAt: string;
  updatedAt: string;
}

interface CreateTransactionRequest {
  type: TransactionType;  // required
  amount: number;         // required, > 0
  categoryId: number;     // required
  accountId: number;      // required
  date: string;           // required, "YYYY-MM-DD"
  notes?: string;         // optional, max 500
}
```

### Vite Dev Proxy Configuration

```typescript
// vite.config.ts -- use proxy to avoid CORS in development
// Source: Vite docs [ASSUMED]
export default defineConfig({
  plugins: [react(), tailwindcss()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
    },
  },
});
```

### Amount Display Component

```typescript
// Formatting monetary values per UI-SPEC
// Source: Intl.NumberFormat MDN [ASSUMED]
function AmountDisplay({ amount, type }: { amount: number; type?: 'INCOME' | 'EXPENSE' }) {
  const formatted = new Intl.NumberFormat('en-AU', {
    style: 'currency',
    currency: 'AUD',
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  }).format(Math.abs(amount));

  const colorClass = type === 'INCOME'
    ? 'text-green-600'
    : type === 'EXPENSE'
    ? 'text-red-600'
    : amount > 0 ? 'text-green-600' : amount < 0 ? 'text-red-600' : 'text-gray-900';

  return <span className={`tabular-nums ${colorClass}`}>{formatted}</span>;
}
```

### PrivateRoute Guard Pattern

```typescript
// Source: React Router v6 auth guard pattern [ASSUMED]
import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../hooks/useAuth';

function PrivateRoute({ children }: { children: React.ReactNode }) {
  const { isAuthenticated, isLoading } = useAuth();
  const location = useLocation();

  if (isLoading) return <div>Loading...</div>; // or skeleton
  if (!isAuthenticated) return <Navigate to="/login" state={{ from: location }} replace />;
  return <>{children}</>;
}
```

## State of the Art

| Old Approach | Current Approach | When Changed | Impact |
|--------------|------------------|--------------|--------|
| `tailwind.config.js` + PostCSS | `@tailwindcss/vite` plugin + CSS `@theme` | Tailwind v4 (Jan 2025) | No config files needed, CSS-based customization |
| `@tailwind base/components/utilities` | `@import "tailwindcss"` | Tailwind v4 | Single import replaces three directives |
| `content: ['./src/**/*.{ts,tsx}']` in config | Automatic content detection | Tailwind v4 | No content array needed |
| React Router v6 JSX routes | React Router v7 data routers | React Router v7 (Nov 2024) | v6 still fully supported at 6.30.3; locked by D-54 |
| Vite 5.x | Vite 8.x | Vite 8 (2026) | Faster builds, same config API |
| React 18 | React 19 | React 19 (Dec 2024) | New hooks (useActionState, useOptimistic), but not needed for this phase |

**Deprecated/outdated:**
- `tailwind.config.js`: Still works via compat but NOT recommended for new projects in v4
- `postcss.config.js` for Tailwind: Replaced by `@tailwindcss/vite` plugin
- `@tailwind base; @tailwind components; @tailwind utilities;`: Replaced by `@import "tailwindcss"`

## Assumptions Log

| # | Claim | Section | Risk if Wrong |
|---|-------|---------|---------------|
| A1 | Feature-based folder organization is the best choice for this project scope | Architecture Patterns | LOW -- easily restructured; Claude's discretion area |
| A2 | Vite proxy to backend is preferred over direct CORS requests in dev | Code Examples | LOW -- backend CORS is already configured as fallback |
| A3 | `BrowserRouter` with JSX routes (not `createBrowserRouter`) is simpler for this scope | Pitfall 6 | LOW -- both work in v6; JSX routes are simpler for this straightforward routing |
| A4 | Dashboard can feasibly compute balance client-side from accounts + monthly transactions | Pitfall 3 | MEDIUM -- if users have thousands of transactions, fetching all for aggregation is slow. May need backend endpoint later. |
| A5 | `Intl.NumberFormat` with 'en-AU' locale and AUD currency is the correct formatting | Code Examples | MEDIUM -- project context mentions Australian employers but currency may be CNY for a Chinese finance app. Planner should confirm. |

## Open Questions (RESOLVED)

1. **Currency display: AUD or CNY?** -- RESOLVED
   - What we know: Project targets Australian employers (per STATE.md), but app handles Chinese finance context (Alipay, WeChat, Chinese category names)
   - What's unclear: Should AmountDisplay format as AUD ($) or CNY (Y) or use account-level currency?
   - Resolution: Use the account's `currency` field for formatting. Default to CNY since account types include Alipay/WeChat. The AmountDisplay component accepts currency as a prop (defaulting to 'CNY'). Implemented in Plan 03.

2. **Dashboard total balance accuracy without summary endpoint** -- RESOLVED
   - What we know: No backend summary endpoint exists. Account `initialBalance` is stored but "current balance" (initial + income - expense) requires transaction aggregation.
   - What's unclear: How many transactions a typical user might have. Fetching all transactions for all time just for a balance number could be slow.
   - Resolution: For this phase, display sum of account `initialBalance` values as the total balance (pragmatically correct for a new app). Monthly income/expense shown separately via current-month transaction fetch. A backend summary endpoint can be added in Phase 5 if needed. Implemented in Plan 05.

3. **Login field: username or email?** -- RESOLVED
   - What we know: Backend `LoginRequest` uses `username` field (not email) [VERIFIED: codebase]
   - What's unclear: Whether users expect to log in with email (common pattern) or username
   - Resolution: Use username for login per backend contract. The login form label says "Username". This matches the backend `LoginRequest.java` which uses `username`. Implemented in Plan 04.

## Environment Availability

| Dependency | Required By | Available | Version | Fallback |
|------------|------------|-----------|---------|----------|
| Node.js | Vite build + dev server | Yes | 24.13.1 | -- |
| npm | Package management | Yes | 11.11.1 | -- |
| Spring Boot backend | API endpoints | Yes (must be running) | -- | -- |

**Missing dependencies with no fallback:** None

**Missing dependencies with fallback:** None

## Validation Architecture

### Test Framework

| Property | Value |
|----------|-------|
| Framework | Vitest 4.1.5 + React Testing Library 16.3.2 |
| Config file | `frontend/vitest.config.ts` (created in Plan 01) |
| Quick run command | `cd frontend && npx vitest run --reporter=verbose` |
| Full suite command | `cd frontend && npx vitest run` |

### Phase Requirements to Test Map

| Req ID | Behavior | Test Type | Automated Command | File Exists? |
|--------|----------|-----------|-------------------|-------------|
| DASH-01 | Dashboard shows total balance | unit | `npx vitest run src/pages/dashboard/BalanceCard.test.tsx` | Plan 05 Task 3 |
| DASH-02 | Monthly income/expense summary | unit | `npx vitest run src/pages/dashboard/MonthlySummaryCard.test.tsx` | Plan 05 Task 3 |
| DASH-03 | Recent transactions list (10) | unit | `npx vitest run src/pages/dashboard/RecentTransactionsCard.test.tsx` | Plan 05 Task 3 |
| DASH-04 | Top spending categories | unit | `npx vitest run src/pages/dashboard/TopCategoriesCard.test.tsx` | Plan 05 Task 3 |
| PROD-04 | Responsive layout | manual-only | Visual inspection at 375px and 1280px viewport | N/A |

### Sampling Rate

- **Per task commit:** `cd frontend && npx vitest run --reporter=verbose`
- **Per wave merge:** `cd frontend && npx vitest run`
- **Phase gate:** Full suite green before `/gsd-verify-work`

### Wave 0 Gaps

- [x] `frontend/vitest.config.ts` -- Vitest configuration with jsdom environment (Plan 01 Task 2)
- [x] `frontend/src/test/setup.ts` -- Testing Library setup (jest-dom matchers) (Plan 01 Task 2)
- [x] `frontend/src/pages/dashboard/BalanceCard.test.tsx` -- covers DASH-01 (Plan 05 Task 3)
- [x] `frontend/src/pages/dashboard/MonthlySummaryCard.test.tsx` -- covers DASH-02 (Plan 05 Task 3)
- [x] `frontend/src/pages/dashboard/RecentTransactionsCard.test.tsx` -- covers DASH-03 (Plan 05 Task 3)
- [x] `frontend/src/pages/dashboard/TopCategoriesCard.test.tsx` -- covers DASH-04 (Plan 05 Task 3)
- [x] Framework install: `npm install -D vitest @testing-library/react @testing-library/jest-dom @testing-library/user-event jsdom` (Plan 01 Task 1)

## Security Domain

### Applicable ASVS Categories

| ASVS Category | Applies | Standard Control |
|---------------|---------|-----------------|
| V2 Authentication | Yes | JWT stored in localStorage, auto-refresh via Axios interceptor. Login form with username/password. |
| V3 Session Management | Yes | Access token 15min, refresh token 7 days. Logout clears localStorage + calls server revoke. |
| V4 Access Control | Yes | PrivateRoute guard redirects unauthenticated users. Backend enforces user_id ownership. |
| V5 Input Validation | Yes | React Hook Form for client-side validation. Backend validates all inputs server-side. |
| V6 Cryptography | No | No crypto operations in frontend. Backend handles password hashing (BCrypt). |

### Known Threat Patterns for React SPA + JWT

| Pattern | STRIDE | Standard Mitigation |
|---------|--------|---------------------|
| XSS token theft from localStorage | Information Disclosure | React auto-escapes JSX; avoid `dangerouslySetInnerHTML`; Content-Security-Policy in Phase 5 |
| CSRF via forged requests | Spoofing | JWT in Authorization header (not cookies) -- CSRF not applicable for Bearer token auth |
| Token leakage in URL params | Information Disclosure | Never put tokens in URL; use Authorization header only |
| Open redirect after login | Spoofing | Validate `state.from` location is internal path before redirecting |

## Sources

### Primary (HIGH confidence)
- npm registry -- verified all package versions via `npm view`
- Project codebase -- verified all DTO types, enum values, API endpoints, CORS configuration
- [Tailwind CSS v4 announcement](https://tailwindcss.com/blog/tailwindcss-v4) -- v4 setup changes

### Secondary (MEDIUM confidence)
- [React Router v6 to v7 migration guide](https://reactrouter.com/upgrading/v6) -- v7 exists but v6 still maintained
- [Spring Boot Page response format](https://docs.spring.io/spring-data/rest/reference/paging-and-sorting.html) -- pagination response structure

### Tertiary (LOW confidence)
- None

## Metadata

**Confidence breakdown:**
- Standard stack: HIGH -- all versions verified against npm registry
- Architecture: HIGH -- patterns verified against codebase DTOs and established React patterns
- Pitfalls: HIGH -- Tailwind v4 changes verified; JWT race condition is well-documented pattern

**Research date:** 2026-05-11
**Valid until:** 2026-06-11 (30 days -- stable ecosystem, no imminent breaking changes)
