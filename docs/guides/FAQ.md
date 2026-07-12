# Frequently Asked Questions — Enterprise Base Framework v1.0.0

---

## General

### What is the Enterprise Base Framework?

The Enterprise Base Framework is an internal Spring Boot foundation that standardizes how microservices are built, configured, observed, and upgraded. It is a set of composable Maven modules and build conventions — not an application itself.

### What versions does v1.0.0 use?

| Component | Version |
|---|---|
| Java | 25 |
| Spring Boot | 4.0.6 |
| Spring Framework | 7.0.7 |
| Spring Security | 7.0.5 |
| Jakarta EE | 11 |
| Maven | 3.9.9+ |

### Who maintains the framework?

The Platform Engineering team owns the framework, BOM, and release process. Service teams consume it by inheriting `common.service.parent`.

### Where are artifacts published?

```
Releases:  https://nexus.enterprise.local/repository/maven-releases/
Snapshots: https://nexus.enterprise.local/repository/maven-snapshots/
```

---

## Module Selection

### Which module should my service use?

| Service Type | Module |
|---|---|
| REST API | `common.rest.service` |
| SOAP provider or consumer | `common.soap.service` |
| Headless worker / batch | `common.core.service` |
| Outbound provider integration | `common.core.service` (+ web if exposing HTTP) |
| Prototype / spike | `common.all` (not for production) |

### Can I use both REST and SOAP in one service?

Technically yes (`common.rest.service` + `common.soap.service`), but it is discouraged. Each transport module is designed for single-transport services. If you need both, document the decision in an ADR.

### Should I use `common.all`?

No, unless prototyping. `common.all` pulls both REST and SOAP dependencies, violating the dependency minimization principle. Select the specific transport module your service needs.

### Do I need to add `common.logging` explicitly?

`common.logging` is transitive via `common.rest.service`, `common.soap.service`, and `common.core.service`. Explicit declaration is recommended for clarity but not required.

### Do I need to add `common.core` explicitly?

No. `common.core` is always transitive through other runtime modules.

---

## Getting Started

### How do I create a new REST service?

1. Set parent to `common.service.parent:1.0.0`
2. Add `common.rest.service` dependency
3. Create `@SpringBootApplication` entry point
4. Extend `BaseRestController` for API layer
5. Configure `application.yml`

See [HOW-TO-REST-SERVICE.md](HOW-TO-REST-SERVICE.md) for the complete walkthrough.

### Is there a Maven archetype?

Not in v1.0.0. Copy the POM and structure from `samples/sample-rest-crud-service` or `samples/sample-soap-service` as a starting template. An official archetype is planned for a future release.

### How do I run the sample services?

```bash
# REST sample
mvn -pl samples/sample-rest-crud-service -am spring-boot:run

# SOAP sample
mvn -pl samples/sample-soap-service -am spring-boot:run

# Provider integration sample
mvn -pl samples/sample-provider-integration-service -am spring-boot:run
```

---

## Configuration

### What configuration namespaces should I use?

| Namespace | Module | Purpose |
|---|---|---|
| `framework.rest.*` | REST transport | Virtual threads, security, OpenAPI |
| `framework.service.*` | Domain service | Resilience, provider settings |
| `framework.core.*` | Core foundation | Clock, core settings |
| `logging.framework.*` | Logging | JSON logs, correlation, masking |
| `soap.framework.*` | SOAP transport | WSDL, JAXB, SOAP logging |

Use your own prefix (e.g., `provider.credit.*`) for service-specific settings.

### How do I disable security for local development?

```yaml
framework:
  rest:
    security:
      enabled: false
```

Use `application-local.yml` with Spring profile `local`. Never disable security in staging or production.

### How do I change the correlation ID header name?

```yaml
logging:
  framework:
    correlation-header: X-Request-Id
```

### Are virtual threads enabled by default?

Yes, for REST services. `framework.rest.virtual-threads-enabled` defaults to `true`. Disable if you encounter thread pinning issues.

---

## Development

### Can I override framework beans?

Yes. Declare your own `@Bean` of the same type. The framework uses `@ConditionalOnMissingBean` on all overridable beans. See [CUSTOMIZATION-GUIDE.md](CUSTOMIZATION-GUIDE.md).

### How do I add custom error handling?

Do not create a custom `@ControllerAdvice`. Use the `RestExceptionHandlerContributor` SPI:

```java
@Bean
public RestExceptionHandlerContributor myContributor() {
    return (exception, builder) -> { /* customize */ };
}
```

See [EXTENSION-GUIDE.md](EXTENSION-GUIDE.md).

### Should domain services extend `AbstractDomainService`?

Optional but recommended for services with complex error handling. It provides consistent logging and an `execute()` wrapper. Simple services can use `@BaseService` without extending the base class.

### Can I use `@Autowired` field injection?

No. Constructor injection is required by coding standards. The build may not enforce this yet, but code review will reject field injection.

### What is `ServiceResult<T>`?

A transport-agnostic wrapper for domain operation outcomes:

```java
ServiceResult<Order> result = orderService.findById(1L);
// result.getData() → Order
// result.isSuccess() → true
```

Use for successful operations. Throw typed exceptions (`BusinessException`, `ValidationException`) for failures.

---

## Testing

### What testing frameworks are supported?

| Layer | Framework |
|---|---|
| Unit tests | JUnit 5 + Mockito |
| REST slice | `@WebMvcTest` + MockMvc |
| Integration | `@SpringBootTest` |
| Provider mocks | WireMock |
| Architecture | ArchUnit |

### How do I test provider clients without hitting live APIs?

Use WireMock, as demonstrated in `samples/sample-provider-integration-service`:

```java
@RegisterExtension
static WireMockExtension wireMock = WireMockExtension.newInstance()
        .options(wireMockConfig().dynamicPort())
        .build();
```

### What is the minimum test coverage?

80% line coverage for framework modules. 80% recommended for service domain layers.

---

## Upgrades and Migration

### How do I upgrade the framework?

Change one line in your service POM:

```xml
<version>1.1.0</version>  <!-- was 1.0.0 -->
```

Run your test suite. Do not edit individual dependency versions.

### How do I migrate an existing Spring Boot 3.x service?

Follow the phased approach in [MIGRATION-GUIDE.md](MIGRATION-GUIDE.md):

1. Build alignment (parent POM)
2. Logging adoption
3. API standardization
4. Domain layer extraction

### Who handles Spring Boot upgrades?

The platform team upgrades Spring Boot in `common.dependencies`. Service teams bump the framework parent version to get the new Boot version.

See [UPGRADE-GUIDE-SPRING-BOOT.md](UPGRADE-GUIDE-SPRING-BOOT.md).

### Are there breaking changes in v1.0.0?

No. v1.0.0 is the initial GA release.

---

## Native Image

### Does the framework support GraalVM native images?

Yes. The `native` Maven profile enables AOT processing and native compilation. REST native builds are required in CI. SOAP native builds are advisory in v1.0.0.

```bash
mvn -Pnative native:compile
```

### What are the main native image challenges?

- JAXB reflection metadata (SOAP services)
- springdoc/OpenAPI AOT processing (REST services)
- JDBC driver compatibility

The framework ships AOT hints in `META-INF/spring/aot/` for each module.

---

## Security

### Does the framework include authentication?

The framework provides Spring Security 7 integration hooks (OAuth2 resource server configuration). It does not implement a custom auth system. Configure your identity provider via `framework.rest.security.*` properties.

### How do I run security scans?

```bash
mvn -Psecurity verify          # OWASP dependency check
mvn -Psbom package             # CycloneDX SBOM generation
```

See [SECURITY-CHECKLIST.md](SECURITY-CHECKLIST.md).

---

## Operations

### How do I check service health?

```bash
curl http://localhost:8080/actuator/health
```

Actuator endpoints are exposed based on your `management.endpoints.web.exposure.include` configuration.

### How do I view OpenAPI documentation?

- OpenAPI spec: `GET /v3/api-docs`
- Swagger UI: `GET /swagger-ui/index.html`

### How do I view SOAP WSDL?

```
GET http://localhost:{port}/ws/{your-wsdl-location}
```

Configured via `soap.framework.wsdl.location`.

---

## Getting Help

| Channel | Purpose |
|---|---|
| Slack `#platform-support` | Framework questions and issues |
| Slack `#platform-releases` | Release announcements |
| JIRA `FRAMEWORK` | Bug reports and feature requests |
| [TROUBLESHOOTING.md](TROUBLESHOOTING.md) | Common issues and fixes |
| `docs/adr/` | Architectural decisions |
