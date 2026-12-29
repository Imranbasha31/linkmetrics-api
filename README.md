# ShortLink API

A URL shortener REST API built with **Java 17 + Spring Boot 3**. Paste a long
URL, get a short code, and track how many times the short link was opened.

Built as a backend learning project to practise REST API design, layered
architecture, JPA relationships, validation and clean error handling.

![ShortLink API architecture](docs/architecture.svg)

## Features

- Create short links from long URLs (`POST /api/links`)
- Optional **custom alias** — e.g. `/my-portfolio` instead of a generated code
- Optional **expiry date** — expired links return `410 Gone`
- Redirect with click tracking (`GET /{code}` -> `302 Found`)
- **Click analytics** — total clicks and clicks in the last 7 days, with
  referrer and user-agent stored per click
- Deactivate a link without deleting its history (`DELETE /api/links/{code}`)
- Recent links list, input validation, reserved-word protection
- Consistent JSON error responses for 400 / 404 / 409 / 410

## Tech stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.3 (Web, Data JPA, Validation, Actuator) |
| Database | H2 by default, MySQL via environment variables |
| Build | Maven |
| Tests | JUnit 5 |

## How the short code is generated

Instead of random strings (which can collide), the code is the database id
encoded in **Base62** (`0-9`, `a-z`, `A-Z`). Because every id is unique, every
code is unique — no collision checks or retries needed. An offset keeps early
codes at least 3 characters long.

```text
id 1      -> code "q0V" (Base62 of id + offset)
id 1000   -> a different, still short code
```

## Architecture

```mermaid
flowchart LR
    Client --> Controller
    Controller --> Service
    Service --> ShortLinkRepository
    Service --> ClickEventRepository
    ShortLinkRepository --> DB[(H2 / MySQL)]
    ClickEventRepository --> DB
```

`Controller -> Service -> Repository -> Database`, with DTO records for
request/response bodies and a global exception handler for error JSON.

## Run it

Requires JDK 17+ and Maven.

```bash
mvn spring-boot:run
```

The API starts on `http://localhost:8080` with an in-memory H2 database, so
there is nothing else to install. To use MySQL instead:

```bash
DB_URL=jdbc:mysql://localhost:3306/shortlink DB_USERNAME=root DB_PASSWORD=yourpassword DB_DRIVER=com.mysql.cj.jdbc.Driver mvn spring-boot:run
```

Or with Docker:

```bash
docker build -t shortlink-api .
docker run -p 8080:8080 shortlink-api
```

## API examples

Create a link:

```bash
curl -X POST http://localhost:8080/api/links   -H "Content-Type: application/json"   -d '{"url": "https://github.com/Imranbasha31"}'
```

Create with a custom alias and expiry:

```bash
curl -X POST http://localhost:8080/api/links   -H "Content-Type: application/json"   -d '{"url": "https://imran-basha-dev-portfolio.vercel.app",
       "customAlias": "my-portfolio",
       "expiresAt": "2027-12-31T23:59:00"}'
```

Open the short link (redirects and counts the click):

```bash
curl -i http://localhost:8080/my-portfolio
```

See statistics:

```bash
curl http://localhost:8080/api/links/my-portfolio/stats
```

Deactivate:

```bash
curl -X DELETE http://localhost:8080/api/links/my-portfolio
```

## Endpoints

| Method | Path | Description |
|---|---|---|
| POST | `/api/links` | Create a short link |
| GET | `/api/links` | 20 most recent links |
| GET | `/{code}` | Redirect to the original URL |
| GET | `/api/links/{code}/stats` | Click statistics |
| DELETE | `/api/links/{code}` | Deactivate a link |
| GET | `/actuator/health` | Health check |

## Tests

```bash
mvn test
```

## What I would add next

- JWT authentication so each user manages only their own links
- Redis cache on the redirect path (the hot path) with a short TTL
- Rate limiting per IP on link creation
- QR code generation for each short link
- Daily click chart data for a small dashboard

## Author

**Imran Basha** — B.Sc. Computer Science (2026), Chennai.
Java backend developer in training: Java, Spring Boot, SQL, REST APIs.
GitHub: [@Imranbasha31](https://github.com/Imranbasha31) ·
Portfolio: https://imran-basha-dev-portfolio.vercel.app

## More projects

| Project | Repository | Architecture diagram |
|---|---|---|
| LinkMetrics API — URL shortener with custom aliases, expiry and click analytics | [github.com/Imranbasha31/linkmetrics-api](https://github.com/Imranbasha31/linkmetrics-api) | [gitdiagram.com/Imranbasha31/linkmetrics-api](https://gitdiagram.com/Imranbasha31/linkmetrics-api) |
| HireReady Spring AI — resume vs job-description matcher and interview-question generator | [github.com/Imranbasha31/hireready-spring-ai](https://github.com/Imranbasha31/hireready-spring-ai) | [gitdiagram.com/Imranbasha31/hireready-spring-ai](https://gitdiagram.com/Imranbasha31/hireready-spring-ai) |
