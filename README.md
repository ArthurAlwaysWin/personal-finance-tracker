# Personal Finance Tracker

A full-stack personal finance tracker for managing accounts, transactions, budgets, transfers, exchange rates, and dashboard analytics.

This project is built as a portfolio-grade application with a production-style backend, a typed React frontend, database migrations, authentication, tests, Docker support, and CI.

## Highlights

- **Full-stack architecture**: Java 21 + Spring Boot API with a React 19 + TypeScript frontend.
- **Real finance workflows**: accounts, income/expense transactions, budgets, account transfers, exchange rates, and exports.
- **Secure user model**: JWT access tokens, refresh token persistence, route protection, and user-scoped data access.
- **Reliable persistence**: PostgreSQL schema managed with Flyway migrations and monetary values stored with `BigDecimal` / `NUMERIC`.
- **Dashboard experience**: balance summary, monthly income/expense overview, category breakdowns, charts, and dark mode.
- **Engineering polish**: Docker Compose, GitHub Actions, backend/frontend tests, type checking, linting, and OpenAPI docs.

## Tech Stack

| Layer | Technology |
| --- | --- |
| Backend | Java 21, Spring Boot 4, Spring Security, Spring Data JPA |
| Database | PostgreSQL, Flyway, H2 for local/test profiles |
| Frontend | React 19, TypeScript, Vite, Tailwind CSS v4 |
| Data Fetching | TanStack Query, Axios |
| Charts | Recharts |
| Testing | JUnit 5, Mockito, Spring Boot Test, Vitest, React Testing Library |
| DevOps | Docker Compose, Nginx, GitHub Actions, Dependabot |

## Core Features

- Register/login with JWT authentication and refresh token support.
- Manage multiple accounts with account types, currencies, and initial balances.
- Create, search, filter, update, delete, restore, and export transactions.
- Set monthly category budgets with progress and alert states.
- Create account transfers as linked debit/credit transaction pairs.
- Configure user-scoped currency exchange rates and conversions.
- View dashboard summaries with balances, monthly totals, recent activity, and charts.
- Switch between light and dark mode with persisted preference.

## Quick Start

### Option 1: Docker Compose

Create a local `.env` file:

```bash
cp .env.example .env
```

Update the values in `.env`, especially `APP_JWT_SECRET`, then start the app:

```bash
docker compose up --build
```

Open:

- Frontend: `http://localhost`
- Backend API: `http://localhost/api`
- Swagger UI: `http://localhost/swagger-ui.html`

### Option 2: Local Development

Requirements:

- Java 21
- Maven 3.9+
- Node.js 20+

Run the backend from the repository root:

```bash
mvn spring-boot:run
```

Run the frontend in a second terminal:

```bash
cd frontend
npm install
npm run dev
```

Open the frontend at `http://localhost:5173`.

## Environment Variables

| Variable | Used by | Description |
| --- | --- | --- |
| `DB_PASSWORD` | Docker/PostgreSQL | Local PostgreSQL password for Docker Compose |
| `APP_JWT_SECRET` | Backend | JWT signing secret. Use a long random value outside development |
| `VITE_API_BASE_URL` | Frontend | API base path, usually `/api` behind Nginx |

## API Overview

Swagger UI is available at `/swagger-ui.html` when the backend is running.

Representative endpoints:

- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/dashboard`
- `GET /api/accounts`
- `GET /api/transactions/search`
- `POST /api/transactions/export`
- `POST /api/transfers`
- `GET /api/exchange-rates`

## Architecture

```text
Browser
  |
  v
Nginx reverse proxy
  |
  +--> React frontend
  |
  +--> Spring Boot REST API
          |
          v
       PostgreSQL
```

Backend patterns:

- Layered controller/service/repository structure.
- DTO-based API contracts with validation annotations.
- User-scoped repository queries for multi-user isolation.
- Soft-delete support for recoverable records.
- Flyway migrations for repeatable database setup.

Frontend patterns:

- Route-level authentication guard.
- Shared form, modal, toast, skeleton, and layout components.
- React Query cache invalidation for server state.
- Typed API client modules and domain-specific hooks.
- Responsive dashboard UI with charts and dark mode.

## Testing

```bash
# Backend tests
mvn test

# Frontend tests
cd frontend
npm run test

# Frontend type check and production build
npm run typecheck
npm run build
```

Current coverage focus:

- Backend services and controllers for accounts, categories, budgets, auth, transactions, exports, dashboard, exchange rates, and transfers.
- Frontend components for charts, dashboard cards, export dialog, theme context, and transaction search highlighting.

## Project Structure

```text
.
├── src/                         # Spring Boot backend
│   ├── main/java                # API, services, repositories, domain models
│   ├── main/resources           # Application config and Flyway migrations
│   └── test                     # Backend unit/integration tests
├── frontend/                    # React + TypeScript frontend
│   ├── src/api                  # Typed API clients
│   ├── src/components           # Shared UI and chart components
│   ├── src/context              # Auth and theme providers
│   ├── src/hooks                # Domain hooks
│   ├── src/pages                # Route pages
│   └── src/types                # TypeScript domain types
├── nginx/                       # Reverse proxy config
├── Dockerfile                   # Backend image
├── docker-compose.yml           # Full local stack
└── .github/                     # CI and dependency update config
```

## Portfolio Notes

This project demonstrates:

- End-to-end feature delivery across backend, frontend, persistence, and deployment config.
- Practical handling of finance-specific concerns such as decimal precision, transfer pairing, budgets, and currency conversion.
- Authentication, authorization boundaries, soft delete behavior, export workflows, and dashboard aggregation.
- Test-driven stabilization of real defects found during review.

## License

MIT
