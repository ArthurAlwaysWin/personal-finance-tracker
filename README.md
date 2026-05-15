# Personal Finance Tracker

A full-stack personal finance tracking application for managing daily income/expenses, multiple accounts, budgets, transfers, and multi-currency transactions.

Built with **Java Spring Boot** + **React** as a portfolio project demonstrating professional engineering practices for the Australian job market.

## Features

- **Transaction Management** — Full CRUD with search, filtering by category/account/amount/date, and CSV/JSON export
- **Account Management** — Multiple accounts with different types (bank, cash, credit)
- **Budget Tracking** — Monthly limits with 80%/100% visual alerts and real-time progress
- **Account Transfers** — Linked debit/credit transactions between accounts
- **Multi-Currency Support** — User-configurable exchange rates (AUD, CNY, USD, EUR, GBP)
- **Dashboard** — Balance overview, category pie chart, monthly income/expense bar chart
- **Dark Mode** — System preference detection with localStorage persistence
- **Authentication** — JWT with refresh token rotation

## Tech Stack

| Layer | Technology |
|-------|------------|
| Backend | Java 21, Spring Boot 4.0.6, Spring Security, JPA/Hibernate |
| Database | PostgreSQL 16, Flyway migrations |
| Frontend | React 19, TypeScript, Tailwind CSS v4, Vite |
| State | React Query (TanStack Query), React Context |
| Charts | Recharts |
| Testing | JUnit 5, Vitest, React Testing Library |
| Infrastructure | Docker Compose, Nginx, GitHub Actions CI/CD |
| API Docs | Swagger/OpenAPI |

## Quick Start

### Docker Compose (Recommended)

```bash
# Clone the repository
git clone https://github.com/yourusername/finance-tracker.git
cd finance-tracker

# Start all services
docker compose up -d

# Access the application
# Frontend: http://localhost
# API: http://localhost/api
# Swagger: http://localhost/swagger-ui.html
```

### Manual Setup

**Prerequisites:** Java 21, Node.js 20+, PostgreSQL 16

```bash
# Backend
cd backend
./mvnw spring-boot:run

# Frontend (separate terminal)
cd frontend
npm install
npm run dev

# Database
createdb finance_tracker
```

## Architecture

```
┌─────────────┐     ┌─────────────┐     ┌──────────────┐
│   Nginx     │────▶│   React     │────▶│  Spring Boot │
│  (reverse   │     │  (frontend) │     │  (backend)   │
│   proxy)    │     └─────────────┘     └──────┬───────┘
└─────────────┘                                 │
                                                ▼
                                        ┌──────────────┐
                                        │  PostgreSQL  │
                                        │  (database)  │
                                        └──────────────┘
```

**Key patterns:**
- REST API with JWT authentication
- JPA Specification for dynamic queries
- React Query for server state management
- Tailwind CSS with dark mode support
- BigDecimal/NUMERIC(19,4) for monetary precision

## API Documentation

Swagger UI available at `/swagger-ui.html` when the backend is running.

Key endpoints:
- `POST /api/auth/register` — User registration
- `POST /api/auth/login` — Authentication
- `GET /api/transactions` — List/search transactions
- `POST /api/transfers` — Create account transfer
- `GET /api/exchange-rates` — List exchange rates
- `GET /api/dashboard` — Dashboard summary

## Testing

```bash
# Backend tests
cd backend
./mvnw test

# Frontend tests
cd frontend
npm test

# Frontend build check
cd frontend
npm run build
```

## Project Structure

```
├── backend/                 # Spring Boot application
│   ├── src/main/java/      # Application source
│   └── src/test/java/      # Test source
├── frontend/                # React application
│   ├── src/pages/          # Page components
│   ├── src/components/     # Shared components
│   ├── src/api/            # API client functions
│   ├── src/hooks/          # Custom React hooks
│   └── src/types/          # TypeScript interfaces
├── .planning/               # Project planning artifacts
│   ├── PROJECT.md          # Project context
│   ├── ROADMAP.md          # Phase roadmap
│   └── phases/             # Phase execution history
└── docker-compose.yml       # Container orchestration
```

## Milestones

| Version | Name | Date | Phases |
|---------|------|------|--------|
| v1.0 | MVP | 2026-05-12 | 1-5 |
| v1.1 | Feature Enhancements | 2026-05-13 | 6-9 |
| v1.1.1 | Deferred Items Fix | 2026-05-15 | 10-13 |
| v1.2 | Quality Polish | 2026-05-15 | 14-17 |

## License

MIT
