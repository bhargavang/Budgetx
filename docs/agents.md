# Agents

## For AI coding agents working in this repo

- Build and test with `mvn clean verify` from the root (JDK 17+; JDK 23+ works because the root pom names Lombok
  as the annotation processor). Run `mvn clean` after any dependency bump, because stale classes cause
  `NoSuchMethodError`.
- Frontend: `cd frontend && npm ci && npm run dev`. `npm run build:demo` builds the Netlify demo.
- Conventions: DTOs are Java records, entities use Lombok, errors use `ProblemDetail` from a
  `GlobalExceptionHandler`, and time comes from an injected `Clock` so tests can pin "today".
- Business services trust `X-User-Id`. **Any new service-to-service endpoint must be added to
  `budgetx.security.internal-paths` in `api-gateway/src/main/resources/application.yml`**, or every
  logged-in user can call it.
- Spring Boot 4 rules this codebase follows: use the `spring-boot-starter-<tech>` starters (for example
  `spring-boot-starter-kafka`, not bare `spring-kafka`), Jackson 3 (`tools.jackson.*`), `@MockitoBean`, and
  Gateway properties under `spring.cloud.gateway.server.webflux.*`.
- Never commit secrets or `.env`. Read keys from env vars only.
- The CSP in `frontend/nginx.conf` and `netlify.toml` pins the hash of the inline theme script in
  `frontend/index.html`. Change one, update the others.
- Follow the workspace rules in `~/Desktop/Claude/CLAUDE.md`: ask before any commit, push or deploy; commit as
  Bhargav Angadi; add no AI attribution anywhere; keep the docs in `docs/` current.

## AI agent in the product (ai-agent-service)

`POST /api/recommendations/generate` builds guidance in this order:

1. `FinancialRuleEngine` applies fixed rules: overspending blocks investing, an emergency fund comes first,
   insurance comes before investing, equity is capped by risk profile and by 100 − age, gold at 15%, PPF at
   ₹12,500/month.
2. If `ANTHROPIC_API_KEY` is set and the user has AI calls left today (`AI_DAILY_LIMIT_PER_USER`, default 5),
   `AnthropicAiPlanner` calls Claude (`ANTHROPIC_MODEL`, default `claude-opus-5-5`) through the official
   Anthropic Java SDK with structured JSON output. The prompt carries anonymous numbers only: age, salary,
   EMI, spend, amount to invest, caps, dependents and insurance flags. No name, email or id is sent.
3. `AiPlanValidator` treats the answer as untrusted. It removes reasons that name brands, banned instruments,
   links or return figures, and rejects plans that break 100%, the equity cap or the gold cap.
4. If the AI is off, over its limit, failing or rejected, the rules-only split is returned with a note
   (`mode` = `RULES_ONLY`). Every result is stored in `guidance` for review.
