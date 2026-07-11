# Module: common.logging

## Responsibilities

- Structured JSON logging defaults (Logback + Logstash encoder or Spring Boot 4 equivalent)
- Correlation ID propagation (HTTP header, SOAP header, messaging — via SPI)
- MDC management: `correlationId`, `serviceName`, `traceId` (Micrometer bridge)
- Request/response logging policy (sanitized, configurable)
- Log level externalization via `logging.framework.*` properties
- Native-image Logback reachability metadata

## Why This Module Exists

Consistent observability across thousands of services requires one logging contract. Without this module, each team reinvents MDC keys, JSON format, and PII masking rules.

## Package Structure

```
com.enterprise.framework.logging
├── correlation/
│   ├── CorrelationIdContext.java
│   ├── CorrelationIdFilter.java          # servlet filter (conditional)
│   └── CorrelationIdContributor.java     # SPI
├── config/
│   ├── CommonLoggingAutoConfiguration.java
│   └── LoggingProperties.java
├── json/
│   └── StructuredLogFields.java
├── masking/
│   ├── LogMasker.java
│   └── SensitiveFieldMasker.java
└── mdc/
    └── MdcManager.java
```

## Maven Dependencies

| Dependency | Purpose |
|---|---|
| `common.core` | Shared types, lifecycle |
| `spring-boot-starter-logging` | Logback + SLF4J |
| `micrometer-tracing-bridge` | Trace ID bridge (optional, conditional) |
| `jakarta.servlet-api` | `provided` — only for servlet filter |

**No dependency on:** `spring-webmvc` (filter uses servlet API only, loaded conditionally)

## What It Exports

| Export | Description |
|---|---|
| `MdcManager` | Programmatic MDC access |
| `CorrelationIdContext` | Read current correlation ID |
| `LoggingProperties` | Externalized config |
| `logback-spring.xml` fragment | Auto-included via Spring Boot logging config |
| `CorrelationIdContributor` SPI | Extend MDC |

## What It Depends On

- `common.core`
- `common.dependencies`

## Public APIs

```java
MdcManager.put(String key, String value)
MdcManager.clear()
CorrelationIdContext.getCurrentId()
CorrelationIdContributor.contribute(Map<String, String> mdc)
```

## Extension Points

| Point | How |
|---|---|
| `CorrelationIdContributor` | `ServiceLoader` + Spring bean collection |
| Custom `LogMasker` | `@Bean` `@ConditionalOnMissingBean` |
| Header name override | `logging.framework.correlation-header` property |

## Auto Configuration

**Class:** `CommonLoggingAutoConfiguration`

| Bean | Condition |
|---|---|
| `MdcManager` | always |
| `CorrelationIdFilter` | `@ConditionalOnWebApplication(SERVLET)` |
| `SensitiveFieldMasker` | `@ConditionalOnProperty` |
| List of `CorrelationIdContributor` | SPI scan |

**Order:** `@AutoConfigureAfter(CommonCoreAutoConfiguration)`

## SPI Interfaces

```
com.enterprise.framework.logging.correlation.CorrelationIdContributor
```

## Design Patterns

| Pattern | Usage |
|---|---|
| Chain of Responsibility | Multiple `CorrelationIdContributor` instances |
| Decorator | `LogMasker` wraps log arguments |
| Thread-local Facade | `MdcManager` over SLF4J MDC |

## UML — Correlation Flow

```mermaid
classDiagram
    class CorrelationIdFilter {
        +doFilter()
    }
    class MdcManager {
        +put(key, value)
        +clear()
    }
    class CorrelationIdContributor {
        <<interface>>
        +contribute(mdc)
    }
    class CorrelationIdContext {
        +getCurrentId()
    }
    CorrelationIdFilter --> MdcManager
    CorrelationIdFilter --> CorrelationIdContributor
    MdcManager --> CorrelationIdContext
```

## Sequence — MDC Lifecycle

```mermaid
sequenceDiagram
    participant F as CorrelationIdFilter
    participant M as MdcManager
    participant C as Contributors

    F->>M: set correlationId
    F->>C: contribute(mdc)
    C-->>M: additional keys
    Note over F: request processing
    F->>M: clear()
```

## Complete Folder Structure

```
common.logging/
├── pom.xml
├── STRUCTURE.md
└── src/
    ├── main/
    │   ├── java/com/enterprise/framework/logging/
    │   │   ├── config/
    │   │   ├── correlation/
    │   │   ├── json/
    │   │   ├── masking/
    │   │   └── mdc/
    │   └── resources/
    │       ├── META-INF/
    │       │   ├── spring/
    │       │   │   └── org.springframework.boot.autoconfigure.AutoConfiguration.imports
    │       │   ├── services/
    │       │   └── native-image/
    │       │       └── reachability-metadata.json
    │       └── logback/
    │           └── defaults.xml
    └── test/
        └── java/com/enterprise/framework/logging/
```
