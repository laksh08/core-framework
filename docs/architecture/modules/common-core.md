# Module: common.core

## Responsibilities

- Framework-agnostic foundation types: exceptions, results, identifiers, validation contracts
- Shared annotations (`@DomainService`, `@ProviderIntegration`)
- Base SPI interfaces (no transport knowledge)
- Utilities: `Assert`, `Strings`, clock abstraction
- Spring `@Configuration` for core beans only (no web, no logging implementation)
- AOT reflection hints for public API types

## Why This Module Exists

Every other module needs a shared vocabulary for errors, results, and extension contracts without pulling servlet, JAXB, or logging implementations. This is the **lowest runtime layer**.

## Package Structure

```
com.enterprise.framework.core
├── annotation/
│   ├── DomainService.java
│   └── ProviderIntegration.java
├── exception/
│   ├── FrameworkException.java
│   ├── DomainException.java
│   ├── ValidationException.java
│   ├── ProviderException.java
│   └── ErrorCode.java
├── model/
│   ├── ServiceResult.java
│   ├── PageRequest.java
│   ├── PageResult.java
│   └── Identifier.java
├── spi/
│   ├── ClockProvider.java
│   └── FrameworkLifecycleListener.java
├── util/
│   ├── Assert.java
│   └── Strings.java
└── config/
    ├── CommonCoreAutoConfiguration.java
    └── CoreProperties.java
```

## Maven Dependencies

| Dependency | Optional | Purpose |
|---|---|---|
| `spring-boot-starter` | No | Core Spring context |
| `spring-boot-autoconfigure` | No | Auto-configuration |
| `spring-boot-configuration-processor` | No | `CoreProperties` metadata |
| `jakarta.validation-api` | No | Validation contracts (no Hibernate impl) |
| `slf4j-api` | No | API only for lifecycle listeners |

**Explicitly excluded:** `spring-web`, `spring-webmvc`, `logback`, `jackson-databind`, `jaxb`

## What It Exports

| Export | Type |
|---|---|
| Exception hierarchy | Public API |
| `ServiceResult<T>` | Public API |
| Pagination models | Public API |
| `ClockProvider` SPI | Extension |
| `CommonCoreAutoConfiguration` | Auto-config |

## What It Depends On

- `common.dependencies` (BOM)
- Minimal Spring Boot starter (no web)

## Public APIs

```java
// Conceptual signatures — not implemented yet

ServiceResult<T>           // success | failure discriminated union
FrameworkException         // base unchecked exception + ErrorCode
DomainException            // business rule violations
ValidationException        // input validation failures
ProviderException          // external system failures
PageRequest / PageResult   // pagination contract
ErrorCode                  // enum-like error identifier interface
```

## Extension Points

| Extension | Mechanism |
|---|---|
| `ClockProvider` | `@Bean` override or SPI |
| `FrameworkLifecycleListener` | `ServiceLoader` + Spring event bridge |
| Custom `ErrorCode` implementations | Implement interface in domain modules |

## Auto Configuration

**Class:** `CommonCoreAutoConfiguration`

| Bean | Condition | Overridable |
|---|---|---|
| `ClockProvider` | always | `@ConditionalOnMissingBean` |
| `CoreProperties` | `@EnableConfigurationProperties` | properties file |

**Registration:** `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`

```
com.enterprise.framework.core.config.CommonCoreAutoConfiguration
```

## SPI Interfaces

| Interface | File |
|---|---|
| `com.enterprise.framework.core.spi.ClockProvider` | `META-INF/services/...` |
| `com.enterprise.framework.core.spi.FrameworkLifecycleListener` | `META-INF/services/...` |

## Design Patterns

| Pattern | Usage |
|---|---|
| Null Object | `SystemClockProvider` default |
| Value Object | `PageRequest`, `Identifier` |
| Template Method | `FrameworkException` message formatting |

## UML — Core Domain Model

```mermaid
classDiagram
    class FrameworkException {
        +ErrorCode errorCode
        +String message
    }
    class DomainException
    class ValidationException
    class ProviderException
    FrameworkException <|-- DomainException
    FrameworkException <|-- ValidationException
    FrameworkException <|-- ProviderException

    class ServiceResult~T~ {
        +boolean success
        +T data
        +ErrorCode error
        +static success(T)
        +static failure(ErrorCode)
    }
```

## Complete Folder Structure

```
common.core/
├── pom.xml
├── STRUCTURE.md
└── src/
    ├── main/
    │   ├── java/com/enterprise/framework/core/
    │   │   ├── annotation/
    │   │   ├── config/
    │   │   ├── exception/
    │   │   ├── model/
    │   │   ├── spi/
    │   │   └── util/
    │   └── resources/
    │       ├── META-INF/
    │       │   ├── spring/
    │       │   │   └── org.springframework.boot.autoconfigure.AutoConfiguration.imports
    │       │   └── services/
    │       └── application-framework-core.yml
    └── test/
        └── java/com/enterprise/framework/core/
```
