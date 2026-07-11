# Module: common.core.service

## Responsibilities

- Domain / business logic service layer abstractions
- `AbstractDomainService` base with lifecycle hooks
- Provider integration client contracts (`ProviderClient`, `ProviderClientFactory`)
- Resilience integration points (retry, circuit breaker — Resilience4j via Spring Boot)
- `ServiceExceptionMapper` SPI for domain-to-error-code mapping
- Transaction convention documentation + optional `@Transactional` aspect helpers
- Domain event publishing abstraction (`DomainEventPublisher`)
- **No HTTP, no SOAP, no serialization**

## Why This Module Exists

Business logic must survive transport changes. REST today, gRPC tomorrow — domain services remain stable. Provider integration services share outbound patterns without duplicating resilience boilerplate.

## Package Structure

```
com.enterprise.framework.service
├── base/
│   ├── AbstractDomainService.java
│   └── ServiceExecutionContext.java
├── event/
│   ├── DomainEvent.java
│   ├── DomainEventPublisher.java
│   └── SpringDomainEventPublisher.java
├── integration/
│   ├── ProviderClient.java
│   ├── ProviderRequest.java
│   ├── ProviderResponse.java
│   └── ProviderClientFactory.java
├── mapper/
│   └── ServiceExceptionMapper.java
├── resilience/
│   ├── RetryPolicyConfigurer.java
│   └── CircuitBreakerConfigurer.java
└── config/
    ├── CommonCoreServiceAutoConfiguration.java
    └── ServiceProperties.java
```

## Maven Dependencies

| Dependency | Purpose |
|---|---|
| `common.logging` | MDC in service layer |
| `common.core` | `ServiceResult`, exceptions |
| `spring-boot-starter` | Context |
| `spring-tx` | Transaction abstraction |
| `resilience4j-spring-boot` | Optional resilience (conditional) |

**No dependency on:** `spring-web`, `spring-ws`, `jackson`, `jaxb`

## What It Exports

| Export | Description |
|---|---|
| `AbstractDomainService` | Base class for domain services |
| `ProviderClient` / `Factory` | Outbound integration contract |
| `DomainEventPublisher` | Event abstraction |
| `ServiceExceptionMapper` SPI | Error mapping |
| `ServiceProperties` | `service.framework.*` config |

## What It Depends On

- `common.logging` → `common.core` → `common.dependencies`

## Public APIs

```java
abstract class AbstractDomainService {
    protected <T> ServiceResult<T> execute(ServiceCallback<T> callback);
}

interface ProviderClient<RQ, RS> {
    ProviderResponse<RS> execute(ProviderRequest<RQ> request);
}

interface ProviderClientFactory {
    <RQ, RS> ProviderClient<RQ, RS> create(String providerId);
}

interface ServiceExceptionMapper {
    ErrorCode map(Throwable throwable);
}

interface DomainEventPublisher {
    void publish(DomainEvent event);
}
```

## Extension Points

| SPI / Bean | Purpose |
|---|---|
| `ProviderClientFactory` | Register provider implementations |
| `ServiceExceptionMapper` | Custom exception → `ErrorCode` |
| `RetryPolicyConfigurer` | Per-provider retry overrides |
| `DomainEventPublisher` | Replace with Kafka/Rabbit implementation |

## Auto Configuration

**Class:** `CommonCoreServiceAutoConfiguration`

| Bean | Condition |
|---|---|
| `SpringDomainEventPublisher` | `@ConditionalOnMissingBean(DomainEventPublisher)` |
| `ProviderClientFactory` | composite of SPI implementations |
| `ServiceExceptionMapper` | default + contributed mappers |
| Resilience registries | `@ConditionalOnClass(Resilience4j)` |

**Order:** `@AutoConfigureAfter(CommonLoggingAutoConfiguration)`

## SPI Interfaces

```
com.enterprise.framework.service.integration.ProviderClientFactory
com.enterprise.framework.service.mapper.ServiceExceptionMapper
```

## Design Patterns

| Pattern | Usage |
|---|---|
| Template Method | `AbstractDomainService.execute()` |
| Strategy | `ServiceExceptionMapper` implementations |
| Factory | `ProviderClientFactory` |
| Observer | `DomainEventPublisher` |
| Command | `ProviderRequest` / `ProviderResponse` |

## UML — Service Layer

```mermaid
classDiagram
    class AbstractDomainService {
        #execute(callback)
    }
    class ProviderClient~RQ,RS~ {
        <<interface>>
        +execute(request)
    }
    class ProviderClientFactory {
        <<interface>>
        +create(providerId)
    }
    class ServiceExceptionMapper {
        <<interface>>
        +map(throwable)
    }
    class DomainEventPublisher {
        <<interface>>
        +publish(event)
    }
    AbstractDomainService --> ProviderClientFactory
    AbstractDomainService --> DomainEventPublisher
```

## Service Archetypes

```mermaid
graph LR
    subgraph Business Logic
        DS[DomainService extends AbstractDomainService]
    end
    subgraph Provider Integration
        IS[IntegrationService extends AbstractDomainService]
        PC[ProviderClient]
    end
    DS --> DEP[DomainEventPublisher]
    IS --> PC
    PC --> EXT[External System]
```

## Complete Folder Structure

```
common.core.service/
├── pom.xml
├── STRUCTURE.md
└── src/
    ├── main/
    │   ├── java/com/enterprise/framework/service/
    │   │   ├── base/
    │   │   ├── config/
    │   │   ├── event/
    │   │   ├── integration/
    │   │   ├── mapper/
    │   │   └── resilience/
    │   └── resources/
    │       ├── META-INF/
    │       │   ├── spring/
    │       │   │   └── org.springframework.boot.autoconfigure.AutoConfiguration.imports
    │       │   └── services/
    │       └── application-framework-service.yml
    └── test/
        └── java/com/enterprise/framework/service/
```
