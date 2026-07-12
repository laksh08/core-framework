# Best Practices — Enterprise Base Framework v1.0.0

Architectural and operational recommendations for building microservices on the Enterprise Base Framework.

---

## Module Selection

### Choose the smallest module set

```mermaid
graph TD
    A[What does your service need?] --> B{Exposes HTTP JSON?}
    B -->|Yes| C[common.rest.service]
    B -->|No| D{Exposes SOAP?}
    D -->|Yes| E[common.soap.service]
    D -->|No| F[common.core.service]

    C --> G[Add common.logging explicitly]
    E --> G
    F --> G
```

| Practice | Rationale |
|---|---|
| Use `common.rest.service` for REST-only services | Avoids JAXB/SOAP transitive dependencies |
| Use `common.soap.service` for SOAP-only services | Avoids WebMVC/Jackson overhead |
| Use `common.core.service` for workers and batch jobs | Minimal classpath, fastest startup |
| Avoid `common.all` unless prototyping | Pulls REST + SOAP — violates dependency minimization |
| Never mix REST and SOAP without ADR | Prevents accidental classpath bloat |

---

## Layered Architecture

Keep strict separation between layers:

```
┌─────────────────────────────────────┐
│  Transport Layer (api / endpoint)   │  ← Thin: map requests/responses only
├─────────────────────────────────────┤
│  Domain Layer (service)             │  ← Business logic, transactions
├─────────────────────────────────────┤
│  Integration Layer (client)           │  ← Outbound provider calls
├─────────────────────────────────────┤
│  Persistence Layer (repository)     │  ← Data access
└─────────────────────────────────────┘
```

### Rules

1. **Controllers never contain business logic** — delegate to `@Service` classes
2. **Domain services never import HTTP or SOAP types** — use `ServiceResult<T>`
3. **Provider clients never contain business rules** — protocol translation only
4. **Transaction boundaries in the service layer** — not in controllers or repositories
5. **Exceptions are typed** — `BusinessException`, `ValidationException`, `ProviderException`

---

## Dependency Management

| Do | Don't |
|---|---|
| Inherit `common.service.parent` | Copy plugin configuration manually |
| Let BOM manage all versions | Hardcode dependency versions in service POMs |
| Run `mvn enforcer:enforce` in CI | Ignore convergence warnings |
| Use `dependency:tree` before adding deps | Add dependencies without impact analysis |
| Declare only what you need | Depend on `common.all` by default |

---

## Configuration

### Use framework property namespaces

```yaml
# Correct — framework namespaces
framework:
  rest:
    virtual-threads-enabled: true
logging:
  framework:
    service-name: order-service
soap:
  framework:
    enabled: true

# Incorrect — ad-hoc properties for framework concerns
myapp:
  use-virtual-threads: true    # Don't reinvent framework config
```

### Externalize environment-specific values

| Environment | Approach |
|---|---|
| Local dev | `application-local.yml` (gitignored) |
| Staging/Production | Config server or environment variables |
| Secrets | Vault / secrets manager — never in source control |

### Disable features incrementally

When adopting the framework on an existing service, enable one concern at a time:

1. Build alignment (parent POM)
2. Structured logging
3. REST conventions / error handling
4. OpenAPI
5. Security integration

---

## Error Handling

### Domain layer

```java
// Expected failure — return ServiceResult
public ServiceResult<Order> cancel(Long id) {
    Order order = findOrder(id);
    if (order.isShipped()) {
        return ServiceResult.failure(OrderErrorCode.ALREADY_SHIPPED);
    }
    order.cancel();
    return ServiceResult.success(order);
}

// Exceptional failure — throw typed exception
public ServiceResult<Order> findById(Long id) {
    return orderRepository.findById(id)
            .map(ServiceResult::success)
            .orElseThrow(() -> new BusinessException("Order not found: " + id));
}
```

### Transport layer

- REST: Let `GlobalRestExceptionHandler` map exceptions — do not catch in controllers
- SOAP: Let `SoapFaultHandler` map exceptions — do not build faults manually
- Extend via SPI (`RestExceptionHandlerContributor`, `SoapFaultMapper`) — do not replace handlers

---

## Logging and Observability

| Practice | Detail |
|---|---|
| Use parameterized logging | `log.info("Order created: orderId={}", id)` |
| Never log PII unmasked | Framework masking handles common patterns |
| Include correlation ID | Automatic via `CorrelationIdFilter` |
| Set `service-name` | `logging.framework.service-name` in every service |
| Use structured JSON | `logging.framework.json-logging-enabled: true` |
| Avoid custom logback XML | Override via `logging.framework.external-config-location` if needed |

### MDC fields available automatically

- `correlationId` — from request header
- `traceId` — from Micrometer tracing (when enabled)
- `spanId` — from Micrometer tracing (when enabled)
- `serviceName` — from configuration

---

## Security

| Practice | Detail |
|---|---|
| Enable OAuth2 resource server | `framework.rest.security.enabled: true` in production |
| Disable security only in local dev | Never in staging/production |
| Use permit-all paths sparingly | Default includes health and OpenAPI only |
| Propagate correlation, not credentials | Framework handles header propagation |
| Scan dependencies in CI | `mvn -Psecurity verify` |
| Generate SBOM | `mvn -Psbom package` |

See [SECURITY-CHECKLIST.md](SECURITY-CHECKLIST.md) for the complete review.

---

## Testing Strategy

```mermaid
graph TD
    A[Testing Pyramid] --> B[Unit Tests - Domain/Service]
    A --> C[Slice Tests - Controller/Endpoint]
    A --> D[Integration Tests - Full Context]
    A --> E[Contract Tests - Provider/Consumer]

    B --> B1[JUnit 5 + Mockito]
    C --> C1["@WebMvcTest / SOAP slice"]
    D --> D1["@SpringBootTest"]
    E --> E1[WireMock / Pact]
```

| Layer | Minimum Coverage |
|---|---|
| Domain services | 80%+ line coverage |
| Controllers/endpoints | Key happy paths + error paths |
| Provider clients | WireMock for all external calls |
| Auto-configuration | Context load test per module |

### Test isolation

- **Never test against live providers** — use WireMock or contract stubs
- **Use H2 or Testcontainers** for database integration tests
- **Run ArchUnit** to enforce package layering rules

---

## Performance

### Virtual threads (default on)

Virtual threads are enabled by default in REST services (`framework.rest.virtual-threads-enabled: true`).

| When to keep enabled | When to disable |
|---|---|
| I/O-bound workloads (typical REST) | Proven pinning with synchronized JDBC drivers |
| High concurrency APIs | CPU-bound computation in request thread |
| New services (always start enabled) | Legacy libraries incompatible with virtual threads |

Monitor for pinning:

```bash
# JVM flag for pinning detection
-Djdk.tracePinnedThreads=full
```

### General performance practices

- Use `@Transactional(readOnly = true)` for read operations
- Paginate list endpoints — use `PageResponse<T>` from `BaseRestController`
- Set provider timeouts explicitly — never rely on defaults
- Configure circuit breakers for external dependencies

---

## Native Image / GraalVM

| Practice | Detail |
|---|---|
| Start with JVM deployment | Native is an optimization, not a requirement |
| Test native builds in CI | `-Pnative` profile |
| Register JAXB reflection hints | Required for SOAP services |
| Avoid runtime reflection in service code | Use constructor injection, records |
| Use AOT hints for custom beans | `META-INF/spring/aot/` or `META-INF/native-image/` |

---

## Versioning and Upgrades

| Practice | Detail |
|---|---|
| Bump only parent POM version | Never edit individual dependency versions |
| Read CHANGELOG before upgrading | Check for deprecations and behavior changes |
| Test in staging before production | Always |
| Pin framework version in parent | Use exact version, not ranges |
| Report issues to platform team | Slack `#platform-support` |

---

## Code Organization

### Package structure (microservices)

```
com.<org>.<service>/
├── <Service>Application.java
├── api/              # REST controllers, request/response DTOs
├── endpoint/         # SOAP endpoints
├── domain/           # Entities, value objects
├── service/          # Business logic
├── client/           # Outbound provider clients
├── repository/       # Persistence
└── config/           # Service-specific configuration
```

### Naming conventions

| Type | Convention | Example |
|---|---|---|
| Controller | `*Controller` | `OrderController` |
| SOAP endpoint | `*Endpoint` | `AccountEndpoint` |
| Domain service | `*Service` | `OrderService` |
| Provider client | `*Client` | `CreditProviderClient` |
| DTO | `*Request`, `*Response` | `CreateOrderRequest` |
| Error codes | `*ErrorCode` | `OrderErrorCode` |

---

## Anti-Patterns to Avoid

| Anti-Pattern | Why It's Harmful | Alternative |
|---|---|---|
| `common.all` for every service | Pulls unnecessary SOAP/REST deps | Select specific module |
| God controller with 500+ lines | Untestable, violates SRP | Split by resource/aggregate |
| Catching `Exception` in controllers | Hides errors, breaks error contract | Let framework handler map |
| Custom `@ControllerAdvice` | Duplicates framework behavior | Use `RestExceptionHandlerContributor` |
| Hardcoded URLs in Java | Environment coupling | `application.yml` or config server |
| `System.out.println` | Bypasses structured logging | SLF4J logger |
| Field `@Autowired` injection | Untestable, hides dependencies | Constructor injection |
| Returning `null` for errors | Ambiguous API contract | `ServiceResult` or exceptions |
| Forking framework source | Upgrade nightmare | SPI extension model |
| Ignoring enforcer warnings | Version drift, classpath conflicts | Fix before merging |

---

## Documentation

| Practice | Detail |
|---|---|
| Document service-specific ADRs | For architectural decisions beyond framework defaults |
| Maintain OpenAPI descriptions | `@Operation`, `@Schema` annotations on controllers |
| Keep README per service | Run instructions, port, dependencies |
| Reference framework version | In service README and deployment manifests |

---

## Related Guides

- [CODING-GUIDELINES.md](CODING-GUIDELINES.md) — code style and conventions
- [EXTENSION-GUIDE.md](EXTENSION-GUIDE.md) — SPI customization
- [CUSTOMIZATION-GUIDE.md](CUSTOMIZATION-GUIDE.md) — bean overrides and configuration
- [SECURITY-CHECKLIST.md](SECURITY-CHECKLIST.md) — security review
- [RELEASE-CHECKLIST.md](RELEASE-CHECKLIST.md) — pre-deployment checklist
