# Plan

## Milestones

| # | Milestone | Status |
|---|---|---|
| 1 | Platform: eureka-server, config-server, api-gateway with JWT filter and rate limiting | Done |
| 2 | user, emi, expense, budget services; Feign calls; Kafka expense and overspend events | Done |
| 3 | ai-agent-service: rules engine, optional Claude, validator, daily cap | Done |
| 4 | React PWA (phone + laptop) and static Netlify demo | Done |
| 5 | Oracle Cloud deploy script and production compose override | Done (not currently hosted) |
| 6 | Stack upgrade to Spring Boot 4.1.3 / Spring Cloud 2025.1.5, OSV clean-up, gateway path-parameter fix (Nov 2026) | Done |
| 7 | Pre-launch pass: real client IP for rate limits, nginx as the only public port, security headers + CSP, bounded timeouts, AA contrast, backup script (Dec 2026) | Done, compose not yet run |
| 8 | market-data-service (Alpha Vantage) | Next |
| 9 | investment-service (portfolio, goals) | Planned |
| 10 | notification-service (consumes `budget.overspend`) | Planned |

## Follow-ups

- Move to Spring Boot 4.2 + Spring Cloud 2026.0 once start.spring.io maps them (both GA on Maven Central
  since Nov 2026). Boot 4.1 open-source support ends 2027-07-31.
- React Router 7 (the only line with fixes for two moderate advisories; neither affects the app today) and Vite
  6.4.6 (dev-server advisories). Both are small frontend changes.
- Run `docker compose --profile all up` and `deploy/smoke-test.sh` once Docker is available (never verified).
- Token revocation on password change and logout; per-account login throttling; delete a user's data in every
  service when the account is deleted (see [security.md](security.md)).
- Flyway migrations; copy backups off the VM (see [database.md](database.md)).
- CI that runs `mvn verify`, `npm run build` and the OSV scan on every push.
