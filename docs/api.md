# API

Everything goes through the gateway (`:8080`, or `/api` on the web app's origin). JSON in, JSON out.
Swagger UI: `/swagger-ui.html` at the gateway, with a dropdown per service.

## Auth levels

| Level | Meaning |
|---|---|
| public | No token (gateway `open-paths`) |
| bearer | `Authorization: Bearer <access token>`. The gateway adds `X-User-Id` / `X-User-Email` and services read the caller from them |
| internal | Service-to-service only (Feign). The gateway answers **403** for these paths |

## Endpoints

| Method | Path | Auth | Service |
|---|---|---|---|
| POST | /api/auth/register, /api/auth/login, /api/auth/refresh | public | user |
| GET, PATCH, DELETE | /api/users/me | bearer | user |
| PUT | /api/users/me/password | bearer | user |
| GET | /api/users/{id}/salary, /api/users/{id}/profile | internal | user |
| POST, GET | /api/emis | bearer | emi |
| GET | /api/emis/summary | bearer | emi |
| GET, PUT, DELETE | /api/emis/{id} | bearer | emi |
| PATCH | /api/emis/{id}/close | bearer | emi |
| GET | /api/emis/total?userId=&month=&year= | internal | emi |
| GET | /api/expense-categories | bearer | expense |
| POST, GET | /api/expenses | bearer | expense |
| GET | /api/expenses/summary/month, /api/expenses/summary/year | bearer | expense |
| GET, PUT, DELETE | /api/expenses/{id} | bearer | expense |
| GET | /api/expenses/daily?date= | bearer | expense |
| PUT | /api/expenses/daily/{date}/note | bearer | expense |
| GET, PUT | /api/expenses/daily/settings | bearer | expense |
| GET | /api/expenses/total?userId=&month=&year= | internal | expense |
| GET | /api/budgets/current | bearer | budget |
| GET | /api/budgets/summary?userId=&month=&year= | internal | budget |
| GET, PUT | /api/ai/safety-profile | bearer | ai-agent |
| GET | /api/ai/status | bearer | ai-agent |
| POST | /api/recommendations/generate | bearer | ai-agent |
| GET | /api/recommendations/latest | bearer | ai-agent |
| GET | /actuator/health | public | gateway |

The README has field-level notes for each service (request bodies, daily-budget formula, guidance rules).

## Tokens

`POST /api/auth/login` returns `{accessToken, refreshToken, tokenType: "Bearer", expiresInSeconds: 900, user}`.
Access tokens last 15 minutes and refresh tokens 7 days. Both are HS512 JWTs with `sub` = email, `uid` = user
id and `type` = `access` | `refresh`.

## Errors

Services answer errors as RFC 7807 `ProblemDetail` JSON (`status`, `detail`, `instance`).

| Status | When |
|---|---|
| 400 | Validation failed, malformed input, or a path containing `;` (gateway) |
| 401 | Missing, invalid, expired or refresh token; missing `X-User-Id` |
| 403 | Internal path called from outside |
| 404 | Not found or not owned by the caller |
| 409 | Email or phone already registered |
| 429 | Rate limit (20 req/s, burst 40, per user, or per client IP when anonymous) |
| 503 | A service it depends on is down (Feign) |
| 504 | A service didn't answer within 55 s (gateway) |

## Kafka events

| Topic | Producer → consumer | Key | Value |
|---|---|---|---|
| `budget.expense.logged` | expense → budget | userId | `{userId, expenseId, amount, category, expenseDate}` |
| `budget.overspend` | budget → (notification, planned) | userId | `{userId, month, year, monthlySalary, totalEmi, totalExpenses, overBy}` |

Values are plain JSON without type headers. Dates are ISO strings.
