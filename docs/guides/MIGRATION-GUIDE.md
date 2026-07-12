# Migration Guide — Enterprise Base Framework v1.0.0

This guide helps teams adopt or migrate to **Enterprise Base Framework v1.0.0** (GA release, 2026-07-11).

**Baseline:** Java 25, Spring Boot 4.0.6, Maven 3.9.9+  
**GroupId:** `com.enterprise.framework`

---

## Who Should Read This Guide

| Audience | Scenario |
|---|---|
| Greenfield teams | Creating a new microservice on the framework |
| Existing Spring Boot services | Adopting framework conventions incrementally |
| Platform team | Rolling out v1.0.0 org-wide |

v1.0.0 is the initial GA release — there are no breaking changes from a prior framework version. This guide covers adoption from standalone Spring Boot services and establishes the migration patterns for future framework upgrades.

---

## Migration Paths Overview

```mermaid
flowchart TD
    A{Starting Point} --> B[Greenfield Service]
    A --> C[Existing Spring Boot Service]
    A --> D[Framework Minor Upgrade 1.0 → 1.1]

    B --> B1[Set common.service.parent]
    B1 --> B2[Add transport module]
    B2 --> B3[Implement domain layer]
    B3 --> B4[Configure framework.* properties]

    C --> C1[Phase 1: Build alignment]
    C1 --> C2[Phase 2: Logging adoption]
    C2 --> C3[Phase 3: API standardization]
    C3 --> C4[Phase 4: Domain extraction]

    D --> D1[Read CHANGELOG]
    D1 --> D2[Bump parent version]
    D2 --> D3[Run test suite]
```

---

## Path 1 — Greenfield Service (New)

For brand-new microservices, follow the complete setup in one pass.

### Step 1: Create project with framework parent

```xml
<parent>
    <groupId>com.enterprise.framework</groupId>
    <artifactId>common.service.parent</artifactId>
    <version>1.0.0</version>
</parent>
```

### Step 2: Choose exactly one transport module

| Service Type | Dependency |
|---|---|
| REST API | `common.rest.service` |
| SOAP provider/consumer | `common.soap.service` |
| Headless worker | `common.core.service` |
| Provider integration | `common.core.service` (+ web if exposing HTTP) |

### Step 3: Implement using framework base classes

| Layer | Base Class / Annotation |
|---|---|
| REST controller | `BaseRestController` + `@BaseRestEndpoint` |
| SOAP endpoint | `@Endpoint` (Spring-WS) |
| Domain service | `@BaseService`, optionally `AbstractDomainService` |
| Provider client | `@BaseProviderService` |

### Step 4: Configure framework properties

Use only `framework.*`, `logging.framework.*`, and `soap.framework.*` namespaces:

```yaml
spring:
  application:
    name: my-service

logging:
  framework:
    service-name: my-service

framework:
  rest:
    virtual-threads-enabled: true
```

### Step 5: Validate

```bash
mvn clean verify
mvn dependency:tree    # No convergence warnings
mvn enforcer:enforce   # Passes all rules
```

**Detailed guides:**

- [HOW-TO-REST-SERVICE.md](HOW-TO-REST-SERVICE.md)
- [HOW-TO-SOAP-SERVICE.md](HOW-TO-SOAP-SERVICE.md)
- [HOW-TO-PROVIDER-INTEGRATION.md](HOW-TO-PROVIDER-INTEGRATION.md)

---

## Path 2 — Existing Spring Boot Service Adoption

Migrate incrementally in four phases. Each phase is independently deployable.

### Phase 1 — Build Alignment (Non-Breaking)

**Goal:** Align build tooling without changing runtime behavior.

1. Change Maven parent to `common.service.parent:1.0.0`
2. Remove explicit versions from all dependencies managed by the BOM
3. Run dependency analysis:

```bash
mvn dependency:tree -Dverbose
mvn enforcer:enforce
```

4. Resolve any convergence warnings before proceeding
5. Deploy to staging — **no behavior change expected**

**Before:**

```xml
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>3.2.0</version>
</parent>

<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
        <version>3.2.0</version>
    </dependency>
</dependencies>
```

**After:**

```xml
<parent>
    <groupId>com.enterprise.framework</groupId>
    <artifactId>common.service.parent</artifactId>
    <version>1.0.0</version>
</parent>

<dependencies>
    <dependency>
        <groupId>com.enterprise.framework</groupId>
        <artifactId>common.rest.service</artifactId>
    </dependency>
</dependencies>
```

**Validation:** Application starts, all existing tests pass, no dependency conflicts.

### Phase 2 — Logging Adoption

**Goal:** Standardize structured logging and correlation.

1. Add `common.logging` (or inherit via transport module)
2. Remove custom `logback-spring.xml` unless overriding framework defaults
3. Configure:

```yaml
logging:
  framework:
    service-name: ${spring.application.name}
    json-logging-enabled: true
    correlation-header: X-Correlation-Id
```

4. Verify correlation ID appears in JSON log output
5. Map existing MDC keys to `CorrelationIdContributor` SPI if needed

**Validation checklist:**

- [ ] Logs output as structured JSON
- [ ] `correlationId` field present in every log line
- [ ] Sensitive fields masked (password, SSN, card numbers)
- [ ] No duplicate appenders or conflicting logback config

### Phase 3 — API Standardization (REST Services)

**Goal:** Adopt framework REST conventions.

1. Add `common.rest.service` dependency
2. Migrate controllers one at a time to extend `BaseRestController`
3. Adopt `ApiResponse<T>` / `ApiErrorResponse` envelopes
4. Remove custom `@ControllerAdvice` — use framework `GlobalRestExceptionHandler`
5. Enable OpenAPI via framework auto-config (remove manual Swagger setup)
6. Add `@BaseRestEndpoint` to controllers

**Migration example — controller response:**

Before:
```java
@GetMapping("/{id}")
public Order get(@PathVariable Long id) {
    return orderService.findById(id);
}
```

After:
```java
@GetMapping("/{id}")
public ResponseEntity<ApiResponse<Order>> get(@PathVariable Long id) {
    return ok(orderService.findById(id));
}
```

**Validation checklist:**

- [ ] All endpoints return `ApiResponse` envelope
- [ ] Error responses match `ApiErrorResponse` schema
- [ ] OpenAPI spec generates at `/v3/api-docs`
- [ ] Swagger UI accessible at `/swagger-ui.html`
- [ ] Correlation ID in response `meta` block

### Phase 4 — Domain Layer Extraction

**Goal:** Separate business logic from transport.

1. Move business logic to `@Service` classes with `@BaseService`
2. Return `ServiceResult<T>` from domain methods
3. Controllers become thin — delegate and map results only
4. External calls move to `@BaseProviderService` client classes
5. Throw `BusinessException` / `ValidationException` instead of generic exceptions

**Validation checklist:**

- [ ] No business logic in controllers or endpoints
- [ ] Transaction boundaries in service layer
- [ ] Provider clients isolated in `.client` package
- [ ] ArchUnit tests pass (if configured)

---

## Path 3 — Framework Version Upgrade (1.0 → 1.1+)

For future minor/patch upgrades within the 1.x line:

1. Read `CHANGELOG.md` and release notes for the target version
2. Bump parent version in service POM:

```xml
<version>1.1.0</version>  <!-- was 1.0.0 -->
```

3. Run full test suite including contract tests
4. Check CI for deprecation warnings
5. Deploy: staging → canary → production

**Rollback:** Revert parent version only — no code changes needed for patch regressions.

---

## Path 4 — Framework Major Upgrade (1.x → 2.x)

Major upgrades require coordinated planning:

1. Platform publishes migration guide 30 days before GA
2. Services upgrade parent in a feature branch
3. Address breaking SPI/API changes per module
4. Parallel run in staging with production traffic replay
5. Rollback = revert parent version

---

## Spring Boot Upgrade (Handled by Platform)

Spring Boot upgrades are centralized in `common.dependencies`. Service teams:

1. Bump `common.service.parent` to the framework release that includes the new Boot version
2. Run tests — **no POM dependency version edits required**
3. Review framework release notes for behavior changes

See [UPGRADE-GUIDE-SPRING-BOOT.md](UPGRADE-GUIDE-SPRING-BOOT.md).

---

## Module Selection During Migration

| Current State | Target Module | Notes |
|---|---|---|
| Spring MVC REST service | `common.rest.service` | Replaces manual error handling, OpenAPI |
| Spring-WS SOAP service | `common.soap.service` | JAXB auto-config, fault mapping |
| Scheduled/batch worker | `common.core.service` | No transport dependency |
| REST + SOAP (legacy) | `common.rest.service` + `common.soap.service` | Requires ADR approval |
| Monolithic starter usage | `common.all` | Discouraged — prefer specific modules |

---

## Configuration Migration

### Property namespace mapping

| Legacy Property | Framework Property |
|---|---|
| Custom correlation header config | `logging.framework.correlation-header` |
| Custom JSON logging setup | `logging.framework.json-logging-enabled` |
| Manual virtual thread config | `framework.rest.virtual-threads-enabled` |
| Custom OpenAPI title/version | `framework.rest.openapi.title` / `.version` |
| Custom WSDL path | `soap.framework.wsdl.location` |

### Feature flags for gradual adoption

```yaml
framework:
  rest:
    virtual-threads-enabled: false    # disable if pinning detected
  logging:
    json-logging-enabled: true
```

---

## Rollback Strategy

| Scenario | Action |
|---|---|
| Framework patch regression | Revert parent to previous patch version |
| Spring Boot upgrade issue | Platform releases hotfix framework patch |
| Native build failure | Disable `-Pnative` profile; continue on JVM |
| Logging format issues | Set `logging.framework.json-logging-enabled: false` temporarily |
| Virtual thread pinning | Set `framework.rest.virtual-threads-enabled: false` |

---

## Per-Service Validation Checklist

Complete this checklist for every service migration:

- [ ] Parent POM set to `common.service.parent:1.0.0`
- [ ] Correct transport module selected (not `common.all` unless justified)
- [ ] `mvn enforcer:enforce` passes
- [ ] `mvn dependency:tree` shows no convergence warnings
- [ ] No duplicate logging configuration
- [ ] Correlation ID in logs and response headers
- [ ] OpenAPI spec generates (REST services)
- [ ] WSDL accessible (SOAP services)
- [ ] Unit and integration tests pass
- [ ] Contract tests pass (if applicable)
- [ ] Load test baseline within 5% of pre-migration (virtual threads)
- [ ] Native build passes (if applicable)
- [ ] Security scan clean (OWASP dependency check)
- [ ] SBOM generated (`mvn -Psbom package`)

---

## Communication Timeline

| Event | Channel | Lead Time |
|---|---|---|
| RC available | Slack #platform + email | 2 weeks before GA |
| Breaking change | ADR + migration guide | 1 sprint minimum |
| GA release | Nexus + release notes | — |
| Deprecation notice | Javadoc + changelog | 2 minor versions |

---

## Data and Schema Migrations

Database migrations (Flyway, Liquibase) are **out of scope** for the framework. Service teams own schema evolution independently of framework adoption.

---

## Sample Services

Study the reference implementations in `samples/`:

| Sample | Demonstrates |
|---|---|
| `sample-rest-crud-service` | REST CRUD with JPA, `BaseRestController`, `ServiceResult` |
| `sample-soap-service` | SOAP endpoint, WSDL, JAXB |
| `sample-provider-integration-service` | Outbound provider client, WireMock tests |

Build all samples:

```bash
mvn -pl samples -am clean verify
```

---

## Getting Help

- Platform team: Slack `#platform-support`
- Architecture questions: review ADRs in `docs/adr/`
- Bug reports: enterprise JIRA project `FRAMEWORK`
- [FAQ.md](FAQ.md) — common questions
- [TROUBLESHOOTING.md](TROUBLESHOOTING.md) — runtime issues
