# Architecture Overview

## Purpose

The Enterprise Base Framework is an internal Spring Boot foundation that standardizes how microservices are built, configured, observed, and upgraded. It is not an application — it is a **set of composable libraries and build conventions** that service teams inherit.

## Architectural Goals

1. **Upgrade isolation** — bump Spring Boot / Java in one place (`common.dependencies`)
2. **Dependency minimization** — a SOAP-only service must not pull REST/WebMVC
3. **Extension without modification** — SPI + `@ConditionalOnMissingBean` everywhere
4. **Native readiness** — AOT hints, reachability metadata, GraalVM profiles in build tools
5. **Virtual threads by default** — opt-out, not opt-in

## Layered Architecture

```mermaid
graph TB
    subgraph L0["Layer 0 — Build & BOM"]
        BOM[common.dependencies]
        BUILD[common.build.tools]
        PARENT[common.service.parent]
    end

    subgraph L1["Layer 1 — Foundation"]
        CORE[common.core]
        LOG[common.logging]
    end

    subgraph L2["Layer 2 — Domain Service"]
        SVC[common.core.service]
    end

    subgraph L3["Layer 3 — Transport Adapters"]
        REST[common.rest.service]
        SOAP[common.soap.service]
    end

    subgraph L4["Layer 4 — Convenience"]
        ALL[common.all]
    end

  subgraph APPS["Microservices"]
        MS1[REST Service]
        MS2[SOAP Service]
        MS3[Worker Service]
    end

    PARENT --> BOM
    PARENT --> BUILD
    LOG --> CORE
    SVC --> LOG
    REST --> SVC
    SOAP --> SVC
    ALL --> REST
    ALL --> SOAP
    ALL --> SVC

    MS1 --> PARENT
    MS1 --> REST
    MS2 --> PARENT
    MS2 --> SOAP
    MS3 --> PARENT
    MS3 --> SVC
```

## Cross-Cutting Concerns Matrix

| Concern | Primary Module | Mechanism |
|---|---|---|
| Version alignment | `common.dependencies` | Maven BOM `import` scope |
| Compiler / enforcer / native | `common.build.tools` | Parent pluginManagement |
| Exception taxonomy | `common.core` | `FrameworkException` hierarchy |
| Correlation / tracing IDs | `common.logging` | MDC + `CorrelationIdFilter` SPI |
| Transaction boundaries | `common.core.service` | `@Transactional` conventions |
| REST error mapping | `common.rest.service` | `@ControllerAdvice` auto-config |
| OpenAPI 3.1 | `common.rest.service` | springdoc + conventions |
| SOAP marshalling | `common.soap.service` | JAXB context auto-config |
| Security integration | `common.rest.service` / `common.soap.service` | Spring Security 7 hooks |
| Virtual threads | `common.rest.service` | `TaskExecutor` auto-config |
| Native image | `common.build.tools` | `native` Maven profile |

## Auto-Configuration Registration Model

Each runtime module ships:

```
src/main/resources/META-INF/spring/
├── org.springframework.boot.autoconfigure.AutoConfiguration.imports
└── aot/   (Spring AOT reflect/proxy hints where required)
```

Auto-configurations are:

- **Ordered** via `@AutoConfigureBefore` / `@AutoConfigureAfter`
- **Conditional** via `@ConditionalOnClass`, `@ConditionalOnProperty`, `@ConditionalOnWebApplication`
- **Overridable** via `@ConditionalOnMissingBean`

## SPI Discovery Model

Java `ServiceLoader` + Spring factory beans for:

| SPI | Module | Purpose |
|---|---|---|
| `CorrelationIdContributor` | `common.logging` | Add custom MDC keys |
| `ServiceExceptionMapper` | `common.core.service` | Map domain errors |
| `RestExceptionHandlerContributor` | `common.rest.service` | Extend HTTP error responses |
| `SoapFaultMapper` | `common.soap.service` | Map exceptions to SOAP faults |
| `ProviderClientFactory` | `common.core.service` | Register outbound integrations |

Registration file: `META-INF/services/<fully-qualified-interface-name>`

## Design Patterns Employed

| Pattern | Where | Rationale |
|---|---|---|
| BOM / Facade | `common.dependencies`, `common.all` | Centralize versions; simplify consumption |
| Template Method | `AbstractDomainService` | Consistent service lifecycle hooks |
| Strategy | Exception mappers, fault mappers | Pluggable transport-specific behavior |
| Chain of Responsibility | Filter chains, handler contributors | Ordered extensibility |
| Adapter | REST/SOAP modules over core.service | Isolate transport from domain |
| Builder | `ApiErrorResponse`, `SoapFaultDetail` | Immutable API contracts |
| Factory | `ProviderClientFactory` SPI | Decouple integration construction |
| Decorator | Logging MDC wrappers | Non-invasive observability |
| Bridge | `ServiceResult` → HTTP/SOAP | Domain stays transport-agnostic |
| Null Object | `NoOpCorrelationIdContributor` | Safe defaults |

## Physical Repository Topology

```
enterprise-base-framework/
├── pom.xml
├── README.md
├── docs/
├── common.dependencies/
├── common.build.tools/
├── common.core/
├── common.logging/
├── common.core.service/
├── common.rest.service/
├── common.soap.service/
├── common.all/
└── common.service.parent/
```

## Non-Goals (v1)

- Embedded service mesh / sidecar logic
- Database migration tooling (Flyway/Liquibase wrappers deferred)
- Multi-tenant data isolation implementation
- Custom DI container (Spring only)

## Quality Attributes

| Attribute | Tactic |
|---|---|
| Maintainability | Single-responsibility modules, ADRs |
| Testability | `*-testing` test-jar classifiers per module (future) |
| Portability | Native profile, minimal reflection |
| Observability | Structured JSON logs, correlation, Micrometer hooks |
| Security | Spring Security 7 integration points, no custom auth |
| Scalability | Virtual threads, stateless service design |
