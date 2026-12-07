# Security

## Threat model

| Asset | Threat | Control |
|---|---|---|
| Salary, DOB, phone, spending | Another logged-in user reads them (IDOR) | Services scope every query by the gateway-set `X-User-Id`; client copies are stripped |
| Internal endpoints (salary, totals) | Called from outside | Gateway `internal-paths` → 403; paths with `;` → 400 so path parameters can't dodge the match |
| Accounts | Credential stuffing, brute force | BCrypt; Redis rate limit 20 req/s (burst 40) per user, or per real client IP for anonymous calls |
| Tokens | Forgery, refresh-as-access | HS512 with a ≥ 32-char secret; a `type` claim check at the gateway and in user-service |
| Infrastructure | Direct DB/Redis/Kafka/Eureka/gateway access | In prod only nginx is published (8080); the gateway and business services are not, and infra binds to 127.0.0.1 |
| AI output | Unsafe or promotional advice | `AiPlanValidator` (see [agents.md](agents.md)); anonymous numbers only sent to the AI |

## Auth and sessions

Stateless JWTs from user-service: the access token lasts 15 minutes, the refresh token 7 days. The web app keeps
the session in `localStorage`. Logout clears it client-side. There is no server-side revocation.

## Secrets

All secrets come from `.env` (git-ignored) or the server's environment. `.env.example` holds placeholders only.
`deploy/oracle-setup.sh` generates random DB and JWT secrets on the VM. The Anthropic key is optional and never
leaves the server.

## Headers, CSP and CORS

- nginx (`frontend/nginx.conf` + `frontend/security-headers.conf`) and the Netlify demo (`netlify.toml`) send
  `X-Frame-Options: DENY`, `X-Content-Type-Options: nosniff`, `Referrer-Policy`, `Permissions-Policy`, and on the
  app's HTML a Content-Security-Policy: scripts from the app's own origin plus the hash of the inline theme
  snippet in `index.html`, styles and fonts from the app and Google Fonts, no framing. **If you change that
  inline snippet, update the hash in both files.** Checked in a browser with no CSP violations.
- No HSTS: the deploy is plain HTTP on the VM's IP. Add it with TLS.
- Gateway: CORS allowlist from `CORS_ALLOWED_ORIGINS`. The actuator exposes only `health` and `info` (the
  `/actuator/gateway` route API is not reachable).

## Rate limiting and the client IP

Anonymous calls are keyed by IP. nginx sets `X-Real-IP`, and the gateway trusts it only when the connection comes
from a private or loopback address (nginx on the compose network). In prod the gateway isn't published, so
nobody else can set that header. Signed-in calls are keyed by user id.

## Dependency audit (OSV, rechecked 2026-12-01, Maven runtime scope)

| | Critical | High | Moderate |
|---|---|---|---|
| Spring Boot 3.3.0 / Cloud 2023.0.2 | 17 | 90 | 102 |
| Spring Boot 4.1.3 / Cloud 2025.1.5 + 3 pins | 0 | 0 | 2 |

The pins (`lz4-java`, `snappy-java`, `guava`) are in the root `pom.xml`. The remaining moderates are
opentelemetry-api 1.62.0 (ai-agent) and httpclient 4.5.3 (Eureka). Frontend: react-router 6.30.6 has 2
moderates that need SSR or untrusted link targets (BudgetX uses neither), and vite 6.0.7 has dev-server-only
highs.

## Known gaps

- **Rate limiter fails open:** if Redis is down, requests pass unthrottled.
- **Login throttling is per IP only** (20 req/s): there's no per-account lockout against slow credential stuffing.
- **No revocation:** a refresh token stays valid for 7 days after a password change.
- **Account deletion is partial:** `DELETE /api/users/me` removes the user row only; EMIs, expenses, safety
  profile and guidance stay in the other services' databases.
- **Library messages in 400s:** the `IllegalArgumentException` handlers echo the exception message, so a bad path
  value can return text like `For input string: "abc"`. No stack traces are ever returned.
- **Swagger UI is public** (through nginx). It shows API shape only, no data.
- Registration reveals whether an email or phone is already used (409), the usual sign-up trade-off.
- No admin or demo accounts are seeded. The Netlify demo has no backend at all.
