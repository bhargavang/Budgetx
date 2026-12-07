# Debugging

## Where to look

- **Logs:** `docker compose logs -f <service>` (prod: add `-f deploy/docker-compose.prod.yml --profile all`).
  Local runs log to the console.
- **Health:** `GET /actuator/health` on each service. The gateway's includes Redis.
- **Registry:** Eureka dashboard on `:8761` (on a server, open an SSH tunnel; it listens on 127.0.0.1).
- **Config:** `curl localhost:8888/<service>/default` shows what config-server serves.

## Common failures

| Symptom | Cause | Fix |
|---|---|---|
| `cannot find symbol getX()/builder()` when compiling | Lombok not run (JDK 23+ skips classpath processors) | The root pom names Lombok in `annotationProcessorPaths`; run `mvn clean` |
| `NoSuchMethodError` in tests after a dependency bump | Stale classes in `target/` | `mvn clean verify` |
| Gateway 503 just after startup | Gateway's Eureka cache hasn't seen the service yet (up to ~30 s) | Wait, or check the service registered on `:8761` |
| Gateway health DOWN, requests still work | Redis unreachable; rate limiter fails open | Start Redis / check `REDIS_HOST` |
| `Could not configure topics` at startup | Kafka unreachable | Start Kafka; expenses saved meanwhile produced no events |
| Service uses localhost DB settings | Started before config-server | Restart it once config-server is up |
| user-service won't start: `JWT_SECRET must be at least 32 characters` | Secret missing or short | Set `JWT_SECRET` (`openssl rand -base64 48`) |
| 401 on every call | Gateway and user-service have different `JWT_SECRET`s, or a refresh token was sent | Use the same secret for both; send the access token |
| 403 from gateway | Internal path called from outside | By design; call it service-to-service |
| 400 from gateway, empty body | Path contains `;` | By design; remove path parameters |
| 504 after ~55 s | A service behind the gateway didn't answer | Check that service's logs and its DB / Feign dependencies |
| Saving an expense takes ~2 s | Kafka unreachable; the publish waits 2 s and gives up | Start Kafka |
| Theme flashes on load, CSP error in the console | The inline script in `frontend/index.html` changed, so its hash no longer matches | Update the `sha256-` value in `frontend/nginx.conf` and `netlify.toml` |
| MySQL `Access denied` / unknown database | `init.sql` runs only on a fresh `mysql_data` volume | Create the schema and grant manually, or recreate the volume (destroys data) |
| Port 8080 already in use locally | Another app on 8080 | `java -jar api-gateway/target/api-gateway-1.0.0.jar --server.port=18080` |

## Known noise

- `HV000271: Using @Valid on a container is deprecated` comes from Spring Cloud Gateway's own properties classes.
- `Spring Cloud LoadBalancer is currently working with the default cache` is a dev-cache warning; add Caffeine
  for production.
- `Unable to load io.netty.resolver.dns.macos...` on macOS only; it falls back to system DNS.
