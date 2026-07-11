# Module: common.rest.service

## Responsibilities

- REST API conventions: base controller, response envelopes, pagination headers
- Global `@ControllerAdvice` exception → HTTP status mapping
- OpenAPI 3.1 auto-configuration (springdoc) with org-wide defaults
- Jackson `ObjectMapper` customization (dates, null handling, modules)
- Virtual threads `TaskExecutor` / Tomcat connector auto-config
- Spring Security 7 integration hooks (resource server, CORS conventions)
- REST-specific SPI: `RestExceptionHandlerContributor`
- AOT/native hints for Jackson serializers and controller proxies

## Why This Module Exists

HTTP/JSON services share 80% identical plumbing. This module delivers that plumbing without forcing SOAP dependencies on REST-only teams.

## Package Structure

```
com.enterprise.framework.rest
├── api/
│   ├── ApiResponse.java
│   ├── ApiErrorResponse.java
│   └── PageResponse.java
├── controller/
│   ├── BaseRestController.java
│   └── RestControllerSupport.java
├── exception/
│   ├── GlobalRestExceptionHandler.java
│   └── RestExceptionHandlerContributor.java
├── filter/
│   └── RequestLoggingFilter.java
├── openapi/
│   ├── OpenApiAutoConfiguration.java
│   └── OpenApiProperties.java
├── serialization/
│   ├── JacksonCustomizer.java
│   └── FrameworkModule.java
├── security/
│   └── RestSecurityConfigurer.java
├── threading/
│   └── VirtualThreadConfig.java
└── config/
    ├── CommonRestAutoConfiguration.java
    └── RestProperties.java
```

## Maven Dependencies

| Dependency | Optional | Purpose |
|---|---|---|
| `common.core.service` | No | Domain layer bridge |
| `common.logging` | No | Correlation filter ordering |
| `common.core` | No | `ServiceResult` mapping |
| `spring-boot-starter-web` | No | Spring MVC |
| `spring-boot-starter-validation` | No | `@Valid` support |
| `spring-boot-starter-security` | Yes | Security hooks |
| `springdoc-openapi-starter-webmvc-ui` | No | OpenAPI 3.1 |
| `jackson-datatype-jsr310` | No | Java time |

**No dependency on:** `common.soap.service`, JAXB, Spring WS

## What It Exports

| Export | Description |
|---|---|
| `ApiResponse<T>` / `ApiErrorResponse` | Standard JSON envelopes |
| `BaseRestController` | Pagination, `ServiceResult` mapping |
| `GlobalRestExceptionHandler` | HTTP error contract |
| OpenAPI grouped config | `openapi.framework.*` |
| Virtual thread executor | `applicationTaskExecutor` bean |

## What It Depends On

- `common.core.service` (transitively: logging, core)
- `common.dependencies`

## Public APIs

```java
class ApiResponse<T> {
    T data;
    Meta meta;           // correlationId, timestamp
}

class ApiErrorResponse {
    String code;
    String message;
    List<FieldError> details;
}

abstract class BaseRestController {
    protected <T> ResponseEntity<ApiResponse<T>> ok(ServiceResult<T> result);
    protected <T> ResponseEntity<PageResponse<T>> page(PageResult<T> page);
}
```

## Extension Points

| Point | Mechanism |
|---|---|
| `RestExceptionHandlerContributor` | Add handlers to advice |
| `JacksonCustomizer` | Bean implementing custom module registration |
| `RestSecurityConfigurer` | `@Bean` security filter chain customization |
| OpenAPI grouping | `OpenApiProperties.groups` |

## Auto Configuration

**Class:** `CommonRestAutoConfiguration`

| Bean | Condition |
|---|---|
| `GlobalRestExceptionHandler` | `@ConditionalOnWebApplication(SERVLET)` |
| `VirtualThreadConfig` | `@ConditionalOnProperty(framework.rest.virtual-threads=true)` default true |
| `OpenApiAutoConfiguration` | `@ConditionalOnClass(SpringDoc)` |
| `JacksonCustomizer` | `@ConditionalOnMissingBean` |
| `RequestLoggingFilter` | `@ConditionalOnProperty` |

**Order:**
```
@AutoConfigureAfter(CommonCoreServiceAutoConfiguration)
@AutoConfigureBefore(SecurityAutoConfiguration)  // if present
```

## SPI Interfaces

```
com.enterprise.framework.rest.exception.RestExceptionHandlerContributor
com.enterprise.framework.rest.serialization.JacksonCustomizer
```

## Design Patterns

| Pattern | Usage |
|---|---|
| Adapter | `ServiceResult` → `ApiResponse` |
| Chain of Responsibility | Exception handler contributors |
| Bridge | Domain exceptions decoupled from HTTP |
| Template Method | `BaseRestController` response builders |
| Strategy | Status code resolution per `ErrorCode` |

## UML — REST Layer

```mermaid
classDiagram
    class BaseRestController {
        #ok(ServiceResult)
        #page(PageResult)
    }
    class GlobalRestExceptionHandler {
        +handleDomainException()
        +handleValidationException()
    }
    class RestExceptionHandlerContributor {
        <<interface>>
        +contribute(handler)
    }
    class ApiResponse~T~ {
        +T data
        +Meta meta
    }
    BaseRestController --> ApiResponse
    GlobalRestExceptionHandler --> RestExceptionHandlerContributor
    GlobalRestExceptionHandler --> ApiErrorResponse
```

## Sequence — Error Mapping

```mermaid
sequenceDiagram
    participant C as Controller
    participant S as DomainService
    participant H as GlobalRestExceptionHandler
    participant M as ServiceExceptionMapper

    C->>S: execute()
    S-->>C: DomainException
    C->>H: uncaught exception
    H->>M: map(exception)
    M-->>H: ErrorCode
    H-->>C: ResponseEntity ApiErrorResponse
```

## Complete Folder Structure

```
common.rest.service/
├── pom.xml
├── STRUCTURE.md
└── src/
    ├── main/
    │   ├── java/com/enterprise/framework/rest/
    │   │   ├── api/
    │   │   ├── config/
    │   │   ├── controller/
    │   │   ├── exception/
    │   │   ├── filter/
    │   │   ├── openapi/
    │   │   ├── security/
    │   │   ├── serialization/
    │   │   └── threading/
    │   └── resources/
    │       ├── META-INF/
    │       │   ├── spring/
    │       │   │   ├── org.springframework.boot.autoconfigure.AutoConfiguration.imports
    │       │   │   └── aot/
    │       │   └── services/
    │       └── application-framework-rest.yml
    └── test/
        └── java/com/enterprise/framework/rest/
```
