# Phase 3: React Frontend Core - Pattern Map

**Mapped:** 2026-05-11
**Files analyzed:** 38 (new frontend files to create)
**Analogs found:** 0 / 38 (greenfield frontend -- no existing frontend code)

## Greenfield Note

This is a greenfield React frontend. There are **no existing frontend analogs** in the codebase. Instead, this pattern map documents:

1. **Backend API contracts** -- exact DTO shapes, endpoint signatures, error response formats that frontend types and API modules must mirror
2. **Code patterns from RESEARCH.md** -- verified reference implementations for each file category
3. **Cross-cutting patterns** -- auth flow, error handling, validation that apply across all files

## File Classification

| New File | Role | Data Flow | Pattern Source |
|----------|------|-----------|----------------|
| `frontend/vite.config.ts` | config | -- | RESEARCH Pattern 3 |
| `frontend/tsconfig.json` | config | -- | Vite scaffold default |
| `frontend/index.html` | config | -- | Vite scaffold default |
| `frontend/src/main.tsx` | config | -- | Vite scaffold default |
| `frontend/src/App.tsx` | provider | request-response | RESEARCH Pattern 2 (AuthContext wrapper + Router) |
| `frontend/src/app.css` | config | -- | RESEARCH Pattern 3 (Tailwind v4 CSS) |
| `frontend/src/api/client.ts` | service | request-response | RESEARCH Pattern 1 (Axios JWT interceptor) |
| `frontend/src/api/auth.ts` | service | request-response | Backend: AuthController |
| `frontend/src/api/accounts.ts` | service | CRUD | Backend: AccountController |
| `frontend/src/api/categories.ts` | service | CRUD | Backend: CategoryController |
| `frontend/src/api/transactions.ts` | service | CRUD | Backend: TransactionController |
| `frontend/src/types/auth.ts` | model | -- | Backend: auth DTOs |
| `frontend/src/types/account.ts` | model | -- | Backend: account DTOs |
| `frontend/src/types/category.ts` | model | -- | Backend: category DTOs |
| `frontend/src/types/transaction.ts` | model | -- | Backend: transaction DTOs |
| `frontend/src/types/pagination.ts` | model | -- | RESEARCH Pattern 4 (Spring Page) |
| `frontend/src/context/AuthContext.tsx` | provider | event-driven | RESEARCH Pattern 2 |
| `frontend/src/hooks/useAuth.ts` | hook | -- | RESEARCH Pattern 2 (context shortcut) |
| `frontend/src/hooks/useInfiniteScroll.ts` | hook | event-driven | RESEARCH Pattern 5 |
| `frontend/src/components/layout/AppLayout.tsx` | component | -- | RESEARCH architecture diagram |
| `frontend/src/components/layout/Sidebar.tsx` | component | -- | D-59 |
| `frontend/src/components/layout/BottomTabBar.tsx` | component | -- | D-59 |
| `frontend/src/components/shared/Button.tsx` | component | -- | Hand-built per UI-SPEC |
| `frontend/src/components/shared/Input.tsx` | component | -- | Hand-built per UI-SPEC |
| `frontend/src/components/shared/Select.tsx` | component | -- | Hand-built per UI-SPEC |
| `frontend/src/components/shared/Modal.tsx` | component | -- | D-63 |
| `frontend/src/components/shared/ConfirmDialog.tsx` | component | -- | D-65 |
| `frontend/src/components/shared/EmptyState.tsx` | component | -- | D-62 |
| `frontend/src/components/shared/Skeleton.tsx` | component | -- | Claude's discretion |
| `frontend/src/components/shared/AmountDisplay.tsx` | component | transform | RESEARCH Code Examples |
| `frontend/src/components/shared/PrivateRoute.tsx` | component | request-response | RESEARCH PrivateRoute pattern |
| `frontend/src/pages/auth/LoginPage.tsx` | component | request-response | Backend: LoginRequest shape |
| `frontend/src/pages/auth/RegisterPage.tsx` | component | request-response | Backend: RegisterRequest shape |
| `frontend/src/pages/dashboard/DashboardPage.tsx` | component | CRUD | D-60 (4-card grid) |
| `frontend/src/pages/dashboard/BalanceCard.tsx` | component | transform | DASH-01 |
| `frontend/src/pages/dashboard/MonthlySummaryCard.tsx` | component | transform | DASH-02 |
| `frontend/src/pages/dashboard/RecentTransactionsCard.tsx` | component | CRUD | DASH-03 |
| `frontend/src/pages/dashboard/TopCategoriesCard.tsx` | component | transform | DASH-04 |
| `frontend/src/pages/transactions/TransactionListPage.tsx` | component | CRUD | D-66 (infinite scroll) |
| `frontend/src/pages/transactions/TransactionRow.tsx` | component | -- | -- |
| `frontend/src/pages/transactions/TransactionFormModal.tsx` | component | request-response | D-63, D-64 |
| `frontend/src/pages/transactions/DateGroupHeader.tsx` | component | -- | D-66 |
| `frontend/src/pages/accounts/AccountListPage.tsx` | component | CRUD | Backend: AccountController |
| `frontend/src/pages/accounts/AccountCard.tsx` | component | -- | -- |
| `frontend/src/pages/accounts/AccountFormModal.tsx` | component | request-response | D-63, D-64 |
| `frontend/src/pages/categories/CategoryListPage.tsx` | component | CRUD | Backend: CategoryController |
| `frontend/src/pages/categories/CategoryFormModal.tsx` | component | request-response | D-63, D-64 |

## Pattern Assignments

### Backend API Contracts (Source of Truth for Frontend Types)

These are the actual backend DTO shapes and controller signatures that frontend code MUST match exactly.

---

### Type Files: `frontend/src/types/auth.ts` (model)

**Source:** `src/main/java/com/finance/tracker/auth/dto/` (all files)

**AuthResponse** (from `AuthResponse.java` lines 3-11):
```typescript
// Maps to: record AuthResponse(String accessToken, String refreshToken, String tokenType)
export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string; // always "Bearer"
}
```

**LoginRequest** (from `LoginRequest.java` lines 5-8):
```typescript
// Maps to: record LoginRequest(@NotBlank String username, @NotBlank String password)
export interface LoginRequest {
  username: string;  // NOT email -- backend uses username
  password: string;
}
```

**RegisterRequest** (from `RegisterRequest.java` lines 8-22):
```typescript
// Maps to: record RegisterRequest(...)
// Validation: username 3-20 chars alphanumeric+underscore, email valid, password 8-100 with letter+digit
export interface RegisterRequest {
  username: string;
  email: string;
  password: string;
}
```

**RefreshTokenRequest** (from `RefreshTokenRequest.java` lines 5-7):
```typescript
export interface RefreshTokenRequest {
  refreshToken: string;
}
```

**UserResponse** (from `UserResponse.java` lines 7-12):
```typescript
// Maps to: record UserResponse(Long id, String username, String email, LocalDateTime createdAt)
export interface UserResponse {
  id: number;
  username: string;
  email: string;
  createdAt: string; // ISO datetime string from Jackson
}
```

---

### Type Files: `frontend/src/types/account.ts` (model)

**Source:** `src/main/java/com/finance/tracker/account/dto/` and `AccountType.java`

**AccountType enum** (from `AccountType.java` lines 3-8):
```typescript
// Maps to: enum AccountType { BANK_CARD, ALIPAY, WECHAT, CASH, OTHER }
export type AccountType = 'BANK_CARD' | 'ALIPAY' | 'WECHAT' | 'CASH' | 'OTHER';
```

**AccountResponse** (from `AccountResponse.java` lines 8-17):
```typescript
// Maps to: record AccountResponse(Long id, String name, String accountType,
//   BigDecimal initialBalance, String currency, boolean deleted,
//   LocalDateTime createdAt, LocalDateTime updatedAt)
export interface AccountResponse {
  id: number;
  name: string;
  accountType: AccountType;
  initialBalance: number;  // BigDecimal serialized as JSON number
  currency: string;
  deleted: boolean;
  createdAt: string;
  updatedAt: string;
}
```

**CreateAccountRequest** (from `CreateAccountRequest.java` lines 12-27):
```typescript
// Validation: name required max 100, accountType required, initialBalance required >= 0, currency optional max 10
export interface CreateAccountRequest {
  name: string;
  accountType: AccountType;
  initialBalance: number;
  currency?: string; // defaults to "CNY" on backend
}
```

**UpdateAccountRequest** (from `UpdateAccountRequest.java` lines 12-27):
```typescript
// Same fields as Create -- all required for PUT
export interface UpdateAccountRequest {
  name: string;
  accountType: AccountType;
  initialBalance: number;
  currency?: string;
}
```

---

### Type Files: `frontend/src/types/category.ts` (model)

**Source:** `src/main/java/com/finance/tracker/category/dto/`

**CategoryResponse** (from `CategoryResponse.java` lines 7-16):
```typescript
// Maps to: record CategoryResponse(Long id, String name, String nameEn, String type,
//   String icon, boolean isDefault, LocalDateTime createdAt, LocalDateTime updatedAt)
export type CategoryType = 'INCOME' | 'EXPENSE';

export interface CategoryResponse {
  id: number;
  name: string;      // Chinese name (e.g., "餐饮")
  nameEn: string;    // English name (e.g., "Food")
  type: CategoryType;
  icon: string;
  isDefault: boolean;
  createdAt: string;
  updatedAt: string;
}
```

**CreateCategoryRequest** (from `CreateCategoryRequest.java` lines 8-22):
```typescript
// Validation: name required max 50, nameEn required max 50, type required, icon optional max 50
export interface CreateCategoryRequest {
  name: string;
  nameEn: string;
  type: CategoryType;
  icon?: string;
}
```

**UpdateCategoryRequest** (from `UpdateCategoryRequest.java` lines 6-17):
```typescript
// Note: type is NOT updatable -- only name, nameEn, icon
export interface UpdateCategoryRequest {
  name: string;
  nameEn: string;
  icon?: string;
}
```

---

### Type Files: `frontend/src/types/transaction.ts` (model)

**Source:** `src/main/java/com/finance/tracker/transaction/dto/`

**TransactionResponse** (from `TransactionResponse.java` lines 9-21):
```typescript
// Maps to: record TransactionResponse(Long id, String type, BigDecimal amount,
//   Long categoryId, String categoryName, Long accountId, String accountName,
//   LocalDate date, String notes, LocalDateTime createdAt, LocalDateTime updatedAt)
export type TransactionType = 'INCOME' | 'EXPENSE';

export interface TransactionResponse {
  id: number;
  type: TransactionType;
  amount: number;          // BigDecimal -> JSON number
  categoryId: number;
  categoryName: string;    // denormalized
  accountId: number;
  accountName: string;     // denormalized
  date: string;            // "YYYY-MM-DD" (LocalDate)
  notes: string | null;
  createdAt: string;
  updatedAt: string;
}
```

**CreateTransactionRequest** (from `CreateTransactionRequest.java` lines 12-32):
```typescript
// Validation: type required, amount required > 0, categoryId required, accountId required,
// date required, notes optional max 500
export interface CreateTransactionRequest {
  type: TransactionType;
  amount: number;
  categoryId: number;
  accountId: number;
  date: string;       // "YYYY-MM-DD"
  notes?: string;
}
```

**UpdateTransactionRequest** (from `UpdateTransactionRequest.java` lines 11-28):
```typescript
// Note: type is NOT updatable in update -- only amount, categoryId, accountId, date, notes
export interface UpdateTransactionRequest {
  amount: number;
  categoryId: number;
  accountId: number;
  date: string;
  notes?: string;
}
```

---

### Type Files: `frontend/src/types/pagination.ts` (model)

**Source:** Spring Data Page response format (RESEARCH Pattern 4)

```typescript
// Spring Boot Page<T> response shape -- used by all list endpoints
export interface PageResponse<T> {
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
  number: number;        // current page (0-indexed)
  numberOfElements: number;
  empty: boolean;
}
```

---

### `frontend/src/api/client.ts` (service, request-response)

**Source:** RESEARCH Pattern 1 (Axios JWT Interceptor)

**Core pattern** -- single Axios instance with request + response interceptors:
```typescript
import axios from 'axios';

const client = axios.create({
  baseURL: '/api',   // relative -- Vite proxy forwards to :8080
});

// Request interceptor: attach Bearer token
client.interceptors.request.use((config) => {
  const token = localStorage.getItem('accessToken');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Response interceptor: queue-based refresh on 401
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

**Critical:** Use raw `axios.post` (not `client.post`) for the refresh call to avoid infinite interceptor loop.

---

### `frontend/src/api/auth.ts` (service, request-response)

**Source:** `AuthController.java` lines 30-57

**API function pattern** -- mirrors controller endpoints exactly:
```typescript
import client from './client';
import type { AuthResponse, LoginRequest, RegisterRequest, RefreshTokenRequest, UserResponse } from '../types/auth';

// POST /api/auth/register -> 201 AuthResponse
export const register = (data: RegisterRequest) =>
  client.post<AuthResponse>('/auth/register', data).then(res => res.data);

// POST /api/auth/login -> 200 AuthResponse
export const login = (data: LoginRequest) =>
  client.post<AuthResponse>('/auth/login', data).then(res => res.data);

// POST /api/auth/refresh -> 200 AuthResponse
export const refreshToken = (data: RefreshTokenRequest) =>
  client.post<AuthResponse>('/auth/refresh', data).then(res => res.data);

// POST /api/auth/logout -> 204 No Content
export const logout = (data: RefreshTokenRequest) =>
  client.post<void>('/auth/logout', data);

// GET /api/auth/me -> 200 UserResponse
export const getMe = () =>
  client.get<UserResponse>('/auth/me').then(res => res.data);
```

---

### `frontend/src/api/accounts.ts` (service, CRUD)

**Source:** `AccountController.java` lines 22-54

**CRUD pattern** -- mirrors controller with pagination params:
```typescript
import client from './client';
import type { AccountResponse, CreateAccountRequest, UpdateAccountRequest } from '../types/account';
import type { PageResponse } from '../types/pagination';

// GET /api/accounts?includeDeleted=false&page=0&size=20
export const listAccounts = (params?: { includeDeleted?: boolean; page?: number; size?: number }) =>
  client.get<PageResponse<AccountResponse>>('/accounts', { params }).then(res => res.data);

// GET /api/accounts/:id
export const getAccount = (id: number) =>
  client.get<AccountResponse>(`/accounts/${id}`).then(res => res.data);

// POST /api/accounts -> 201
export const createAccount = (data: CreateAccountRequest) =>
  client.post<AccountResponse>('/accounts', data).then(res => res.data);

// PUT /api/accounts/:id
export const updateAccount = (id: number, data: UpdateAccountRequest) =>
  client.put<AccountResponse>(`/accounts/${id}`, data).then(res => res.data);

// DELETE /api/accounts/:id -> 204 (soft delete)
export const deleteAccount = (id: number) =>
  client.delete<void>(`/accounts/${id}`);
```

---

### `frontend/src/api/transactions.ts` (service, CRUD)

**Source:** `TransactionController.java` lines 25-59

**CRUD pattern with date filtering:**
```typescript
import client from './client';
import type { TransactionResponse, CreateTransactionRequest, UpdateTransactionRequest } from '../types/transaction';
import type { PageResponse } from '../types/pagination';

// GET /api/transactions?from=YYYY-MM-DD&to=YYYY-MM-DD&page=0&size=20
export const listTransactions = (params?: {
  from?: string; to?: string; includeDeleted?: boolean; page?: number; size?: number;
  sort?: string; // e.g., "date,desc"
}) =>
  client.get<PageResponse<TransactionResponse>>('/transactions', { params }).then(res => res.data);

// GET /api/transactions/:id
export const getTransaction = (id: number) =>
  client.get<TransactionResponse>(`/transactions/${id}`).then(res => res.data);

// POST /api/transactions -> 201
export const createTransaction = (data: CreateTransactionRequest) =>
  client.post<TransactionResponse>('/transactions', data).then(res => res.data);

// PUT /api/transactions/:id
export const updateTransaction = (id: number, data: UpdateTransactionRequest) =>
  client.put<TransactionResponse>(`/transactions/${id}`, data).then(res => res.data);

// DELETE /api/transactions/:id -> 204 (soft delete)
export const deleteTransaction = (id: number) =>
  client.delete<void>(`/transactions/${id}`);
```

---

### `frontend/src/api/categories.ts` (service, CRUD)

**Source:** `CategoryController.java` lines 21-49

**CRUD pattern with type filter:**
```typescript
import client from './client';
import type { CategoryResponse, CreateCategoryRequest, UpdateCategoryRequest } from '../types/category';
import type { PageResponse } from '../types/pagination';

// GET /api/categories?type=INCOME|EXPENSE&includeDeleted=false&page=0&size=100
export const listCategories = (params?: {
  type?: string; includeDeleted?: boolean; page?: number; size?: number;
}) =>
  client.get<PageResponse<CategoryResponse>>('/categories', { params }).then(res => res.data);

// GET /api/categories/:id
export const getCategory = (id: number) =>
  client.get<CategoryResponse>(`/categories/${id}`).then(res => res.data);

// POST /api/categories -> 201
export const createCategory = (data: CreateCategoryRequest) =>
  client.post<CategoryResponse>('/categories', data).then(res => res.data);

// PUT /api/categories/:id
export const updateCategory = (id: number, data: UpdateCategoryRequest) =>
  client.put<CategoryResponse>(`/categories/${id}`, data).then(res => res.data);

// DELETE /api/categories/:id -> 204 (soft delete)
export const deleteCategory = (id: number) =>
  client.delete<void>(`/categories/${id}`);
```

---

### `frontend/src/context/AuthContext.tsx` (provider, event-driven)

**Source:** RESEARCH Pattern 2

**Core pattern** -- useReducer with localStorage persistence:
```typescript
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

// Reducer updates localStorage on LOGIN_SUCCESS and LOGOUT
// Provider calls GET /api/auth/me on mount if accessToken exists in localStorage
// Exposes: state + login(), logout(), register() functions via context value
```

---

### `frontend/src/components/shared/PrivateRoute.tsx` (component, request-response)

**Source:** RESEARCH PrivateRoute pattern

```typescript
import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../../hooks/useAuth';

function PrivateRoute({ children }: { children: React.ReactNode }) {
  const { isAuthenticated, isLoading } = useAuth();
  const location = useLocation();

  if (isLoading) return <div>Loading...</div>; // or Skeleton
  if (!isAuthenticated) return <Navigate to="/login" state={{ from: location }} replace />;
  return <>{children}</>;
}
```

---

### `frontend/vite.config.ts` (config)

**Source:** RESEARCH Pattern 3

```typescript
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

---

### `frontend/src/app.css` (config)

**Source:** RESEARCH Pattern 3 -- Tailwind v4 CSS-based config

```css
@import "tailwindcss";

@theme {
  --font-sans: "Inter", sans-serif;
}
```

**CRITICAL:** No `tailwind.config.js` or `postcss.config.js`. Tailwind v4 uses CSS `@theme` block for all customization.

---

### Form Modal Pattern (applies to TransactionFormModal, AccountFormModal, CategoryFormModal)

**Source:** D-63 (modal dialog), D-64 (React Hook Form)

**Core pattern** -- React Hook Form + Modal + API call:
```typescript
import { useForm } from 'react-hook-form';

// 1. useForm<CreateXRequest>() with validation rules matching backend constraints
// 2. onSubmit calls API service function (create or update)
// 3. On success: close modal, refresh list, show toast
// 4. On error: if 400 with { errors: { field: message } }, set per-field errors via setError()
// 5. If 401/other, interceptor handles or show generic error toast

// Error handling for backend validation errors:
try {
  await createX(formData);
  onClose();
} catch (err) {
  if (axios.isAxiosError(err) && err.response?.status === 400) {
    const errors = err.response.data.errors;
    if (errors) {
      Object.entries(errors).forEach(([field, message]) => {
        setError(field as keyof FormData, { message: message as string });
      });
    }
  }
}
```

---

### CRUD List Page Pattern (applies to TransactionListPage, AccountListPage, CategoryListPage)

**Core pattern:**
```typescript
// 1. useState for data array, loading state, pagination info
// 2. useEffect to fetch initial page on mount
// 3. For transactions: useInfiniteScroll hook for pagination
// 4. For accounts/categories: simple list (small datasets, fetch all with large page size)
// 5. Add/Edit button opens FormModal
// 6. Delete button shows ConfirmDialog (D-65), then calls DELETE endpoint
// 7. Empty state with CTA (D-62) when data array is empty
```

---

### Dashboard Card Pattern (applies to BalanceCard, MonthlySummaryCard, RecentTransactionsCard, TopCategoriesCard)

**Core pattern:**
```typescript
// Each card receives pre-fetched data as props from DashboardPage
// DashboardPage fetches: accounts, current-month transactions, recent transactions
// Cards are pure display + computation components

// DashboardPage data fetching:
// 1. GET /api/accounts?size=100 -> all accounts for balance
// 2. GET /api/transactions?from=YYYY-MM-01&to=YYYY-MM-DD&size=1000 -> current month for summary + top categories
// 3. GET /api/transactions?page=0&size=10&sort=date,desc -> recent 10
// 4. GET /api/categories?size=100 -> category names for display
```

## Shared Patterns

### Backend Error Response Format

**Source:** `src/main/java/com/finance/tracker/common/GlobalExceptionHandler.java` (lines 16-45)

**Apply to:** All API service files, all form modals

The backend returns two error formats:

```typescript
// Validation errors (400 Bad Request) -- from MethodArgumentNotValidException
// Shape: { errors: { fieldName: "error message" } }
interface ValidationErrorResponse {
  errors: Record<string, string>;
}

// General errors (401, 404, 500) -- from ResponseStatusException, EntityNotFoundException, etc.
// Shape: { message: "error description" }
interface ErrorResponse {
  message: string;
}

// Frontend error handling pattern:
// if (status === 400 && data.errors) -> per-field validation errors -> setError() in react-hook-form
// if (status === 401) -> interceptor handles refresh or redirect
// if (status === 404) -> show "not found" toast
// if (status === 500) -> show generic error toast
```

### Authentication Header

**Source:** `AuthController.java` -- all protected endpoints use `@AuthenticationPrincipal`

**Apply to:** `api/client.ts` (Axios request interceptor)

```typescript
// Every authenticated request MUST include:
// Authorization: Bearer <accessToken>
// The Axios request interceptor handles this automatically.
// Login and register endpoints do NOT need the header.
```

### Pagination Query Parameters

**Source:** All controller `list` methods use Spring `Pageable`

**Apply to:** All API list functions

```typescript
// Spring Pageable accepts these query params:
// ?page=0        (0-indexed page number)
// ?size=20       (page size)
// ?sort=date,desc (field + direction)
//
// Response is PageResponse<T> with .content array, .last boolean, .number page index
//
// For infinite scroll: increment page number, check .last to stop
// For full data: use size=1000 or iterate until .last === true
```

### Soft Delete Confirmation

**Source:** D-65 (confirmation dialog before soft-delete)

**Apply to:** TransactionListPage, AccountListPage, CategoryListPage

```typescript
// Pattern:
// 1. User clicks delete icon/button
// 2. Show ConfirmDialog: "Are you sure you want to delete [name]?"
// 3. On confirm: call DELETE /api/{resource}/{id} -> 204 No Content
// 4. On success: remove item from local state, show success toast
// 5. On cancel: close dialog, no action
```

### Amount Display

**Source:** RESEARCH Code Examples (AmountDisplay component)

**Apply to:** All components displaying monetary values

```typescript
// Use account's currency field (default "CNY") with Intl.NumberFormat
// Always use toFixed(2) or minimumFractionDigits: 2 for consistent display
// Color coding: green for INCOME, red for EXPENSE
// Use tabular-nums CSS for aligned number columns
```

### Responsive Layout

**Source:** D-59 (sidebar desktop / bottom tab mobile)

**Apply to:** AppLayout, Sidebar, BottomTabBar

```typescript
// Breakpoint: md (768px) -- Tailwind mobile-first
// Desktop (>=md): Sidebar visible on left, main content area right
// Mobile (<md): Sidebar hidden, BottomTabBar visible at bottom
// Use Tailwind: hidden md:block (sidebar), block md:hidden (bottom tab)
```

## No Analog Found

| File | Role | Data Flow | Reason |
|------|------|-----------|--------|
| All 38+ frontend files | various | various | Greenfield frontend -- no existing React/frontend code in codebase. All patterns sourced from RESEARCH.md reference implementations and backend API contracts. |

## Backend API Endpoint Summary (Quick Reference)

| Endpoint | Method | Auth | Request Body | Response | Status |
|----------|--------|------|-------------|----------|--------|
| `/api/auth/register` | POST | No | RegisterRequest | AuthResponse | 201 |
| `/api/auth/login` | POST | No | LoginRequest | AuthResponse | 200 |
| `/api/auth/refresh` | POST | No | RefreshTokenRequest | AuthResponse | 200 |
| `/api/auth/logout` | POST | No | RefreshTokenRequest | -- | 204 |
| `/api/auth/me` | GET | Yes | -- | UserResponse | 200 |
| `/api/accounts` | GET | Yes | -- (query params) | Page\<AccountResponse\> | 200 |
| `/api/accounts/{id}` | GET | Yes | -- | AccountResponse | 200 |
| `/api/accounts` | POST | Yes | CreateAccountRequest | AccountResponse | 201 |
| `/api/accounts/{id}` | PUT | Yes | UpdateAccountRequest | AccountResponse | 200 |
| `/api/accounts/{id}` | DELETE | Yes | -- | -- | 204 |
| `/api/categories` | GET | Yes | -- (query: type) | Page\<CategoryResponse\> | 200 |
| `/api/categories/{id}` | GET | Yes | -- | CategoryResponse | 200 |
| `/api/categories` | POST | Yes | CreateCategoryRequest | CategoryResponse | 201 |
| `/api/categories/{id}` | PUT | Yes | UpdateCategoryRequest | CategoryResponse | 200 |
| `/api/categories/{id}` | DELETE | Yes | -- | -- | 204 |
| `/api/transactions` | GET | Yes | -- (query: from, to) | Page\<TransactionResponse\> | 200 |
| `/api/transactions/{id}` | GET | Yes | -- | TransactionResponse | 200 |
| `/api/transactions` | POST | Yes | CreateTransactionRequest | TransactionResponse | 201 |
| `/api/transactions/{id}` | PUT | Yes | UpdateTransactionRequest | TransactionResponse | 200 |
| `/api/transactions/{id}` | DELETE | Yes | -- | -- | 204 |

## Metadata

**Analog search scope:** `src/main/java/com/finance/tracker/` (backend only -- no frontend exists)
**Files scanned:** 15 backend DTOs + 4 controllers + 1 exception handler = 20 files
**Pattern extraction date:** 2026-05-11
**Greenfield note:** All frontend patterns come from RESEARCH.md reference implementations, not existing codebase analogs
