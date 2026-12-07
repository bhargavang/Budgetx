# Integrations

| Service | Used by | If it fails |
|---|---|---|
| Anthropic API (optional) | ai-agent-service | Errors, or no answer within 40 s (no retry), fall back to rules-only guidance with a note (`AiUnavailableException`), well inside nginx's 60 s. No key = rules-only always. Calls are capped per user per day |
| MySQL 8 | all business services | A service can't start without it (prod compose restarts it, `restart: unless-stopped`). If it drops later, DB requests fail with 500 and health goes DOWN until the pool reconnects |
| Redis 7 | api-gateway (rate limiter) | Requests still pass (the limiter fails open within the 1 s Redis timeout and logs `Error calling rate limiter lua`); gateway health reports DOWN |
| Kafka | expense-service → budget-service | Expenses still save; the publish gives up after 2 s (`max.block.ms`, the default 60 s outlasted nginx) and the event is logged and dropped. No overspend alerts until Kafka is back. `Could not configure topics` at startup |
| Eureka | gateway, all services | Clients keep their cached registry for a while. New instances can't be found, and the gateway answers 503 for services it can't resolve |
| Config server | business services | `optional:configserver:` falls back to each service's bundled `application.yml` |
| Feign calls between services | budget, expense, ai-agent | Timeouts: 3 s connect, 5 s read (ai-agent 8 s). budget and ai-agent answer 503; the daily tracker still works without emi-service (`emiAvailable: false`) |
| Any service behind the gateway | api-gateway | Connect timeout 3 s; no response in 55 s → 504 |
| UPI apps | frontend | Only a `upi://pay` link is opened. BudgetX never sees a payment result or handles money |
| Netlify | static demo | Demo offline; nothing else depends on it |
| Oracle Cloud (Always Free) | deploy target | Capacity errors on VM creation are common; see deploy/README.md |
| Alpha Vantage | market-data-service (planned) | Not used yet; the key in `.env.example` is for that phase |
