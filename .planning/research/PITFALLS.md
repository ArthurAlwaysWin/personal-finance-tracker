# Pitfalls Research

**Domain:** Personal Finance Tracker (Spring Boot + React + PostgreSQL)
**Researched:** 2026-05-05
**Confidence:** HIGH

## Critical Pitfalls

### Pitfall 1: Floating-Point for Monetary Values

**What goes wrong:**
Using Java `float`/`double` or JavaScript `number` for monetary amounts leads to rounding errors. $0.10 + $0.20 = $0.30000000000000004 in IEEE 754. These errors compound across hundreds of transactions and become impossible to reconcile.

**Why it happens:**
Java defaults and JavaScript only have floating-point numeric types. Junior devs reach for `double` because it's the path of least resistance. ORMs map `DECIMAL` to `BigDecimal` but this requires explicit configuration.

**How to avoid:**
- Java: Use `BigDecimal` for ALL monetary values. Never construct with `new BigDecimal(double)` — use `new BigDecimal("100.00")` or `BigDecimal.valueOf(10000, 2)` (integer cents).
- PostgreSQL: Use `NUMERIC(19, 4)` for transaction amounts (4 decimal places handles exotic currencies and fractional-unit pricing).
- React: Use integer cents in API communication. Convert `$100.00` → `10000` before sending to API. Use `Intl.NumberFormat` for display formatting only.
- Hibernate/JPA: Explicitly annotate monetary columns with `@Column(precision = 19, scale = 4)`.
- Tests: Include edge cases — 0.01 + 0.02 = 0.03, negative amounts, amounts with max precision.

**Warning signs:**
- `double` or `float` keywords in entity classes
- Running balance drifts by $0.01 after 100+ entries
- "Expected $X but got $X.0000000001" in test assertions
- Money amounts serialized as floats in JSON API responses

**Phase to address:**
Phase modeling/entity design (schema creation). Must be enforced in first PR — retrofitting BigDecimal after data is stored as float takes database migration + data repair.

---

### Pitfall 2: No Double-Entry Guarantee — Phantom Money

**What goes wrong:**
Transactions stored as isolated income/expense records without verifying that debits = credits. A bug in the UI or API creates a "deposit" that credits an account but never debits any source, creating money from nothing. Or an expense disappears because only one side of the transfer was recorded.

**Why it happens:**
Most CRUD apps use single-table "transactions" pattern (one row per entry with amount + type). This is simpler to implement but provides zero integrity guarantees. Money can appear or vanish without detection.

**How to avoid:**
- Implement the double-entry accounting model: every financial event is at least TWO postings (one debit leg, one credit leg) that must sum to zero within a transaction envelope.
- At the database level: store transaction headers (date, description) and transaction lines (account_id, amount, debit/credit). Add a CHECK constraint or application-level validation that SUM(amount) = 0 per transaction.
- If that's too heavyweight for v1: at minimum, use a `balance_direction` column (+1 for credit/deposit, -1 for debit/withdrawal) and validate that fund transfers between accounts always have matching +1/-1 pair.
- Add a periodic integrity check: `SELECT SUM(amount) FROM all_transactions SHOULD = 0`.

**Warning signs:**
- Single `transactions` table with just `amount` + `type` + `account_id`
- No concept of "transaction group" or "journal entry"
- Account balances calculated by summing individual transaction rows without pairing
- Reports showing total income doesn't equal total expenses + balance change

**Phase to address:**
Phase 1 (core data model). Even if UI simplifies it later, the database must enforce double-entry.

---

### Pitfall 3: Mutable Transaction History — No Audit Trail

**What goes wrong:**
Users (or bugs) can edit or delete past transactions. A reconciled account balance suddenly changes because someone "fixed" a transaction from 3 months ago. Budget reports retroactively change. Trust in the system evaporates.

**Why it happens:**
Standard CRUD mindset — transactions are just rows in a database, rows can be updated and deleted. But accounting data is fundamentally append-only; corrections are new entries, not modifications.

**How to avoid:**
- Implement soft-delete + versioning: never `DELETE`, add `deleted_at` timestamp. Edits create a new version with `superseded_by` pointing to replacement, keeping original row intact.
- For corrections: create reversing entries (equal and opposite amount) + new corrected entry, preserving the original mistake in the ledger.
- Add `created_at` (immutable) and `updated_at` timestamps on every financial record.
- Database-level: revoke DELETE and UPDATE privileges on transaction tables from application user; allow only INSERT and SELECT.
- Reconciliation flag: once a transaction is marked `reconciled=true`, disallow edits entirely.

**Warning signs:**
- Standard JPA `@Repository` with `.delete()` methods exposed on transaction entities
- "Edit" button that directly modifies a transaction row
- No `deleted` or `voided` column in transaction schema
- Reconciled balance reports that differ between runs

**Phase to address:**
Phase 2 (transaction CRUD). Build correction workflows, not edit workflows, from day one.

---

### Pitfall 4: Timezone Ambiguity in Financial Dates

**What goes wrong:**
A user in Sydney (UTC+10) enters a transaction after 10pm local time. The server stores it in UTC, so it becomes "tomorrow's" transaction. Monthly budget reports are off by one day. Statements don't reconcile because bank dates vs. app dates disagree.

**Why it happens:**
Developers default to UTC for everything (generally good practice for timestamps) but financial dates are fundamentally local — a transaction made on "May 5th" should appear on May 5th regardless of where the server runs.

**How to avoid:**
- Store transaction dates as `DATE` (not `TIMESTAMP`) in PostgreSQL — no timezone, just the calendar date the user cares about.
- If you need `TIMESTAMP`, store with `TIMESTAMPTZ` in UTC but ALSO store the user's declared `transaction_date` as a `DATE` column.
- Every user-managed account has a `timezone` field (defaulting to user profile timezone). Budget cutoffs use the user's local midnight.
- NEVER use `CURRENT_TIMESTAMP` (server time) as a transaction date — always accept user-provided date.
- Frontend: date pickers in user's local timezone. Backend: accept ISO date strings (`2026-05-05`), not timestamps.

**Warning signs:**
- Transaction date columns typed as `TIMESTAMP` without a companion `DATE` column
- `new Date()` or `LocalDateTime.now()` in transaction creation code
- "Why is my May 1 transaction showing in April's report?" bug reports
- Budget alerts firing at unexpected times

**Phase to address:**
Phase 1 (schema design) for column types. Phase 3 (reporting/budgets) for timezone-aware report generation.

---

### Pitfall 5: Token-Based Auth Without Refresh/Revocation Strategy

**What goes wrong:**
JWT tokens live forever (or have unreasonably long expiry). If a token leaks, the attacker has permanent access. No way to "log out everywhere." No way to revoke access if credentials are compromised.

**Why it happens:**
JWTs are stateless by design — the whole point is that the server doesn't need to check a session store. But personal finance data is sensitive and needs session management. The pure stateless approach is wrong for this domain.

**How to avoid:**
- Implement short-lived access tokens (15 minutes) + refresh tokens (24 hours) with rotation.
- Store refresh tokens in a database table with `user_id`, `token_hash`, `expires_at`, `revoked`. Never store raw tokens.
- On logout: revoke the refresh token. On password change: revoke ALL refresh tokens for that user.
- Access tokens should include `jti` (JWT ID) claim. Maintain a deny-list cache (Redis or in-memory) of revoked JTIs for the access token's lifetime window (15 min cache is trivial).
- Use Spring Security's `oauth2ResourceServer` with `NimbusJwtDecoder` and a custom `OAuth2TokenValidator`.

**Warning signs:**
- Single long-lived JWT (hours/days) with no refresh mechanism
- No database table for refresh tokens or revoked tokens
- "Logout" just deletes the token client-side (no server-side invalidation)
- Password change doesn't invalidate existing sessions

**Phase to address:**
Phase 4 (authentication). Must be built correctly first time — retrofitting auth is painful.

---

## Technical Debt Patterns

Shortcuts that seem reasonable but create long-term problems.

| Shortcut | Immediate Benefit | Long-term Cost | When Acceptable |
|----------|-------------------|----------------|-----------------|
| Single `transactions` table (no double-entry model) | Faster to build, simpler queries | Impossible to guarantee integrity, phantom money bugs, painful migration | Never for financial data |
| `double` for monetary amounts | No BigDecimal overhead, familiar | Floating-point errors, reconciliation failures, data corruption | Never |
| Hardcoded categories in frontend enum | Quick to add, no database call | Can't add/remove categories without deploy, user can't customize | MVP only if categories table is planned for Phase 2 |
| Using `LocalDateTime` everywhere | Simpler than managing timezones | Wrong dates for users in different timezones, budget report errors | Only if strictly single-user in single timezone (still risky) |
| Not indexing `transaction_date` | Faster writes, simpler schema | Queries become unbearably slow after ~10K transactions | Never — add the index at schema creation |
| Embedding business logic in React components | Rapid prototyping | Untestable, duplicated validation, server can't trust client | Never for financial calculations |
| Using auto-generated IDs as public references | No extra column needed | Predictable IDs enable enumeration attacks, exposed in URLs | Never for financial records |
| Skipping `@Version` optimistic locking on entities | One less annotation | Race conditions on concurrent updates, silent data corruption | Never for transaction entities |

## Integration Gotchas

Common mistakes when connecting to external services.

| Integration | Common Mistake | Correct Approach |
|-------------|----------------|------------------|
| PostgreSQL | Using `MONEY` data type (PostgreSQL-specific, limited) | Use `NUMERIC(19,4)` — portable, precise, ANSI standard |
| Spring Data JPA | `findAll()` without pagination for transaction lists | Always use `Pageable`; max page size of 100; add date-range filtering |
| Swagger/OpenAPI | Exposing internal entity models directly in API docs | Use DTOs with only public fields; hide internal IDs, timestamps, audit fields |
| Docker | Hardcoding database credentials in Dockerfile or docker-compose.yml | Use environment variables with defaults; `.env.example` not `.env` in git |
| React forms | Controlled components with `onChange` for every keystroke on amount fields | Debounce input; validate on blur, not on every keystroke; use `inputMode="decimal"` |
| JWT | Storing tokens in `localStorage` (vulnerable to XSS) | Store access token in memory (React state/zustand) + refresh token in `httpOnly` secure cookie |

## Performance Traps

Patterns that work at small scale but fail as usage grows.

| Trap | Symptoms | Prevention | When It Breaks |
|------|----------|------------|----------------|
| Loading all transactions for budget calculation | 5-second page loads, timeout errors | Use database aggregation (`GROUP BY category`, date range filters, window functions for running totals) | ~1,000 transactions |
| N+1 queries on account listing | Hundreds of SQL queries per page load | Use `@EntityGraph` or `JOIN FETCH` in Spring Data JPA repositories | ~10 accounts with balances |
| Running balances calculated in JavaScript | Slow UI for accounts with many transactions | Calculate running balance in SQL using `SUM() OVER (ORDER BY date)` window function | ~500 transactions per account |
| Full-text search on transaction descriptions | `ILIKE '%search%'` table scans | PostgreSQL full-text search (`tsvector` + GIN index) or accept `LIKE` for MVP scale (single user, <50K transactions is fine) | ~50,000 transactions |
| Eager fetching all `@OneToMany` relationships | Giant JSON responses, memory pressure | Default to LAZY fetching; use DTOs with only needed fields; paginate all lists | ~100 linked records |
| Synchronous budget alert checking on every transaction save | Creating a transaction takes 5+ seconds | Check budget thresholds asynchronously (Spring `@Async` + `ApplicationEventPublisher`) | ~5 budget categories |

## Security Mistakes

Domain-specific security issues beyond general web security.

| Mistake | Risk | Prevention |
|---------|------|------------|
| Exposing account balance in error messages | `"Insufficient funds: balance is $1,234.56 but transfer is $2,000.00"` leaks sensitive data | Generic error: "Transfer exceeds available balance" — never include actual amounts |
| Sequential transaction/account IDs in URLs | `GET /api/transactions/10047` lets attacker enumerate all transactions | Use UUIDs for public-facing resource IDs; sequential IDs only for internal DB |
| No rate limiting on transaction creation | Attacker floods API with transactions, corrupting data or DoS | Rate-limit POST /api/transactions to 100/hour per user (Spring `Bucket4j` or nginx) |
| Budget alerts exposing spending patterns via timing | Attacker can infer spending by measuring alert response times | Serve alerts via polling (not push) with consistent response times; no timing side channels |
| CSRF on state-changing financial operations | Attacker's malicious site submits a fund transfer via authenticated session | Spring Security CSRF protection enabled; SameSite=Strict cookies; require re-authentication for sensitive operations (transfers above threshold) |

## UX Pitfalls

Common user experience mistakes in this domain.

| Pitfall | User Impact | Better Approach |
|---------|-------------|-----------------|
| Requiring too many required fields for simple expense entry | "I just want to log that I spent $5 on coffee but it wants category, account, date, tags, notes..." — user quits | Quick-entry mode: amount + category only; auto-fill date=today, account=default; expandable "more details" for power users |
| Confusing debit/credit terminology in UI | Most users think "credit" = good, "debit" = bad; accounting meaning is opposite for liability accounts | Use plain language: "Money In" / "Money Out" or "Income" / "Expense". Never expose debit/credit to UI. |
| Not showing running balance in transaction list | User can't tell if balance is correct; can't spot entry mistakes | Show running balance column; use green/red for positive/negative; allow tap to edit |
| Budget "all or nothing" alerts | User sets $500 food budget, gets alert at $501 — feels punished for $1 overspend | Soft warning at 80%, firm warning at 100%, blocking alert at 120% |
| No undo for accidental transactions | User fat-fingers $5000 instead of $50.00 — can't easily fix it | "Undo" for last transaction within 30 seconds (soft-delete + UI toast); beyond that, reversing entry workflow with reason field |
| Positive/negative sign conventions inconsistent | "Expenses show as negative in this view but positive in that view" — user confusion | Pick one convention document-wide: expenses are positive amounts with type=expense OR expenses are negative amounts. Never mix. |

## "Looks Done But Isn't" Checklist

Things that appear complete but are missing critical pieces.

- [ ] **Transaction Form:** Often missing validation for negative amounts, amounts larger than account balance, future dates. Verify with `@Valid`, custom validator for `@ValidTransactionAmount`, and `@PastOrPresent` on date field.
- [ ] **Budget Alerts:** Often only checks exact category match, missing parent-category rollups (e.g., "groceries" + "dining" both count toward "food" budget). Verify with hierarchical category budget tests.
- [ ] **Account Fund Transfer:** Often two separate API calls (deduct from A, credit to B) without transaction wrapping. If one fails, money vanishes. Verify with integration test that kills server mid-transfer — balances must remain consistent.
- [ ] **Decimal Precision:** Often stores $1.00 as `1` instead of `1.00`, losing precision metadata. Verify rendering always shows 2 decimal places; currency-specific precision (JPY shows 0 decimals).
- [ ] **CSRF Protection:** Often enabled for GET but not POST/PUT/DELETE on financial endpoints. Verify CSRF token required on every state-changing request.
- [ ] **API Error Responses:** Often sends stack traces or internal state in production errors. Verify `application.properties` has `server.error.include-stacktrace=never` and `server.error.include-message=never`.
- [ ] **Docker Compose:** Often missing healthchecks for PostgreSQL dependency. Spring Boot starts before DB is ready, causing cryptic connection errors. Verify `depends_on` + `healthcheck` in compose file; use `wait-for-it.sh` or `pg_isready`.
- [ ] **CORS Configuration:** Often set to `allowedOrigins("*")` during dev and deployed to production. Verify CORS restricted to actual frontend origin.

## Recovery Strategies

When pitfalls occur despite prevention, how to recover.

| Pitfall | Recovery Cost | Recovery Steps |
|---------|---------------|----------------|
| Floating-point in production data | HIGH | 1. Block new transactions temporarily. 2. Write migration to cast `double` column to `NUMERIC`. 3. Run reconciliation script comparing SUM(debits) vs SUM(credits). 4. For any discrepancy > $0.01, log and flag for manual review. 5. Deploy corrected code, resume. |
| No double-entry model | HIGH | 1. Add `transaction_group` and `posting_lines` tables. 2. Write migration that wraps each existing `transaction` row into a group with one matching posting. 3. Existing data won't balance — add "historical adjustment" entries to force balance. 4. New code uses double-entry; old data has adjustment markers. |
| JWT token leak | MEDIUM | 1. Emergency deploy that blacklists all tokens (clear refresh token table). 2. Force password reset for affected user. 3. Audit access logs for the leaked token's JTI for unauthorized access during compromise window. 4. Implement refresh token rotation (was missing). |
| Timezone bugs in reports | LOW | 1. Add `transaction_date` DATE column (migrate from UTC `TIMESTAMPTZ` using user's timezone). 2. Backfill for existing data. 3. Update report queries to use `DATE` column. |
| Performance degradation at 10K transactions | MEDIUM | 1. Profile slow queries with `EXPLAIN ANALYZE`. 2. Add missing indexes (likely `transaction_date`, `account_id`, `category_id`). 3. Add pagination to API responses. 4. Move running balance calculation to SQL window functions. |

## Pitfall-to-Phase Mapping

How roadmap phases should address these pitfalls.

| Pitfall | Prevention Phase | Verification |
|---------|------------------|--------------|
| Floating-point for monetary values | Phase 1 (Data Model/Schema) | Grep for `float\|double` in entity classes. Unit test: `BigDecimal("0.10").add(BigDecimal("0.20"))` equals `BigDecimal("0.30")` |
| No double-entry guarantee | Phase 1 (Data Model) | Integration test: attempt to insert unbalanced transaction, expect constraint violation. Monthly reconciliation job passes. |
| Mutable transaction history | Phase 2 (Transaction CRUD) | Test that `DELETE` is revoked at DB level. Edit creates new version row. Reconciled flag prevents modification. |
| Timezone ambiguity | Phase 1 (Schema) + Phase 3 (Reports) | Test with user timezone = UTC+10, transaction entered at 11pm local appears on correct date in reports. |
| Token auth without revocation | Phase 4 (Authentication) | Integration test: login → copy token → logout → use old token → expect 401. Password change → all tokens invalidated. |
| N+1 queries on listings | Phase 2 (Transaction CRUD) | Test with 50 accounts: account list page makes ≤ 3 SQL queries (not 51). Check Hibernate SQL logging. |
| CSRF on financial endpoints | Phase 4 (Authentication) | Test: POST to /api/transactions without CSRF token → 403. POST with token → 200. |
| Running balance not shown | Phase 2 (Transaction CRUD UI) | Manual QA: transaction list shows running balance column. Add 3 transactions, verify running balance recalculates correctly. |
| Quick-entry friction | Phase 2 (Transaction CRUD UI) | UAT: log a simple expense in <10 seconds. Default values pre-filled. |
| Docker healthcheck race condition | Phase 7 (CI/CD & Docker) | `docker-compose up` — wait — `curl localhost:8080/actuator/health` returns 200 without manual intervention. |

## Sources

- **Accounting for Computer Scientists** (Martin Kleppmann, 2011): Accounting as graph theory; double-entry fundamentals. HIGH confidence.
  https://martin.kleppmann.com/2011/03/07/accounting-for-computer-scientists.html

- **Plain Text Accounting — Don't Sink Your First Attempts** (Robert Nielsen, 2017): Common formatting and precision mistakes in ledger-based accounting apps. MEDIUM confidence.
  https://plaintextaccounting.org/Dont-Sink-Your-First-Attempts-at-Plaintext-Accounting.html

- **Spring Security Reference 6.5** (Context7): JWT resource server configuration, OAuth2 token validation patterns. HIGH confidence.
  https://docs.spring.io/spring-security/reference/6.5/

- **Hibernate ORM Documentation** (Context7): BigDecimal mapping to NUMERIC, `@Column` precision/scale configuration. HIGH confidence.
  https://github.com/hibernate/hibernate-orm

- **Java Money and Currency API (JSR 354)** (Baeldung, 2026): JavaMoney/Moneta library for type-safe monetary operations. MEDIUM confidence.
  https://www.baeldung.com/java-money-and-currency

- **hledger Accounting Basics** (hledger.org): Chart of accounts, double-entry with signed numbers, account hierarchy conventions. HIGH confidence.
  https://hledger.org/accounting-pta.html

- **Plain Text Accounting Community** (plaintextaccounting.org): Ecosystem survey of 30+ apps; feature comparisons, data formats, precision handling. MEDIUM confidence.
  https://plaintextaccounting.org

- **Domain knowledge** (synthesis): Security patterns for financial applications, UX conventions from YNAB/Mint/Ledger, PostgreSQL type best practices, Spring Boot production patterns. MEDIUM confidence (composite from multiple verified sources).

---
*Pitfalls research for: Personal Finance Tracker (Java Spring Boot + React + PostgreSQL)*
*Researched: 2026-05-05*
