# F1 Betting Platform

A Formula 1 betting backend exposing a REST API to:

1. **List F1 events** (filter by session type, year, country), each with its **driver market** (driver, number, odds).
2. **Place a single bet** on a driver winning an event; the stake is taken from the user's balance.
3. **Record an event outcome**, settling all bets on it and paying the winners `amount × odds`.

Event data comes from the public [OpenF1 API](https://openf1.org), behind a provider abstraction so other providers can be added without touching the business logic.

**Tech stack:** Java 21 · Spring Boot 4.2 · PostgreSQL 17 · Liquibase · Gradle · Docker · Testcontainers · springdoc (Swagger UI)

---

## Quick start (only Docker needed)

```bash
git clone https://github.com/avleenkaur-kathuria/f1-betting-platform.git
cd f1-betting-platform
cp .env.example .env                       # optionally change DB_PASSWORD
docker compose --profile app up --build    # builds the app, starts PostgreSQL + the app
```

When the log shows `Started F1BettingPlatformApplication`, open:

- **Swagger UI (try the API in the browser): http://localhost:8080/swagger-ui.html**
- OpenAPI spec: http://localhost:8080/v3/api-docs

Stop with `Ctrl+C`, then `docker compose --profile app down` (add `-v` to also delete the database).

## Run locally (for development)

Requires **Java 21** and **Docker**.

```bash
cp .env.example .env
docker compose up -d        # starts only PostgreSQL (port 5433)
./gradlew bootRun           # starts the app on port 8080
```

Optional verbose SQL/HTTP logging: `SPRING_PROFILES_ACTIVE=dev ./gradlew bootRun`.
Database tables are created automatically by Liquibase on startup.

## Run the tests

```bash
./gradlew test
```

Docker must be running: integration tests start their own throw-away PostgreSQL via Testcontainers,
so they don't depend on (or modify) your local database. The external F1 API is faked in tests.

---

## Using the API

Three users are pre-registered, each with **100 EUR**:

| userId | username |
|--------|----------|
| 1      | alice    |
| 2      | bob      |
| 3      | charlie  |

### Example walkthrough

```bash
# 1. Find the 2023 Belgian Grand Prix race and its driver market (note eventId, driverNumber, odds)
curl "http://localhost:8080/api/v1/events?sessionType=race&year=2023&country=belgium"

# 2. Alice bets 10 EUR on Max Verstappen (#1) winning event 9141
curl -X POST http://localhost:8080/api/v1/bets \
  -H "Content-Type: application/json" \
  -d '{"userId": 1, "eventId": "9141", "driverNumber": 1, "amount": 10.00}'

# 3. The race finished - Verstappen won. Settle the event:
curl -X POST http://localhost:8080/api/v1/events/9141/outcome \
  -H "Content-Type: application/json" \
  -d '{"winningDriverNumber": 1}'

# 4. Check Alice's balance and bets (balance = 100 - 10 + 10 × odds)
curl http://localhost:8080/api/v1/users/1
curl http://localhost:8080/api/v1/users/1/bets
```

### Endpoints

| Method | Path | Description |
|--------|------|-------------|
| `GET`  | `/api/v1/events?sessionType=&year=&country=&page=&size=` | List events with their driver market. All filters optional and case-insensitive. `sessionType`: `practice`, `qualifying`, `race`. Paginated (`size` 1–50, default 20). |
| `POST` | `/api/v1/bets` | Place a bet: `{userId, eventId, driverNumber, amount}`. Returns `201` with the bet and the new balance. |
| `GET`  | `/api/v1/bets/{betId}` | A bet with its status (`PENDING`, `WON`, `LOST`) and payout. |
| `POST` | `/api/v1/events/{eventId}/outcome` | Record the winner: `{winningDriverNumber}`. Settles all bets; returns a summary. |
| `GET`  | `/api/v1/users` | All users and balances. |
| `GET`  | `/api/v1/users/{userId}` | One user and their balance. |
| `GET`  | `/api/v1/users/{userId}/bets` | A user's bets, newest first. |

### Errors

Errors use the standard [Problem Details](https://www.rfc-editor.org/rfc/rfc9457) JSON format:

```json
{ "status": 422, "title": "Business rule violated", "detail": "User 3 cannot bet 150 EUR: balance is 100.00 EUR" }
```

| Status | When |
|--------|------|
| `400` | Invalid parameter or body (every problem is listed, e.g. `amount: must be greater than or equal to 0.01`) |
| `404` | Unknown user, bet or event |
| `409` | Event already settled (no new bets, no second settlement) |
| `422` | Insufficient balance, or driver not taking part in the event |
| `503` | The external F1 data provider is unavailable or rate-limiting |

---

## Design

### Architecture

```
controller  →  service  →  repository  →  PostgreSQL
                  ↓
               provider (interface)  →  openf1 (implementation)  →  api.openf1.org
```

| Package | Responsibility |
|---------|----------------|
| `controller` | HTTP only: routing, validation, status codes. No business logic. |
| `service` | Use cases: `EventService`, `BetService`, `SettlementService`, plus odds/market handling. |
| `domain` | Provider-independent model (`F1Event`, `Driver`) and JPA entities (`User`, `Bet`, `EventOutcome`, `DriverOdds`). `Bet` owns its rules (payout, settlement). |
| `repository` | Spring Data repositories, atomic balance updates, per-event lock. |
| `provider` | `F1EventProvider` interface; `provider/openf1` is the only code that knows OpenF1. |
| `dto` | API request/response records (entities are never exposed directly). |
| `config` | HTTP client, caching, OpenAPI, clock, web settings. |
| `exception` | Domain exceptions and the global Problem Details handler. |

### Key decisions

- **Not coupled to OpenF1.** Services depend only on `F1EventProvider` and our own model. Adding a provider = one new implementation, selected with `f1.provider.name`. OpenF1 quirks (case-sensitive filters, `404` for "no results", rate limits) are handled inside `provider/openf1`.
- **Odds are stable.** The brief asks for random odds (2, 3 or 4). They are generated the **first time** an event's market is shown and stored (`driver_odds`), so the odds a user sees are the odds they bet at. The odds are also copied onto each bet.
- **Money is safe under concurrency.**
  - Amounts are `BigDecimal` / `NUMERIC(12,2)`, never floating point.
  - The balance is debited with a single conditional SQL update (`... WHERE balance >= amount`), so simultaneous bets can never overdraw. The database also has a `balance >= 0` check.
  - Placing a bet and settling an event take a per-event PostgreSQL advisory lock, so a bet can't slip in during settlement.
  - An event can only be settled once (primary key on `event_outcome` + `409`), so nobody is paid twice. Settlement is a single transaction: all bets and balances are updated, or none.
  - Tests prove this with concurrent bets and concurrent settlements against a real PostgreSQL.
- **No database transaction during external calls.** Validating an event/driver may call OpenF1; this happens *before* the short database transaction.
- **Respecting OpenF1 limits** (3 requests/s, 30/min): one call fetches sessions, one call fetches drivers for a whole page of events; responses are cached for 10 minutes (Caffeine). Historical data doesn't change.
- **Schema managed by Liquibase**, Hibernate only validates it (`ddl-auto=validate`).

### Assumptions

- "Events" are OpenF1 **sessions** (practice, qualifying, race, incl. sprint sessions). Bets are allowed on any session type.
- Cancelled sessions are hidden from the list (they have no drivers).
- Event IDs are strings (OpenF1 `session_key`), so other providers' ID formats fit.
- Users are identified by the `userId` passed in the request (no authentication, as per the brief). There is no deposit/withdrawal.
- The outcome endpoint *simulates* the result; the winner is not checked against real race results, only that the driver took part in the event.
- Minimum stake is 0.01 EUR, with at most 2 decimals.

### Possible improvements

- Authentication (the user would come from a token instead of the request body).
- An outbox/event to notify users when bets are settled.
- Idempotency keys on `POST /bets` so a retried request doesn't place a second bet.
- A distributed cache (e.g. Redis) when running several instances.

---

Event data: [OpenF1](https://openf1.org) (unofficial, not affiliated with Formula 1; CC BY-NC-SA 4.0).
