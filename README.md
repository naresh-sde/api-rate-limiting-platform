# API Rate Limiting & Usage Metering Platform

A distributed rate limiter and usage metering layer for APIs. Requests are throttled per API key using an **atomic Redis Lua fixed-window counter**, and usage is reported per key/plan. Safe across multiple replicas because all counters live in Redis.

## Problem

APIs need to protect backend capacity and enforce per-customer quotas. In-memory counters break the moment you run more than one replica (each node counts separately). A correct solution needs an **atomic, shared counter** and a clean enforcement layer in front of the API.

## Architecture

```
   Client (X-API-Key)
        │
        ▼
  ┌──────────────────┐   resolve plan (FREE / PRO)
  │  RateLimitFilter  │───────────────┐
  │  (servlet filter) │                ▼
  └────────┬─────────┘        ┌───────────────────┐
           │                  │  ApiKeyService     │
           ▼                  │  (registry)        │
  ┌──────────────────┐        └───────────────────┘
  │  RedisRateLimiter │  EVAL Lua (INCR + PEXPIRE, atomic)
  │  (fixed window)   │──────────────▶ Redis
  └────────┬─────────┘
           │ allowed?
     ┌─────┴─────┐
     ▼           ▼
  200 OK      429 Too Many Requests (Retry-After)
  + X-RateLimit-Limit / -Remaining / -Reset
```

## Tech Stack

- **Java 21**, **Spring Boot 3.3**
- **Redis** — atomic counter + TTL (the shared limiter state)
- Servlet filter for enforcement
- **Micrometer/Prometheus**, **springdoc-openapi**
- Docker Compose for local Redis

## How it works

1. Requests to `/api/v1/protected/**` are intercepted by `RateLimitFilter`.
2. The `X-API-Key` header is resolved to a plan (`FREE` / `PRO`) via `ApiKeyService`.
3. `RedisRateLimiter` runs a **single Lua script atomically**: `INCR` the key, set `PEXPIRE` on first hit, and return `{allowed, remaining, ttl}`. Atomicity guarantees correctness across concurrent requests and replicas.
4. If allowed, the response is served with `X-RateLimit-*` headers. If exceeded, a `429` is returned with `Retry-After`.
5. `GET /api/v1/usage/{apiKey}` reports current usage for metering/billing.

## Plans

| Plan | Limit | Window |
|------|-------|--------|
| `FREE` | 10 requests | 60s |
| `PRO` | 100 requests | 60s |

Seeded demo keys: `free-key` (FREE), `pro-key` (PRO). Register more via the API.

## Quick Start

```bash
docker compose up -d
./mvnw spring-boot:run
```

- Swagger UI: http://localhost:8080/swagger-ui.html
- Health: http://localhost:8080/actuator/health

## API

**Register a new API key**

```bash
curl -X POST http://localhost:8080/api/v1/api-keys \
  -H "Content-Type: application/json" \
  -d '{ "plan": "PRO" }'
```

**Call the protected resource**

```bash
curl -i http://localhost:8080/api/v1/protected/resource \
  -H "X-API-Key: free-key"
```

Headers on success:

```
X-RateLimit-Limit: 10
X-RateLimit-Remaining: 9
X-RateLimit-Reset: 60
```

When exhausted:

```
HTTP/1.1 429 Too Many Requests
Retry-After: 42
```

**Usage / metering**

```bash
curl http://localhost:8080/api/v1/usage/free-key
```

```json
{ "apiKey": "free-key", "plan": "FREE", "limit": 10, "used": 4, "remaining": 6, "windowSeconds": 60 }
```

## Design decisions & trade-offs

- **Redis Lua for atomicity** — single round-trip, race-free even under high concurrency and across replicas. In-memory counters would diverge per node.
- **Fixed window** — simple and cheap. A smoother result uses a **sliding-window log (ZSET)** or **token bucket**, which costs more memory/compute; noted as roadmap.
- **API key → plan mapping in memory** — fine for a POC; production stores keys/plans in a database with rotation.
- **Fail-open vs fail-closed** — if Redis is down, this POC fails the request. A production gateway typically chooses explicit **fail-open with alerting** for availability.

## Testing

```bash
mvn test     # unit tests, no infrastructure needed
```

- `ApiKeyServiceImplTest` — key registration/resolution (always runs).
- `RateLimiterIT` — **Testcontainers** Redis integration test verifying the limit is enforced. Marked `disabledWithoutDocker = true`, auto-skipped when Docker is unavailable.

## Project Structure

```
src/main/java/com/naresh/ratelimiter
├── config/        # OpenAPI
├── controller/    # demo resource, usage, api-key admin
├── dto/           # request/response records
├── domain/        # RateLimitPlan
├── limiter/       # RedisRateLimiter (Lua)
├── service/       # ApiKeyService, RateLimitService (+ impl)
├── web/           # rate-limit & correlation-id filters
├── exception/     # exceptions + ProblemDetail handler
└── constant/      # API paths
```

## Roadmap

- [ ] Sliding-window (ZSET) and token-bucket strategies
- [ ] Persistent API keys + plans (Postgres) with rotation
- [ ] Per-endpoint and per-tenant composite limits
- [ ] Fail-open mode with circuit breaker + alerting
- [ ] Usage export for billing

## License

MIT
