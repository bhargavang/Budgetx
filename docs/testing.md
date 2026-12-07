# Testing

## Strategy

- **Unit tests** for the maths and rules: EMI calculator, budget calculator, overspend detector, rule
  engine, allocation builder and AI plan validator.
- **Integration tests** with `@SpringBootTest` + `@AutoConfigureMockMvc` on H2 (MySQL mode). Feign clients and
  `KafkaTemplate` are replaced with `@MockitoBean`, and a fixed `Clock` pins "today".
- **Gateway tests** drive `JwtAuthenticationFilter` with `MockServerWebExchange` (open path, missing token, refresh
  token, spoofed headers, internal path, path-parameter trick) and check the rate-limit key resolver (user id,
  real client IP via nginx, spoofed `X-Real-IP` ignored from a direct caller).
- **Smoke test** against a running stack: `bash deploy/smoke-test.sh http://<host>:8080`.

## Run

```bash
mvn clean verify                 # all modules
mvn -pl user-service test        # one module
```

No Docker is needed for the tests.

| Module | Tests |
|---|---|
| api-gateway | 10 |
| user-service | 12 |
| emi-service | 10 |
| expense-service | 12 |
| budget-service | 12 |
| ai-agent-service | 40 |
| eureka-server, config-server | 0 (no custom code) |
| **Total** | **96** |

## Coverage and gaps

There's no coverage tool configured (no JaCoCo) and no CI. Gaps:

- No Testcontainers, so real MySQL, Kafka message flow and Redis rate limiting are only checked by hand or the
  smoke test.
- No frontend tests.
- The Boot 4 upgrade showed why the gaps matter: tests mocked `KafkaTemplate`, so a missing Kafka starter only
  surfaced in budget-service's context load.
