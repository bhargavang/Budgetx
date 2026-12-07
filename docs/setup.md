# Setup

## Prerequisites

JDK 17+, Maven 3.9+, Docker with Compose v2, Node 20+ (frontend).

## Environment

```bash
cp .env.example .env
openssl rand -base64 48     # paste as JWT_SECRET (at least 32 characters)
```

| Variable | Required | Notes |
|---|---|---|
| `MYSQL_PASSWORD`, `MYSQL_ROOT_PASSWORD` | yes | compose refuses to start without them |
| `JWT_SECRET` | yes | shared by gateway and user-service |
| `MYSQL_USERNAME` | no | default `budgetx` |
| `ANTHROPIC_API_KEY` | no | empty = rules-only guidance |
| `ANTHROPIC_MODEL`, `AI_DAILY_LIMIT_PER_USER` | no | defaults `claude-opus-5-5`, 5 |
| `CORS_ALLOWED_ORIGINS` | no | default `http://localhost:3000` |
| `FRONTEND_PORT` | no | default 3000; 80 on a server |
| `EUREKA_URL`, `CONFIG_SERVER_URL`, `MYSQL_HOST`, `REDIS_HOST`, `KAFKA_BOOTSTRAP_SERVERS` | no | set by compose; localhost defaults for local runs |

## Run everything in Docker

```bash
mvn clean package -DskipTests
docker compose --profile all up -d --build     # web app on http://localhost:3000
```

## Local development

```bash
docker compose up -d                            # MySQL, Redis, Zookeeper, Kafka only
export JWT_SECRET=... MYSQL_PASSWORD=...
(cd eureka-server && mvn spring-boot:run)       # then config-server, api-gateway, then any service
(cd frontend && npm install && npm run dev)     # Vite proxies /api to localhost:8080
```

Start config-server before the business services. Otherwise they fall back to their bundled
`application.yml` (the import is `optional:`).

## Deploy

- **Full stack on a VM:** follow [deploy/README.md](../deploy/README.md). `deploy/oracle-setup.sh` installs
  Docker, writes `.env` with random secrets, builds and starts the stack with `deploy/docker-compose.prod.yml`
  (only nginx is public, on port 8080), and runs `deploy/smoke-test.sh`. Add `deploy/backup.sh` to cron.
  None of the compose setup has been run end to end yet, because no Docker was available while it was written.
- **Static demo:** connect the repo to Netlify. `netlify.toml` builds `frontend` with `npm run build:demo` and
  sets security headers.
