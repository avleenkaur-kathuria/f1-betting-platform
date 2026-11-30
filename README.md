# F1 Betting Platform

A Formula 1 betting backend exposing a REST API to:

1. **List F1 events** (filter by session type, year, country), each with its **driver market** (driver, number, odds).
2. **Place a single bet** on a driver winning an event; the stake is taken from the user's balance.
3. **Record an event outcome**, settling all bets on it and paying the winners `amount × odds`.

Event data comes from the public [OpenF1 API](https://openf1.org), behind a provider abstraction so other providers can be added without touching the business logic.

**Tech stack:** Java 21 · Spring Boot 4.2 · PostgreSQL 17 · Liquibase · Gradle · Docker · Testcontainers · springdoc (Swagger UI)

> **Note:** Authentication and authorization are intentionally out of scope, as they were not specified in the assignment requirements. However, implementing appropriate security measures is strongly recommended before production deployment.
---
## Prerequisites
Before running the project, make sure you have the following installed:
- [Java 21](https://adoptium.net/temurin/releases/?version=21)
- [Docker](https://www.docker.com/get-started)
- [Gradle](https://gradle.org/install/) (optional, if you want to run the app without Docker)
- Docker Compose – To manage the application and PostgreSQL services (included with Docker Desktop or available as a Docker Compose plugin).
### Verify Installation
Run the following commands to verify that the required tools are installed:

```bash
java -version
docker --version
docker compose version
```

---
## Getting Started 

### 1. Clone the repository

```bash
git clone https://github.com/avleenkaur-kathuria/f1-betting-platform.git
```

### 2. Navigate to the project directory

```bash
cd f1-betting-platform
```

### 3. Create the environment file (Optional: update DB_PASSWORD in the `.env` file)

```bash
cp .env.example .env
```
update `DB_PASSWORD` in the `.env` file.

### 4. Build and start the application

```bash
docker compose --profile f1-betting-app up --build -d
```

This command builds the application and starts the application and PostgreSQL database in the background.

### 5. Verify that the containers are running

```bash
docker compose ps
```

### 6. To check the logs of the application
```bash
docker compose logs -f f1-betting-app
```

When the f1-betting-app container log shows `Started F1BettingPlatformApplication`, open:

- **Swagger UI (try the API in the browser): http://localhost:8080/swagger-ui.html**
- OpenAPI spec: http://localhost:8080/v3/api-docs

Stop with `Ctrl+C`, then `docker compose --profile app down` (add `-v` to also delete the database).
```bash

docker compose --profile f1-betting-app down
```
```bash
docker compose --profile f1-betting-app down -v
```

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

## Run a SonarQube analysis

The Gradle build includes the SonarScanner and JaCoCo coverage reporting. Start a SonarQube
server, create a project and generate an analysis token. Then set the token in your terminal
(do not commit it):

```bash
export SONAR_TOKEN="your-analysis-token"
./gradlew sonar -Dsonar.host.url=http://localhost:9000
```

The scan runs the tests, creates an XML coverage report, and uploads the analysis to the server.
Open the server URL to view the results. For a different server, replace the URL. The project key
defaults to `com.sportygroup:f1-betting-platform`; use `-Dsonar.projectKey=...` if your SonarQube
project uses another key. SonarQube Server or SonarQube Cloud must be available to receive the scan;
running `./gradlew sonar` alone does not host SonarQube.

---

## Using the API

Three users are pre-registered, each with **100 EUR**:

| userId | username |
|--------|----------|
| 1      | alice    |
| 2      | bob      |
| 3      | charlie  |

### Example walkthrough

`eventId` comes from the event listing. `betId` is different: the API creates it when a bet is
placed and returns it in the response.

```bash
# 1. Find the 2023 Belgian Grand Prix race and its driver market.
#    Copy the event's eventId and a driver's driverNumber from the response.
curl "http://localhost:8080/api/v1/events?sessionType=race&year=2023&country=belgium"

# 2. Alice bets 10 EUR on Max Verstappen (#1); replace eventId if needed.
curl -X POST http://localhost:8080/api/v1/bets \
  -H "Content-Type: application/json" \
  -d '{"userId": 1, "eventId": "9141", "driverNumber": 1, "amount": 10.00}'

# The response contains bet.betId. Replace 1 below with that returned value:
curl http://localhost:8080/api/v1/bets/1

# 3. The race finished - Verstappen won. Replace 9141 with the eventId:
curl -X POST http://localhost:8080/api/v1/events/9141/outcome \
  -H "Content-Type: application/json" \
  -d '{"winningDriverNumber": 1}'

# 4. Check Alice's balance and bets (balance = 100 - 10 + 10 × odds)
curl http://localhost:8080/api/v1/users/1
curl http://localhost:8080/api/v1/users/1/bets
```

For example, a successful bet response includes:

```json
{
  "bet": {
    "betId": 1,
    "userId": 1,
    "eventId": "9141",
    "driverNumber": 1,
    "amount": 10.00,
    "odds": 3,
    "potentialPayout": 30.00,
    "status": "PENDING",
    "payout": null,
    "placedAt": "2026-11-28T08:30:00Z",
    "settledAt": null
  },
  "userBalance": 90.00
}
```

The `betId` above is only an example. Use the `bet.betId` value returned by your own bet request
in `GET /api/v1/bets/{betId}`.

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

### Monitoring (Spring Boot Actuator)

| Method | Path | Description |
|--------|------|-------------|
| `GET`  | `/actuator/health` | Overall status (`UP`/`DOWN`), including database connectivity. |
| `GET`  | `/actuator/health/liveness`, `/actuator/health/readiness` | Probes for container orchestrators. |
| `GET`  | `/actuator/info` | Application name and description. |
| `GET`  | `/actuator/metrics`, `/actuator/metrics/{name}` | JVM, HTTP request, DB pool and cache metrics (e.g. `http.server.requests`). |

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

### Important behavior

- Currently, only three session types (Event Types) are supported (defined in
  `domain/SessionType.java`): `PRACTICE`, `QUALIFYING` and `RACE`. More may be added in the future.
- Users are identified by the `userId` supplied in a request; there is no authentication.
- Driver odds are randomly generated the first time an event market is requested, then stored and
  reused. A bet saves the odds that were offered when it was placed.
- Event outcomes are submitted manually through the API; the application checks that the selected
  driver took part, but does not verify the result against official race results.
- Stakes must be at least EUR 0.01 and have no more than two decimal places. A user cannot bet more
  than their available balance.
- Placing bets and settling events are protected against conflicting operations. An event can only
  be settled once, and all its bet results and payouts are committed together.
- F1 event data comes from OpenF1. If the provider is unavailable, the API reports a temporary
  service error rather than returning fabricated event data.
