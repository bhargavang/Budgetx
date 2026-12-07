# Features

| Feature | Where | Status |
|---|---|---|
| Register, login, refresh, profile, change password, delete account | user-service | Done |
| JWT check, identity headers, internal-path block, rate limiting, CORS | api-gateway | Done |
| Swagger UI for every service at the gateway | api-gateway | Done |
| Loans with computed EMI, outstanding principal, close, monthly total | emi-service | Done |
| 15 seeded categories, expense CRUD, month and year summaries | expense-service | Done |
| Daily tracker: allowance that rolls over, day notes, savings goal | expense-service | Done |
| Monthly budget: salary − EMIs − spending, investable share by risk profile | budget-service | Done |
| One-time overspend alert per month (Kafka) | budget-service | Done |
| Safety profile, rules-first guidance, optional Claude with validator and daily cap | ai-agent-service | Done |
| Responsive PWA (tab bar on phones, sidebar on laptops), light and dark | frontend | Done |
| UPI pay hand-off (builds a `upi://pay` link; no money handled) | frontend | Done |
| Static demo with in-browser sample backend | frontend, Netlify | Done |
| Market data | market-data-service | Next |
| Portfolio and goals | investment-service | Planned |
| Overspend and reminder notifications | notification-service | Planned |
