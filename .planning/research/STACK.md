# Stack Research

**Domain:** Personal Finance Tracker (Spring Boot + PostgreSQL + React)
**Researched:** 2026-05-05
**Confidence:** HIGH

## Recommended Stack

### Core Technologies

| Technology | Version | Purpose | Why Recommended |
|------------|---------|---------|-----------------|
| Java (Eclipse Temurin) | 21 LTS | Runtime | Current LTS; supported by Spring Boot 4.0.x (supports 17-25). Temurin is the de facto open-source JDK distribution, used by most enterprises. Java 21 delivers virtual threads, pattern matching, and records — all production-ready features valued by Australian employers. |
| Spring Boot | 4.0.6 | Backend framework | Latest stable (Apr 2026). Requires Java 17+. Upgrades to Spring Framework 7.0.7 and Hibernate 7.2.12. OSS support until Dec 2026 with a clear upgrade path to future versions. |
| PostgreSQL | 17.9 | Relational database | Battle-tested major version (Sep 2024), supported until Nov 2029. Version 18.3 is available but 17 is the safer choice for broad ecosystem compatibility (driver support, cloud provider availability). Strongly typed, excellent for financial data integrity. |
| React | 19.2.5 | Frontend UI library | Latest stable (Apr 2026). Brings improved concurrent rendering, native support for document metadata, and the `use()` hook for promise/context unwrapping. |
| TypeScript | 5.8.x | Type-safe JavaScript | Industry standard for professional frontend projects. Catches entire categories of bugs at compile time. Expected by Australian employers for React roles. |
| Vite | 6.3.x | Build tool / dev server | Standard build tool for modern React projects (via `create-vite@9.0.6`). 10-100x faster than Webpack for dev builds. Native ESM-based HMR. |

### Backend Libraries

| Library | Version | Purpose | Why Recommended |
|---------|---------|---------|-----------------|
| Spring Data JPA (Hibernate) | 7.2.12 | ORM / data access | Managed by Spring Boot 4.0.6. Hibernate 7.x brings Jakarta Persistence 3.2, improved query capabilities. Industry-standard JPA implementation. |
| Spring Security | 7.0.5 | Authentication & authorization | Managed by Spring Boot 4.0.6. De facto standard for Spring security. Use with stateless JWT configuration for REST APIs. |
| Flyway | 11.x (via Spring Boot) | Database migrations | SQL-based, versioned migrations. Simpler than Liquibase, natively integrated with Spring Boot auto-configuration. Each migration is a plain SQL file. |
| springdoc-openapi | 3.0.3 | API documentation | Auto-generates OpenAPI 3.0 specs from Spring MVC annotations. Includes Swagger UI at `/swagger-ui.html`. Recently upgraded for Spring Boot 4.0.x compatibility. |
| jjwt (io.jsonwebtoken) | 0.13.0 | JWT creation & validation | Pure Java JWT library. No dependencies beyond Jackson. Used for generating JWTs at login and validating them on each request. |
| Lombok | 1.18.46 | Boilerplate reduction | Managed by Spring Boot 4.0.6. Reduces getter/setter/constructor boilerplate. Ubiquitous in Spring Boot projects. |
| Jakarta Bean Validation | 3.1.x (via Spring Boot) | Request validation | Declarative validation via annotations (`@NotNull`, `@Positive`, `@Email`). Built into Spring Boot starter-validation. |
| Testcontainers | 2.0.5 | Integration testing | Spin up real PostgreSQL in Docker containers for tests. Industry standard for Spring Boot integration testing. Vastly superior to H2 in-memory DB for realistic tests. |

### Frontend Libraries

| Library | Version | Purpose | Why Recommended |
|---------|---------|---------|-----------------|
| React Router | 7.14.2 | Client-side routing | Latest stable (Apr 2026). Declarative routing with layout routes, loaders, and actions. Industry standard for React SPA routing. |
| TanStack Query (React Query) | 5.100.9 | Server state management | Handles all API data fetching, caching, background refetching, and optimistic updates. Eliminates the need for manual `useEffect` + `fetch` patterns. Dramatically reduces boilerplate for CRUD operations. |
| Zustand | 5.0.12 | Client state management | Lightweight (~1KB), hook-based state management. Simpler than Redux, more structured than Context. Perfect for UI state (modals, theme, form drafts). |
| Tailwind CSS | 4.1.x | Utility-first CSS | Utility classes directly in JSX eliminate context-switching between CSS files and components. Production builds treeshake unused styles to ~4KB. |
| React Hook Form | 7.55.x | Form management | Performant form library with minimal re-renders. Native integration with TypeScript and Zod for schema validation. |
| Zod | 3.24.x | Schema validation | Runtime validation of API responses, form inputs, and URL params. Infer TypeScript types from Zod schemas (single source of truth). |
| Recharts | 2.15.x | Data visualization (charts) | Composable, React-native charting library. Sufficient for basic statistics (pie charts for categories, bar charts for monthly trends). Declarative API fits React paradigm. |
| Axios | 1.7.x | HTTP client | Promise-based HTTP client with interceptors for JWT token injection and error handling. More ergonomic than native `fetch` for REST APIs. |

### Development & DevOps Tools

| Tool | Version | Purpose | Why Recommended |
|------|---------|---------|-----------------|
| Docker | 28.x / latest | Containerization | Multi-stage builds for frontend (nginx serving static files) and backend (JRE slim image). Docker Compose for local dev with PostgreSQL. |
| Docker Compose | v2.x | Local orchestration | Define backend + PostgreSQL + frontend services in one file. `docker compose up` starts everything for local dev. |
| GitHub Actions | N/A | CI/CD pipeline | Free for public repos. Run tests, build Docker images, run linting on every push. Industry standard CI/CD that Australian employers expect to see. |
| JUnit 5 | 5.12.x (via Spring Boot) | Unit testing | Standard Java testing framework. Nested tests, parameterized tests, and extension model. |
| Mockito | 5.16.x (via Spring Boot) | Mocking framework | Standard Java mocking library. Used alongside JUnit 5 for unit tests. |
| Vitest | 3.1.x | Frontend testing | Vite-native test runner. Compatible with Jest API but 10x faster. Built-in TypeScript support. |
| React Testing Library | 16.x | Component testing | Test React components as users interact with them (find by label, text, role). Encourages accessible, testable components. |
| ESLint | 9.x | JavaScript/TypeScript linting | Catch bugs and enforce code style. Flat config format (v9+). |
| Prettier | 3.5.x | Code formatting | Opinionated formatter. Eliminates style debates. |

## Installation

### Backend (Maven — `pom.xml`)

```xml
<!-- Core starters managed by Spring Boot 4.0.6 parent -->
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>4.0.6</version>
</parent>

<dependencies>
    <!-- Web + REST -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>

    <!-- Security + JWT -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-security</artifactId>
    </dependency>

    <!-- JPA + Hibernate -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>

    <!-- Validation -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>

    <!-- Actuator (health, metrics) -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-actuator</artifactId>
    </dependency>

    <!-- Third-party dependencies -->
    <dependency>
        <groupId>org.postgresql</groupId>
        <artifactId>postgresql</artifactId>
        <scope>runtime</scope>
    </dependency>
    <dependency>
        <groupId>org.flywaydb</groupId>
        <artifactId>flyway-core</artifactId>
    </dependency>
    <dependency>
        <groupId>org.flywaydb</groupId>
        <artifactId>flyway-database-postgresql</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springdoc</groupId>
        <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
        <version>3.0.3</version>
    </dependency>
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-api</artifactId>
        <version>0.13.0</version>
    </dependency>
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-impl</artifactId>
        <version>0.13.0</version>
        <scope>runtime</scope>
    </dependency>
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-jackson</artifactId>
        <version>0.13.0</version>
        <scope>runtime</scope>
    </dependency>

    <!-- Test -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>
    <dependency>
        <groupId>org.springframework.security</groupId>
        <artifactId>spring-security-test</artifactId>
        <scope>test</scope>
    </dependency>
    <dependency>
        <groupId>org.testcontainers</groupId>
        <artifactId>testcontainers</artifactId>
        <scope>test</scope>
    </dependency>
    <dependency>
        <groupId>org.testcontainers</groupId>
        <artifactId>postgresql</artifactId>
        <scope>test</scope>
    </dependency>
    <dependency>
        <groupId>org.testcontainers</groupId>
        <artifactId>junit-jupiter</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```

### Frontend (npm)

```bash
# Create project with Vite
npm create vite@latest frontend -- --template react-ts

# Core dependencies
npm install react@19.2.5 react-dom@19.2.5
npm install react-router-dom@7.14.2
npm install @tanstack/react-query@5.100.9
npm install zustand@5.0.12
npm install axios@1.7
npm install react-hook-form@7.55 @hookform/resolvers
npm install zod@3.24
npm install recharts@2.15

# Dev dependencies
npm install -D tailwindcss@4.1 @tailwindcss/vite
npm install -D vitest@3.1 @testing-library/react@16 @testing-library/jest-dom
npm install -D eslint@9 prettier@3.5
npm install -D @types/react @types/react-dom
```

### Docker Compose (local dev)

```yaml
# docker-compose.yml
services:
  postgres:
    image: postgres:17-alpine
    environment:
      POSTGRES_DB: finance_tracker
      POSTGRES_USER: app
      POSTGRES_PASSWORD: devpassword
    ports:
      - "5432:5432"
    volumes:
      - pgdata:/var/lib/postgresql/data

volumes:
  pgdata:
```

## Alternatives Considered

| Category | Recommended | Alternative | Why Not |
|----------|-------------|-------------|---------|
| Java version | Java 21 LTS | Java 25 (latest) | Java 25 is too new (Mar 2026); ecosystem support (build tools, IDEs, CI runners) still stabilizing. LTS versions demonstrate professional judgment. |
| Spring Boot version | 4.0.6 | 3.5.14 | 3.5.x is an LTS line (commercial support until 2032), but 4.0.x is the current release with Spring Framework 7. For a greenfield portfolio project, use the latest stable. |
| PostgreSQL version | 17.9 | 18.3 | 18 is newer but has less ecosystem maturity (fewer cloud providers, extension compatibility). 17 is rock-solid for production use. |
| Database migrations | Flyway (SQL) | Liquibase (XML/YAML/JSON) | Flyway's SQL-first approach is simpler and more transparent. Liquibase adds abstraction that isn't needed for a single-developer project. |
| Build tool | Maven | Gradle | Both are excellent. Maven is more widely used in Australian enterprise Java roles and has less configuration overhead for standard Spring Boot projects. Either is defensible. |
| State management | Zustand | Redux Toolkit | Redux adds ceremony (slices, reducers, actions) disproportionate to this project's UI state complexity. Zustand handles modal state, theme, and form drafts with a single `create()` call. |
| CSS framework | Tailwind CSS | Material UI (MUI) | MUI imposes a design system and component API that takes significant time to customize. Tailwind gives pixel-level control without leaving JSX, produces smaller bundles, and demonstrates modern CSS skills. |
| Chart library | Recharts | Nivo / Chart.js | Nivo is overkill for basic pie/bar charts. Chart.js requires imperative DOM manipulation. Recharts has the most React-idiomatic declarative API. |
| HTTP client (frontend) | Axios | native `fetch` | Axios provides interceptors (attach JWT to every request, handle 401 globally), automatic JSON parsing, request cancellation, and better error handling defaults. |
| Testing (backend) | Testcontainers | H2 in-memory DB | H2 doesn't match PostgreSQL behavior (different SQL dialect, missing functions, different locking). Testcontainers gives real PostgreSQL in tests with identical behavior to production. |
| JWT library | jjwt 0.13.0 | auth0/java-jwt | jjwt is more actively maintained, has better Spring Boot integration patterns, and is the most commonly referenced JWT library in Spring Security tutorials. |
| Frontend build tool | Vite | Next.js / CRA | Next.js is a full-stack framework (overkill when backend is Spring Boot). CRA is deprecated. Vite is the standard for SPA frontends with separate API backends. |

## What NOT to Use

| Avoid | Why | Use Instead |
|-------|-----|-------------|
| H2 database (even for dev) | Different SQL dialect than PostgreSQL. Schema that works on H2 often breaks on PostgreSQL. | PostgreSQL via Docker Compose (identical to production). Testcontainers for integration tests. |
| Spring Boot 3.x (for new projects) | 3.x uses Spring Framework 6.x which is already superseded. 4.0.x is the current release line with OSS support through Dec 2026. | Spring Boot 4.0.6 |
| Redux Toolkit | Over-engineered for a single-user finance tracker. Adds unnecessary indirection (slices, thunks, selectors). | Zustand for client state, TanStack Query for server state. |
| Webpack / CRA | Create React App is abandoned. Webpack configuration is complex and slow. | Vite (10-100x faster dev builds, native ESM). |
| CSS Modules / CSS-in-JS | Adds build complexity. Slower than utility classes. Harder to maintain consistency. | Tailwind CSS (utility classes in JSX). |
| Bootstrap (as primary CSS) | Generic "Bootstrap look" undermines portfolio differentiation. Heavy JS dependency for components. | Tailwind CSS (utility-first, fully customizable). |
| JSP / Thymeleaf (for this project) | Server-side rendering mixes concerns. REST API + React SPA is the modern pattern expected by Australian employers. | React SPA with REST API backend. |
| Spring Boot DevTools (in production) | Classloader-based hot reload; fragile and not designed for production. | Standard JAR deployment. Frontend uses Vite HMR for instant feedback. |
| `java.util.Date` / `java.sql.Date` | Mutable, poorly designed date-time APIs from pre-Java 8 era. | `java.time` package (Instant, LocalDate, LocalDateTime, ZonedDateTime). |
| Manual CORS configuration via `WebMvcConfigurer` | Error-prone and often overly permissive during development. | Spring Security `cors()` DSL with proper `CorsConfigurationSource` bean. |

## Stack Patterns by Variant

**For local development:**
- Backend: `./mvnw spring-boot:run` with `spring.profiles.active=dev`
- Database: Docker Compose PostgreSQL container (port 5432)
- Frontend: `npm run dev` (Vite dev server on port 5173, proxies API to `localhost:8080`)
- API docs: `http://localhost:8080/swagger-ui.html`

**For production deployment (future milestone):**
- Backend: Docker image built with multi-stage Dockerfile (Maven build → JRE slim runtime)
- Frontend: `npm run build` produces static files served by nginx container
- Database: External PostgreSQL instance or managed cloud database
- Reverse proxy: nginx routes `/api/*` to backend, everything else to frontend static files

**If you later need scheduled tasks (recurring transactions):**
- Use Spring `@Scheduled` with `@EnableScheduling`
- **Not** Quartz — overhead disproportionate to a single-user app
- Store cron expressions in `application.yml` for easy configuration

**If you later need export (CSV/PDF):**
- CSV: Apache Commons CSV or OpenCSV (simple, no dependencies needed)
- PDF: iText or Apache PDFBox (iText has better table support)
- **Not** JasperReports — massive dependency for basic export features

## Version Compatibility

| Package A | Compatible With | Notes |
|-----------|-----------------|-------|
| Spring Boot 4.0.6 | Java 17-25 | Recommend Java 21 LTS for production |
| Spring Boot 4.0.6 | Spring Framework 7.0.7 | Managed by parent POM |
| Spring Boot 4.0.6 | Hibernate 7.2.12 | Managed by parent POM |
| Spring Boot 4.0.6 | Spring Security 7.0.5 | Managed by parent POM |
| Spring Boot 4.0.6 | Testcontainers 2.0.5 | Version managed in Spring Boot BOM |
| Spring Boot 4.0.6 | PostgreSQL JDBC Driver 42.7.x | `runtime` scope, version managed by parent |
| springdoc-openapi 3.0.3 | Spring Boot 4.0.x | Explicit version dependency (not managed by parent) |
| jjwt 0.13.0 | Jackson (bundled with Spring Boot) | Use `jjwt-jackson` for JSON serialization |
| React 19.2.5 | TypeScript 5.8.x | `@types/react` 19.x required |
| React Router 7.14.2 | React 19.x | V7 is the current major for React Router |
| TanStack Query 5.100.9 | React 19.x | Use `@tanstack/react-query` (not v4) |
| Vite 6.3.x | Node.js 20+ | Node 22 LTS recommended |

## Sources

| Source | What Was Verified | Confidence |
|--------|------------------|------------|
| [Spring Boot GitHub Releases](https://github.com/spring-projects/spring-boot/releases/latest) | Spring Boot 4.0.6 (Apr 2026), Spring Framework 7.0.7, Spring Security 7.0.5, Hibernate 7.2.12, Testcontainers 2.0.5 | HIGH |
| [endoflife.date/spring-boot](https://endoflife.date/spring-boot) | Java compatibility (17-25 for 4.0.x), OSS support timeline (until Dec 2026) | HIGH |
| [React GitHub Releases](https://github.com/facebook/react/releases/latest) | React 19.2.5 (Apr 2026) | HIGH |
| [Vite GitHub Releases](https://github.com/vitejs/vite/releases/latest) | create-vite@9.0.6 (Vite 6.3.x) (Apr 2026) | HIGH |
| [React Router GitHub Releases](https://github.com/remix-run/react-router/releases/latest) | React Router 7.14.2 (Apr 2026) | HIGH |
| [Zustand GitHub Releases](https://github.com/pmndrs/zustand/releases/latest) | Zustand 5.0.12 (Mar 2026) | HIGH |
| [TanStack Query GitHub Releases](https://github.com/TanStack/query/releases/latest) | @tanstack/react-query 5.100.9 (May 2026) | HIGH |
| [SpringDoc GitHub Releases](https://github.com/springdoc/springdoc-openapi/releases/latest) | springdoc-openapi 3.0.3 (Apr 2026), Spring Boot 4.0.5 compatibility | HIGH |
| [JJWT GitHub Releases](https://github.com/jwtk/jjwt/releases/latest) | jjwt 0.13.0 | HIGH |
| [PostgreSQL Versioning Policy](https://www.postgresql.org/support/versioning/) | Version 17 supported until Nov 2029, 18 supported until Nov 2030 | HIGH |
| [endoflife.date/postgresql](https://endoflife.date/postgresql) | PostgreSQL 17.9, 18.3 (Feb 2026) — verified release cadence | HIGH |
| [Official Spring Initializr](https://start.spring.io/) | Dependency management, starter composition | MEDIUM |

---

*Stack research for: Personal Finance Tracker (Spring Boot + PostgreSQL + React)*
*Researched: 2026-05-05*
