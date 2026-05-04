# Feature Research

**Domain:** Personal Finance Tracker (Web Application)
**Researched:** 2026-05-05
**Confidence:** HIGH

## Feature Landscape

### Table Stakes (Users Expect These)

Features users assume exist. Missing any of these = the product feels broken or unusable.

| Feature | Why Expected | Complexity | Notes |
|---------|--------------|------------|-------|
| Transaction recording (income/expense) | Core purpose of the app. Users open a finance tracker expecting to log money in and out. | MEDIUM | Requires category linking, date, amount, notes, account assignment. Form validation critical. |
| Multiple account management | Users have multiple financial accounts (bank cards, Alipay, WeChat, cash). Tracking them separately is a baseline expectation. | MEDIUM | Account CRUD, balance tracking, account types. Must support transfers between accounts. |
| Category system (CRUD + presets) | Without categories, transactions are meaningless. Users expect built-in categories (Food, Transport, Housing) plus the ability to create custom ones. | LOW | Pre-seed defaults. Icons or color coding would be nice but not table stakes. |
| Monthly budget targets with alerts | Budgeting is the second core pillar after tracking. Users expect to set limits per category and get warned when approaching or exceeding them. | MEDIUM | Alert thresholds (e.g., 80% warning, 100% alert). Visual progress bar per category. |
| Transaction list with filtering/search | Users need to find past transactions. A simple unfiltered list is insufficient — date range, category, account, and amount range filtering are expected. | MEDIUM | Server-side pagination for large datasets. Search by description/note text. |
| Dashboard with summary overview | Opening the app should show current balances, recent transactions, and budget status at a glance. | MEDIUM | "At a glance" cards: total balance, income vs expense this month, top spending categories. |
| User authentication (login/register) | Personal financial data is sensitive. Users expect password-protected access at minimum. | MEDIUM | JWT-based auth with Spring Security. Includes registration, login, token refresh, logout. |
| Date-range financial summaries | Users think in months and years. Monthly and yearly income/expense summaries are baseline analytics. | LOW | Backend aggregation queries. Display as simple tables or basic charts. |
| Responsive web design | Web-first, but users will check on phone browsers. Must not be broken on mobile viewports. | LOW | Mobile-first CSS approach. Not a native app, but nav and forms must work on touch. |

### Differentiators (Competitive Advantage)

Features that set this product apart from a generic finance tracker. Many align with the portfolio purpose (demonstrating production-grade engineering) and the project's specific requirements (Alipay/WeChat accounts, manual-only entry).

| Feature | Value Proposition | Complexity | Notes |
|---------|-------------------|------------|-------|
| Account transfers with linked tracking | When money moves between accounts (e.g., bank -> Alipay), the app links both sides. This prevents double-counting and gives true net worth. | MEDIUM | Creates paired "transfer" transactions. Both sides update together on edit/delete. Requires careful transaction modeling. |
| Multi-currency account support | Users with Alipay (CNY), WeChat (CNY), and Australian bank accounts (AUD) need to see balances in their home currency. | MEDIUM | Store currency per account. Display unified dashboard with conversion. Exchange rate management needed. |
| Quick-entry workflow for repeat transactions | Since there's no bank sync, manual entry speed is critical. Smart autocomplete (reuse descriptions, suggest categories), quick-copy of previous transactions, and templates make manual entry fast rather than tedious. | MEDIUM | Client-side autocomplete from transaction history. "Add similar" button. Recurring transaction templates. |
| Budget period flexibility (monthly + custom) | Most tools only do monthly budgets. Supporting weekly/biweekly budgets plus rollover of unused funds creates a more realistic budgeting system. | HIGH | Budget model needs period type, start date, rollover flag. Aggregation logic gets complex. |
| Category-level budget tracking with visual progress | Beyond "you're over budget" alerts — visual progress bars (green/yellow/red), spent-vs-remaining, per-category trend indicators. | MEDIUM | Frontend rendering of budget consumption. Color-coded thresholds. Tooltip details on hover. |
| OpenAPI/Swagger-documented REST API | For the portfolio angle: a fully documented API shows professional backend engineering skills. Also enables potential future mobile clients. | LOW | SpringDoc/OpenAPI annotation on all endpoints. Swagger UI accessible at `/swagger-ui.html`. |
| Docker Compose one-command production setup | Demonstrates DevOps competence. `docker compose up` brings up the full stack (backend, frontend, database) with proper health checks. | MEDIUM | Multi-stage Dockerfiles. Docker Compose with health checks, volume mounts, environment config. |
| Data export (CSV, JSON) | Since all data is manually entered, users must trust they can take their data with them. Export prevents vendor lock-in fear. | LOW | Backend endpoint generating files. Frontend download button in settings. |
| Dark mode | Consistently a top-requested feature in modern web apps. Low implementation cost for high perceived polish. | LOW | CSS custom properties with theme provider. Toggle persisted to localStorage. |
| Period-over-period comparison views | "How did I spend this month vs last month?" This is the most common analytics question from users. | MEDIUM | Backend aggregation with comparison window. Frontend comparison cards or simple charts. |

### Anti-Features (Commonly Requested, Often Problematic)

Features that seem attractive but create outsized complexity, conflict with project constraints, or would undermine the portfolio narrative. These are explicitly excluded.

| Feature | Why Requested | Why Problematic | Alternative |
|---------|---------------|-----------------|-------------|
| Bank API integration / auto-sync | Users want automatic transaction import. It's the #1 feature users ask for across all finance apps. | Requires Plaid/Yodlee/Open Banking API integration. Adds ongoing third-party dependency, complex OAuth flows, data mapping for 1000+ institutions. Would dominate development time and isn't portfolio-relevant for Java backend roles. | Invest in excellent manual entry UX. Support CSV/OFX/QIF file import as a middle ground. |
| Investment portfolio tracking | "Full" finance apps track stocks, ETFs, crypto. Users expect net worth to include investments. | Requires real-time market data APIs, portfolio valuation logic, cost basis tracking. Massive scope expansion with minimal demo value for a CRUD-heavy portfolio project. | Net worth shows cash accounts only. Mention "investments not included" in UI. |
| Multi-user / household sharing | Couples and families want shared budgets and account visibility. | Adds roles, permissions, data isolation, and shared budget conflict resolution. Explicitly out of scope per PROJECT.md. | Single-user only. If needed later, could add as v2 feature with full RBAC redesign. |
| Native iOS/Android apps | Users want app store download and push notifications. | Double the tech stack. React Native or Flutter would require separate codebase, CI pipeline, and app store management. Contradicts the "demonstrate Java/React" portfolio goal. | Responsive PWA with "Add to Home Screen" support. Web app works on mobile browsers. |
| AI-powered spending insights | Modern apps market AI features (e.g., "You spent 23% more on dining this month"). | Requires ML or LLM integration. Adds infrastructure cost, complexity, and unpredictable output quality. Would consume disproportionate development time for minimal portfolio value. | Rule-based insights: "Your food spending increased 15% vs last month." Deterministic, testable, and still useful. |
| Automatic bill payment | Users want bills paid automatically through the app. | Requires financial institution integration with ACH/payment processing. Regulatory complexity, PCI compliance, fraud liability. Completely different product domain. | Track recurring bills as scheduled transactions. Show upcoming bills on dashboard. |
| Receipt scanning / OCR | Users want to photograph receipts and auto-extract amounts. | OCR accuracy is inconsistent without expensive APIs. Adds complex image handling, storage, and processing pipeline. | Manual entry with quick note field for receipt numbers. |
| Real-time push notifications | Users want instant budget alerts on their phone. | Requires WebSocket infrastructure, push notification service (FCM/APNs), and background processing. Overkill for a manual-entry app where alerts during session are sufficient. | In-app alerts and dashboard warnings. Email digest (if needed later) is simpler. |
| Credit score monitoring | Many finance apps bundle credit score as a free feature. | Requires pulling credit data from bureaus (Experian, Equifax) via third-party APIs. Adds privacy concerns, cost, and API complexity unrelated to the app's core purpose. | Simply don't offer it. This is a budget/tracking app, not a credit monitoring service. |

## Feature Dependencies

```
Transaction Recording
    └──requires──> Category System
    └──requires──> Account Management
    └──requires──> User Authentication

Budget Targets
    └──requires──> Category System
    └──requires──> Transaction Recording (for actual vs. budget comparison)

Account Transfers
    └──requires──> Account Management
    └──requires──> Transaction Recording

Dashboard Overview
    └──requires──> Transaction Recording
    └──requires──> Account Management
    └──requires──> Budget Targets

Multi-Currency Support
    └──enhances──> Account Management

Period Comparison
    └──requires──> Transaction Recording
    └──enhances──> Dashboard Overview

Data Export
    └──requires──> Transaction Recording
    └──requires──> Account Management

File Import (CSV/OFX)
    └──requires──> Transaction Recording
    └──requires──> Category System
    └──requires──> Account Management

Docker Compose Setup
    └──requires──> (all backend + frontend components)
```

### Dependency Notes

- **Transaction Recording requires Category System:** Every transaction must be categorized. Category CRUD must exist before transactions can be entered.
- **Transaction Recording requires Account Management:** Every transaction belongs to an account. Account CRUD is a hard prerequisite.
- **Transaction Recording requires User Authentication:** All financial data must be scoped to a user. Auth must exist before any data can be persisted.
- **Budget Targets requires Transaction Recording:** Budgets need actual spending data for comparison. Transactions must flow before budget tracking has meaning.
- **Dashboard Overview requires Transaction Recording + Account Management + Budget Targets:** The dashboard is a read-only aggregation view over all three data domains.
- **Account Transfers enhances Account Management:** Transfers are a specialized transaction type linking two accounts. They require the base transaction infrastructure.
- **Multi-Currency Support enhances Account Management:** Adds a currency field to accounts and display logic. No hard dependency but requires account model extension.
- **Docker Compose is a final-phase concern:** Requires all services to exist before it can compose them.

## MVP Definition

### Launch With (v1 — Minimum Viable Product)

What's needed to have a working, usable personal finance tracker that demonstrates the portfolio value proposition.

- [x] **User Authentication (JWT)** — Without auth, no financial data can be private. Also demonstrates Spring Security competence, which is directly relevant to Australian employer requirements.
- [x] **Account Management (CRUD)** — Users must create bank/cash/digital wallet accounts before recording any transactions. Supports the multiple-account requirement.
- [x] **Category System (CRUD + presets)** — Pre-seeded category tree with user-customizable categories. Transactions depend on this.
- [x] **Transaction Recording (income/expense)** — The core feature. Record transactions with date, amount, category, account, type, and notes. Basic list view with date filter.
- [x] **Basic Dashboard** — Current balances per account, total balance, this month's income vs expense summary.
- [x] **Monthly Budget Targets** — Set per-category monthly limits. Simple overspend indicator (spent > budget shows warning).
- [x] **Responsive Web Design** — Must work on desktop and mobile browsers. Flexbox/grid layout with breakpoints.
- [x] **REST API Documentation (Swagger)** — Every endpoint documented. Demonstrates professional API design practices.
- [x] **Docker Containerization** — `docker compose up` for the full stack. Production-ready Dockerfiles with health checks.

### Add After Validation (v1.x — Near-term Enhancements)

Features to add once core is working and validated. These round out the product and strengthen the portfolio.

- [ ] **Account Transfers** — Link transfer transactions between accounts. Enable when the base transaction model is stable.
- [ ] **Transaction Filtering & Search** — Date range, category, account, amount range, text search. Add when transaction volume makes the basic list unusable.
- [ ] **Basic Reports** — Monthly income/expense summary by category. Simple bar or pie charts. Trigger: dashboard is working but users need more detail.
- [ ] **Quick-Entry Workflow** — Autocomplete for descriptions/categories, "add similar" from history. Trigger: entering transactions feels slow after daily use for a few weeks.
- [ ] **Budget Progress Visualization** — Visual progress bars per category. Color-coded thresholds. Trigger: budget alerts are working but text-only feedback is insufficient.
- [ ] **Data Export (CSV/JSON)** — Download transactions and account data. Trigger: users start asking "can I get my data out?"

### Future Consideration (v2+)

Features to defer until the core product is complete and the portfolio value is well-demonstrated.

- [ ] **Multi-Currency Support** — AUD/CNY accounts with conversion. Defer: adds exchange rate management complexity. Do after account model is settled.
- [ ] **File Import (CSV, OFX, QIF)** — Import transactions from bank-exported files. Defer: file parsing is error-prone edge-case work. Do after manual entry UX is polished.
- [ ] **Period Comparison Views** — Month-over-month, year-over-year comparisons. Defer: requires stable historical data. Add after several months of real usage.
- [ ] **Recurring Transaction Templates** — Scheduled transactions (subscriptions, salary). Defer: adds scheduling complexity. 
- [ ] **Dark Mode** — Theme toggle. Defer: purely cosmetic. Add when all functional features are stable.
- [ ] **PWA Support** — Service worker, offline cache, "Add to Home Screen." Defer: requires careful caching strategy for financial data freshness.
- [ ] **Email Reports** — Weekly/monthly spending summary via email. Defer: adds email infrastructure and scheduling.

## Feature Prioritization Matrix

| Feature | User Value | Implementation Cost | Priority |
|---------|------------|---------------------|----------|
| User Authentication (JWT) | HIGH | MEDIUM | P1 |
| Account Management (CRUD) | HIGH | MEDIUM | P1 |
| Category System (CRUD + presets) | HIGH | LOW | P1 |
| Transaction Recording | HIGH | MEDIUM | P1 |
| Basic Dashboard | HIGH | MEDIUM | P1 |
| Monthly Budget Targets | HIGH | MEDIUM | P1 |
| Responsive Web Design | HIGH | LOW | P1 |
| Swagger API Documentation | MEDIUM (portfolio value) | LOW | P1 |
| Docker Containerization | MEDIUM (portfolio value) | MEDIUM | P1 |
| Account Transfers | MEDIUM | MEDIUM | P2 |
| Transaction Filtering & Search | HIGH | MEDIUM | P2 |
| Basic Reports | MEDIUM | MEDIUM | P2 |
| Quick-Entry Workflow | MEDIUM | MEDIUM | P2 |
| Budget Progress Visualization | MEDIUM | LOW | P2 |
| Data Export (CSV/JSON) | MEDIUM | LOW | P2 |
| Multi-Currency Support | MEDIUM | MEDIUM | P3 |
| File Import (CSV/OFX/QIF) | LOW | HIGH | P3 |
| Period Comparison Views | MEDIUM | MEDIUM | P3 |
| Recurring Transaction Templates | MEDIUM | MEDIUM | P3 |
| Dark Mode | LOW | LOW | P3 |
| PWA Support | LOW | MEDIUM | P3 |
| Email Reports | LOW | MEDIUM | P3 |

**Priority key:**
- P1: Must have for launch (v1.0)
- P2: Should have, add after validation (v1.x)
- P3: Nice to have, future consideration (v2+)

## Competitor Feature Analysis

| Feature | YNAB | Actual Budget | Quicken Simplifi | Our Approach |
|---------|------|---------------|-------------------|--------------|
| Transaction entry | Manual + bank sync | Manual + CSV/OFX import + bank sync | Bank sync primary, manual secondary | Manual-first with smart autocomplete and quick-entry patterns |
| Budgeting method | Zero-based (envelope) | Envelope budgeting | Spending Plan (bucket-based) | Traditional category budget with monthly targets + overspend alerts |
| Multi-account | Yes | Yes | Yes | Yes, with transfer tracking between accounts |
| Multi-currency | No (single currency) | No (single currency) | No (single currency) | Yes — AUD/CNY with conversion (unique differentiator) |
| Reports | Spending + net worth | Net worth + cash flow + custom reports | Rich customizable reports | Monthly summaries + category breakdowns (deliberately simple v1) |
| API | Public API | Local REST API | No public API | Full REST API with OpenAPI/Swagger (portfolio differentiator) |
| Self-hosted | No (SaaS, $14.99/mo) | Yes (open source) | No (SaaS, $5.99/mo) | Yes — Docker Compose one-command setup |
| Mobile support | Native iOS + Android | Web + Electron desktop | Native iOS + Android | Responsive web (no native apps) |
| Data export | Limited | Built-in migration tools | Limited | CSV + JSON export |
| Dark mode | No | Yes | No | Planned v2 |

## Sources

- **YNAB Features Page** — https://www.youneedabudget.com/features/ (retrieved 2026-05-05). HIGH confidence. Official product documentation.
- **Actual Budget Website** — https://actualbudget.org/ (retrieved 2026-05-05). HIGH confidence. Official open-source project documentation.
- **Actual Budget GitHub** — https://github.com/actualbudget/actual (retrieved 2026-05-05). HIGH confidence. Source repository with README and feature documentation.
- **PCMag "Best Personal Finance and Budgeting Apps for 2026"** — https://www.pcmag.com/picks/the-best-personal-finance-services (retrieved 2026-05-05). HIGH confidence. Published April 14, 2026, by Kathy Yakal (15+ years covering financial software). Comprehensive feature comparison across 10 apps.
- **PROJECT.md** — `E:\projects\Fourth-Project\.planning\PROJECT.md` (retrieved 2026-05-05). HIGH confidence. Source of truth for project scope, constraints, and out-of-scope items.

---

*Feature research for: Personal Finance Tracker (Web Application)*
*Researched: 2026-05-05*
