# Coding Standards

## Scope

All Java code in `com.enterprise.framework.*` modules and consuming microservices.

## Language & Style

| Rule | Standard |
|---|---|
| Java version | 25 (`--release 25`) |
| Style guide | Google Java Style (Checkstyle enforced) |
| Line length | 120 characters |
| Indentation | 4 spaces, no tabs |
| Braces | K&R (same line) |
| `var` | Local variables only when type obvious |
| `null` | Avoid in public APIs; use `Optional` sparingly in domain |
| Records | Preferred for immutable DTOs (`ApiResponse`, `PageRequest`) |
| Sealed classes | For closed exception hierarchies |
| Text blocks | SQL, JSON fixtures, multi-line messages |

## Package Conventions

```
com.enterprise.framework.<module>.<concern>
com.<org>.<service>.<layer>     # microservices

Layers in services:
  .api          # DTOs exposed externally
  .domain       # business logic
  .integration  # provider clients
  .config       # service-specific @Configuration
```

## Class Design

| Type | Convention |
|---|---|
| Auto-configuration | `*AutoConfiguration` in `.config` package |
| Properties | `*Properties` with `@ConfigurationProperties` prefix `framework.<module>` |
| SPI | Interface in appropriate package; `*Contributor`, `*Mapper`, `*Factory` suffix |
| Exceptions | Extend nearest framework exception |
| Controllers | Extend `BaseRestController`; suffix `Controller` |
| Domain services | Extend `AbstractDomainService`; suffix `Service` |
| SOAP endpoints | Extend `BaseSoapEndpoint`; suffix `Endpoint` |

## Spring Rules

1. Constructor injection only — no `@Autowired` on fields
2. Prefer `@Configuration` + `@Bean` over component scanning in framework modules
3. All beans overridable via `@ConditionalOnMissingBean`
4. No `@ComponentScan` in framework auto-configurations
5. Use `@ConfigurationProperties` over `@Value` for framework settings
6. Transaction boundaries in domain layer, not controllers

## Error Handling

```java
// DO: domain throws typed exceptions
throw new DomainException(OrderErrorCode.NOT_FOUND, orderId);

// DO: return ServiceResult for expected failures
return ServiceResult.failure(OrderErrorCode.INSUFFICIENT_STOCK);

// DON'T: throw generic RuntimeException
// DON'T: return null for errors
```

## Logging

```java
// DO: parameterized logging
log.info("Order created: orderId={}", orderId);

// DON'T: string concatenation
log.info("Order created: " + orderId);

// DON'T: log PII without masker
```

## Testing Standards

| Layer | Test Type | Framework |
|---|---|---|
| Unit | Pure logic | JUnit 5 |
| Auto-config | Context slice | `@ApplicationModuleTest` (Boot 4) |
| REST | Web slice | `@WebMvcTest` + MockMvc |
| SOAP | WS slice | `@WebServiceClientTest` |
| Integration | Full context | `@SpringBootTest` |

Minimum coverage (framework modules): **80% line coverage**

## Native / AOT

- No runtime reflection in framework public APIs
- Register reflection hints in `META-INF/spring/aot/`
- Avoid CGLIB-proxied beans where interface proxy suffices
- No dynamic class loading

## Javadoc

Required for:

- All public API classes and methods
- All SPI interfaces
- All `@ConfigurationProperties` fields

## Prohibited

- `System.out.println` in production code
- Catching `Exception` without re-throw or mapping
- Cyclic module dependencies
- Hardcoded dependency versions in module POMs
- `spring.factories` (use `AutoConfiguration.imports` — Boot 3+)

## PR Requirements

- [ ] Checkstyle passes
- [ ] Unit tests added/updated
- [ ] Javadoc on new public API
- [ ] ADR if architectural change
- [ ] CHANGELOG entry
