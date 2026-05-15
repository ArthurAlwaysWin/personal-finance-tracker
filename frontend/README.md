# Personal Finance Tracker Frontend

React + TypeScript frontend for the Personal Finance Tracker.

## Stack

- React 19
- TypeScript
- Vite
- Tailwind CSS v4
- TanStack Query
- React Hook Form
- Recharts
- Vitest + React Testing Library

## Scripts

```bash
npm install
npm run dev
npm run test
npm run typecheck
npm run lint
npm run build
```

## Configuration

Set `VITE_API_BASE_URL` to control the API base URL.

For Docker/Nginx usage, `/api` is the expected value. For local backend development, the Vite proxy can forward `/api` requests to `http://localhost:8080`.

## Structure

```text
src/
├── api/          # API client modules
├── components/   # Shared UI, layout, charts, export dialog
├── context/      # Auth and theme providers
├── hooks/        # Domain data hooks
├── pages/        # Route-level pages
├── test/         # Test setup
└── types/        # Shared TypeScript types
```
