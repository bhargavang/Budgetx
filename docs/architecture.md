# Architecture

## Stack

Java 17, Spring Boot 4.1.3, Spring Cloud 2025.1.5 (Gateway 5 on WebFlux, Netflix Eureka, Config, OpenFeign),
Hibernate 7, Spring Kafka 4, Jackson 3, MySQL 8, Redis 7, Kafka 3.5 (Confluent 7.5 images).
Frontend: React 18, Vite 6, React Router 6.30.

## Components

| Component | Port | Role |
|---|---|---|
| frontend (nginx) | 3000 (dev), 8080 (prod, the only public port) | Serves the React build with security headers and a CSP; proxies `/api/`, health and Swagger to the gateway, so the browser sees one origin |
| api-gateway | 8080 (dev only; not published in prod) | JWT check, identity headers, internal-path block, Redis rate limit, CORS, Swagger aggregation |
| eureka-server | 8761 | Service discovery (`lb://` routes) |
| config-server | 8888 | Serves `config-server/src/main/resources/configs/*.yml` (native profile; `git` profile optional) |
| user-service | 8081 | Accounts, BCrypt passwords, issues JWTs |
| emi-service | 8082 | Loans and EMI maths |
| expense-service | 8083 | Expenses, categories, daily tracker; publishes `budget.expense.logged` |
| budget-service | 8084 | Monthly budget from salary, EMIs and spending; consumes expenses, publishes `budget.overspend` |
| ai-agent-service | 8085 | Rules-first guidance, optional Claude call (see [agents.md](agents.md)) |
| market-data, investment, notification | 8086-8088 | Planned; gateway routes already defined |

## Data flow

1. The browser calls `/api/...`. nginx forwards it to the gateway and sets `X-Real-IP` to the caller's address.
2. The gateway rejects internal paths (403) and paths containing `;` (400), strips client-sent `X-User-Id` /
   `X-User-Email`, validates the Bearer access token (except open paths) and adds the verified identity headers.
3. The gateway routes by path to `lb://<SERVICE>` through Eureka. Services trust the identity headers and are
   never published outside the compose network.
4. Synchronous reads between services use OpenFeign: budget reads salary, EMI and expense totals, and
   ai-agent reads profile and budget.
5. Asynchronous events use Kafka. expense-service publishes after the DB commit, and budget-service
   re-checks the month and publishes an overspend alert once per user-month.

Each service owns its own MySQL database (see [database.md](database.md)).

## Hosting

- **Static demo:** Netlify builds `frontend` with `build:demo`, where an in-browser fake backend
  (`src/demo/backend.js`) answers `/api` with sample data. No Java runs.
- **Full stack:** `docker compose --profile all` on one VM. `deploy/oracle-setup.sh` targets Oracle Cloud
  Always Free. `deploy/docker-compose.prod.yml` publishes only nginx (port 8080), leaves the gateway unpublished
  and binds infrastructure to 127.0.0.1. `deploy/backup.sh` dumps MySQL nightly. The real backend is not
  currently hosted, and the compose stack has not been run end to end yet.

## Scaling

Services are stateless (JWT, no sessions), so any of them can run as several instances behind Eureka and
Spring Cloud LoadBalancer. Rate-limit state lives in Redis, so it is shared between gateway instances.
Timeouts bound every hop: nginx 60 s, gateway → service 55 s, Feign 3 s connect / 5-8 s read, Anthropic 40 s,
Kafka publish 2 s, Redis 1 s. Kafka
topics have 3 partitions. The single MySQL instance and single Kafka broker are the limits. Moving
past them means managed MySQL per service and a replicated Kafka cluster.
