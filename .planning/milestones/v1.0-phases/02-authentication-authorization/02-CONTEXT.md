# Phase 2: Authentication & Authorization - Context

**Gathered:** 2026-05-11
**Status:** Ready for planning
**Mode:** Auto-generated (YOLO autonomous mode — all grey areas resolved by Claude)

<domain>
## Phase Boundary

Only authenticated users can access financial data; sessions are secure with token lifecycle management including refresh and revocation. Covers User entity, Spring Security filter chain, JWT generation/validation, registration, login, refresh token rotation, logout with revocation, and endpoint protection.

Frontend is out of scope — this phase delivers auth REST endpoints only. Budgets, dashboard, and production hardening are separate phases.

</domain>

<decisions>
## Implementation Decisions

### User Model & Registration
- **D-21:** User entity: `id`, `username` (unique), `email` (unique), `password` (BCrypt hashed), `createdAt`, `updatedAt`
- **D-22:** Registration endpoint: `POST /api/auth/register` — accepts username, email, password; returns user info + JWT tokens
- **D-23:** Password minimum 8 characters, must contain at least one letter and one digit
- **D-24:** Username 3-20 characters, alphanumeric + underscore only
- **D-25:** Duplicate username or email returns 409 Conflict with specific field error
- **D-26:** User entity is NOT soft-deletable in v1 (no account deletion feature)

### JWT Token Architecture
- **D-27:** Access token: 15-minute expiry, contains userId and username in claims
- **D-28:** Refresh token: 7-day expiry, stored in database for revocation support
- **D-29:** Refresh token rotation: each use generates a new refresh token and invalidates the old one
- **D-30:** Token format: standard JWT with HS256 signing using a configurable secret key
- **D-31:** Auth response format: `{ "accessToken": "...", "refreshToken": "...", "tokenType": "Bearer" }`

### Security Architecture
- **D-32:** Spring Security filter chain with `OncePerRequestFilter` for JWT validation
- **D-33:** Auth endpoints (`/api/auth/**`) are public; all other `/api/**` endpoints require authentication
- **D-34:** Stateless session management (`SessionCreationPolicy.STATELESS`)
- **D-35:** CORS configured permissively for development (allow localhost origins); tightened in Phase 5
- **D-36:** Invalid/expired token returns 401 with `{ "message": "..." }` format (consistent with GlobalExceptionHandler)

### Login & Logout
- **D-37:** Login endpoint: `POST /api/auth/login` — accepts username + password, returns tokens
- **D-38:** Refresh endpoint: `POST /api/auth/refresh` — accepts refresh token, returns new token pair
- **D-39:** Logout endpoint: `POST /api/auth/logout` — revokes the current refresh token
- **D-40:** Failed login returns 401 with generic "Invalid credentials" message (no username/password leak)

### Data Ownership
- **D-41:** Add `user_id` foreign key to accounts and transactions tables (Flyway migration)
- **D-42:** All existing CRUD endpoints filter by authenticated user's ID — users can only see their own data
- **D-43:** Categories remain shared (no user ownership) — system defaults + user-created categories visible to all
- **D-44:** User-created categories get a `user_id` column for future per-user categories, but filtering deferred to keep v1 simple

### Claude's Discretion
- JWT library choice (jjwt vs java-jwt vs Spring Security built-in)
- Exact Spring Security configuration class structure
- Refresh token table schema details
- Migration version numbering (V5, V6, etc.)
- Test strategy for auth endpoints

</decisions>

<code_context>
## Existing Code Insights

### Reusable Assets
- `BaseEntity` — extend for User entity (createdAt/updatedAt auto-managed)
- `GlobalExceptionHandler` — add 401/409 handlers for auth errors
- `ErrorResponse` — existing error response format to maintain consistency
- `@SQLRestriction` pattern — for filtering by user_id in queries

### Established Patterns
- Lombok `@RequiredArgsConstructor` + constructor injection throughout
- DTO pattern: `CreateXxxRequest`, `XxxResponse` records
- Service layer: business logic in `XxxService` classes
- Controller: `@RestController` with `@RequestMapping("/api/xxx")`
- Flyway for all schema changes; H2 PostgreSQL mode for dev

### Integration Points
- All existing controllers need `@AuthenticationPrincipal` parameter or security context access
- Existing services need user_id filtering added to queries
- `pom.xml` needs `spring-boot-starter-security` dependency
- `application.yml` needs JWT secret and token expiry configuration

</code_context>

<specifics>
## Specific Ideas

- JWT is the stated auth strategy per PROJECT.md — no session-based alternatives
- This is a portfolio project — demonstrate Spring Security competence clearly
- Refresh token rotation is explicitly in requirements (AUTH-03)
- Financial data protection is critical — proper 401s on all data endpoints

</specifics>

<deferred>
## Deferred Ideas

- Per-user categories (D-44 notes column added but filtering deferred)
- Role-based access control (single user app, no admin/user distinction needed for v1)
- OAuth2 / social login — manual username/password only per PROJECT.md scope
- Password reset / email verification — out of scope for portfolio v1
- Rate limiting on auth endpoints — deferred to Phase 5 production hardening

</deferred>

---

*Phase: 02-authentication-authorization*
*Context gathered: 2026-05-11*
