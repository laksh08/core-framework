# Coding Guidelines — Enterprise Base Framework v1.0.0

Coding standards and conventions for microservices built on the Enterprise Base Framework.

> **Authoritative reference:** [docs/coding-standards.md](../coding-standards.md) defines the full coding standards for framework modules and consuming services. This guide summarizes and extends those standards with framework-specific patterns.

---

## Scope

These guidelines apply to:

- All Java code in `com.enterprise.framework.*` framework modules
- All microservices inheriting `common.service.parent`
- Test code in both framework and service repositories

---

## Language and Compiler

| Rule | Standard |
|---|---|
| Java version | 25 (`--release 25`) |
| Source/target | Managed by `common.build.tools` — do not override |
| Preview features | Not permitted in production code |
| `var` | Local variables only when type is obvious from right-hand side |
| Text blocks | SQL, JSON fixtures, multi-line messages, SOAP envelopes in tests |

---

## Style

| Rule | Standard |
|---|---|
| Style guide | Google Java Style (Checkstyle enforced via `common.build.tools`) |
| Line length | 120 characters |
| Indentation | 4 spaces, no tabs |
| Braces | K&R style (opening brace on same line) |
| Imports | No wildcard imports; organize per Checkstyle rules |
| Trailing whitespace | None |

Checkstyle runs automatically via the `microservice` Maven profile. Fix violations before committing:

```bash
mvn checkstyle:check
```

---

## Package Conventions

### Framework modules

```
com.enterprise.framework.<module>.<concern>

Examples:
  com.enterprise.framework.core.exception
  com.enterprise.framework.rest.controller
  com.enterprise.framework.soap.fault
  com.enterprise.framework.logging.correlation
  com.enterprise.framework.service.integration
```

### Microservices

```
com.<org>.<service>.<layer>

Layers:
  .api          — Controllers, external DTOs
  .endpoint     — SOAP endpoints
  .domain       — Entities, value objects, enums
  .service      — Business logic
  .client       — Outbound provider clients
  .integration  — Alternative name for client package
  .repository   — Persistence gateways
  .config       — Service-specific @Configuration
```

---

## Class Design Conventions

| Type | Convention | Example |
|---|---|---|
| Auto-configuration | `*AutoConfiguration` in `.config` | `CommonRestAutoConfiguration` |
| Configuration properties | `*Properties` with `@ConfigurationProperties` | `RestProperties` |
| SPI contributor | `*Contributor` suffix | `RestExceptionHandlerContributor` |
| SPI mapper | `*Mapper` suffix | `SoapFaultMapper` |
| SPI factory | `*Factory` suffix | `ProviderClientFactory` |
| Base class | `Base*` or `Abstract*` | `BaseRestController`, `AbstractDomainService` |
| REST controller | `*Controller`, extends `BaseRestController` | `OrderController` |
| SOAP endpoint | `*Endpoint`, `@Endpoint` annotation | `AccountEndpoint` |
| Domain service | `*Service`, `@BaseService` | `OrderService` |
| Provider client | `*Client`, `@BaseProviderService` | `CreditProviderClient` |
| Exception | `*Exception`, extends framework hierarchy | `OrderNotFoundException` |
| Error code enum | `*ErrorCode` | `OrderErrorCode` |
| DTO (immutable) | Java `record` preferred | `CreateOrderRequest` |
| Filter | `*Filter` | `CorrelationIdFilter` |

---

## Framework Annotations

Use framework marker annotations for architecture validation (ArchUnit):

| Annotation | Target | Purpose |
|---|---|---|
| `@BaseService` | Domain service classes | Marks business logic layer |
| `@BaseRestEndpoint` | REST controller classes | Marks API layer |
| `@BaseProviderService` | Provider client classes | Marks integration layer |

```java
@Service
@BaseService
public class OrderService { /* ... */ }

@RestController
@BaseRestEndpoint
public class OrderController extends BaseRestController { /* ... */ }

@Service
@BaseProviderService
public class PaymentProviderClient { /* ... */ }
```

---

## Spring Rules

1. **Constructor injection only** — no `@Autowired` on fields
2. **Prefer `@Configuration` + `@Bean`** over component scanning in framework modules
3. **All framework beans overridable** via `@ConditionalOnMissingBean`
4. **No `@ComponentScan`** in framework auto-configurations
5. **Use `@ConfigurationProperties`** over `@Value` for framework settings
6. **Transaction boundaries in domain layer** — not controllers
7. **No `spring.factories`** — use `AutoConfiguration.imports` (Spring Boot 3+)

```java
// Correct — constructor injection
public class OrderController extends BaseRestController {
    private final OrderService orderService;

    public OrderController(CorrelationIdContext ctx, OrderService orderService) {
        super(ctx);
        this.orderService = orderService;
    }
}

// Incorrect — field injection
@Autowired
private OrderService orderService;
```

---

## Immutability and Type Design

| Construct | When to Use |
|---|---|
| `record` | DTOs, value objects, provider responses |
| `sealed class` / `sealed interface` | Closed exception hierarchies, error codes |
| `enum` | Fixed sets of constants (error codes, statuses) |
| `Optional` | Return types only — never fields or method parameters |
| `null` | Avoid in public APIs |

```java
// Preferred — immutable DTO
public record CreateOrderRequest(
        String customerId,
        List<OrderLineItem> items
) {}

// Preferred — sealed error hierarchy
public sealed class OrderException extends BusinessException
        permits OrderNotFoundException, OrderValidationException {}
```

---

## Error Handling

```java
// DO: domain throws typed exceptions
throw new BusinessException("Order not found: " + orderId);

// DO: return ServiceResult for expected failures
return ServiceResult.failure(OrderErrorCode.INSUFFICIENT_STOCK);

// DO: wrap provider failures
throw new ProviderException("Payment provider timeout", cause);

// DON'T: throw generic RuntimeException
throw new RuntimeException("something went wrong");

// DON'T: return null for errors
public Order findById(Long id) { return null; }

// DON'T: catch Exception without re-throw or mapping
try { ... } catch (Exception e) { log.error("failed"); }
```

### Exception hierarchy

```
FrameworkException
├── BusinessException        — business rule violations (HTTP 404/409)
├── ValidationException      — input validation failures (HTTP 400)
├── ProviderException        — outbound integration failures (HTTP 502/503)
└── TechnicalException       — unexpected technical failures (HTTP 500)
```

---

## Logging

```java
// DO: parameterized logging
log.info("Order created: orderId={}, customerId={}", orderId, customerId);

// DO: appropriate log levels
log.debug("Fetching order: orderId={}", orderId);     // diagnostic
log.info("Order created: orderId={}", orderId);       // business events
log.warn("Retry attempt {}: orderId={}", attempt, id); // recoverable issues
log.error("Provider call failed: provider={}", name, ex); // failures

// DON'T: string concatenation
log.info("Order created: " + orderId);

// DON'T: log PII without masking
log.info("Customer SSN: {}", ssn);

// DON'T: use System.out
System.out.println("debug: " + value);
```

---

## Configuration Properties

Follow the `framework.<module>.<setting>` namespace:

```java
@ConfigurationProperties(prefix = "framework.orders")
public class OrderProperties {
    private int maxItemsPerOrder = 100;
    private Duration reservationTimeout = Duration.ofMinutes(30);
    // getters/setters
}
```

Service-specific properties use the service's own prefix (not `framework.*`):

```yaml
# Service-specific (not framework)
provider:
  payment:
    base-url: https://payments.enterprise.local

# Framework-managed
framework:
  rest:
    security:
      enabled: true
logging:
  framework:
    service-name: order-service
```

---

## Testing Standards

| Layer | Test Type | Framework |
|---|---|---|
| Unit | Pure logic | JUnit 5 + Mockito |
| Auto-config | Context slice | `@ApplicationModuleTest` (Boot 4) |
| REST | Web slice | `@WebMvcTest` + MockMvc |
| SOAP | WS slice | `@SpringBootTest` + TestRestTemplate |
| Integration | Full context | `@SpringBootTest` |
| Provider | WireMock | `wiremock-standalone` |
| Architecture | Layer rules | ArchUnit |

### Minimum coverage

- Framework modules: **80% line coverage**
- Service domain layer: **80% line coverage** (recommended)
- Provider clients: **100% of error paths** (required)

### Test naming

```java
@Test
void findById_existingOrder_returnsOrder() { }

@Test
void findById_missingOrder_throwsBusinessException() { }

@Test
void create_invalidInput_throwsValidationException() { }
```

Pattern: `methodName_condition_expectedOutcome`

---

## Native / AOT Compatibility

- No runtime reflection in public APIs
- Register reflection hints in `META-INF/spring/aot/` or `META-INF/native-image/`
- Avoid CGLIB-proxied beans where interface proxy suffices
- No dynamic class loading
- Prefer records and final classes for DTOs

---

## Javadoc Requirements

Required for:

- All public API classes and methods in framework modules
- All SPI interfaces
- All `@ConfigurationProperties` fields
- Service public API endpoints (controllers, endpoints)

```java
/**
 * Creates a new order for the given customer.
 *
 * @param request order creation request with line items
 * @return created order wrapped in ServiceResult
 * @throws ValidationException if request fails validation
 */
public ServiceResult<Order> create(CreateOrderRequest request) { }
```

Not required for:

- Private methods
- Test classes
- Package-private implementation details

---

## Maven POM Rules

| Rule | Detail |
|---|---|
| Parent | Always `common.service.parent` |
| Versions | Never hardcode — BOM manages all versions |
| GroupId | `com.enterprise.framework` for framework; `com.<org>` for services |
| Dependencies | Declare only what you need |
| Plugins | Inherited from parent — override only with justification |

---

## Prohibited Practices

| Prohibited | Alternative |
|---|---|
| `System.out.println` | SLF4J logger |
| Catching `Exception` without re-throw | Catch specific types; wrap in framework exceptions |
| Cyclic module dependencies | Follow dependency graph in architecture docs |
| Hardcoded dependency versions | Use BOM |
| `spring.factories` | `AutoConfiguration.imports` |
| Field `@Autowired` | Constructor injection |
| `@ComponentScan` in framework modules | Explicit `@Bean` registration |
| Returning `null` for errors | `ServiceResult` or typed exceptions |
| Logging PII | Framework masking configuration |
| Forking framework code | SPI extension model |

---

## Pull Request Requirements

Before merging any PR:

- [ ] Checkstyle passes (`mvn checkstyle:check`)
- [ ] Unit tests added/updated for changed behavior
- [ ] Javadoc on new public API
- [ ] ADR committed if architectural change
- [ ] CHANGELOG entry for framework changes
- [ ] No hardcoded dependency versions introduced
- [ ] Framework property namespaces used correctly

---

## Related Documents

- [docs/coding-standards.md](../coding-standards.md) — authoritative coding standards
- [docs/naming-standards.md](../naming-standards.md) — naming conventions
- [BEST-PRACTICES.md](BEST-PRACTICES.md) — architectural recommendations
- [EXTENSION-GUIDE.md](EXTENSION-GUIDE.md) — SPI development guidelines
