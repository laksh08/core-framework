# Naming Standards

## Maven Coordinates

| Element | Convention | Example |
|---|---|---|
| `groupId` | `com.enterprise.framework` | fixed |
| Root artifact | `enterprise-base-framework` | aggregator |
| Module artifact | `common.<module>` hyphenated | `common-rest-service` |
| Module directory | `common.<module>` dotted | `common.rest.service/` |
| Version | `${revision}` | `1.0.0-SNAPSHOT` |

## Module Naming

| Module | Artifact ID | Rationale |
|---|---|---|
| `common.dependencies` | `common.dependencies` | BOM — dot is Maven convention for BOMs |
| `common.build.tools` | `common.build.tools` | Build POM |
| `common.core` | `common.core` | Foundation JAR |
| `common.logging` | `common.logging` | Logging JAR |
| `common.core.service` | `common.core.service` | Service layer JAR |
| `common.rest.service` | `common.rest.service` | REST transport JAR |
| `common.soap.service` | `common.soap.service` | SOAP transport JAR |
| `common.all` | `common.all` | Aggregator JAR |
| `common.service.parent` | `common.service.parent` | Parent POM |

## Java Package Naming

```
com.enterprise.framework.<area>.<concern>

Areas:
  core        → common.core
  logging     → common.logging
  service     → common.core.service
  rest        → common.rest.service
  soap        → common.soap.service
  all         → common.all
```

## Class Naming

| Pattern | Suffix/Prefix | Example |
|---|---|---|
| Auto-configuration | `*AutoConfiguration` | `CommonRestAutoConfiguration` |
| Configuration properties | `*Properties` | `RestProperties` |
| SPI contributor | `*Contributor` | `RestExceptionHandlerContributor` |
| SPI mapper | `*Mapper` | `SoapFaultMapper` |
| SPI factory | `*Factory` | `ProviderClientFactory` |
| Base class | `Base*` or `Abstract*` | `BaseRestController`, `AbstractDomainService` |
| DTO (REST) | `*Request`, `*Response` | `CreateOrderRequest` |
| Error code | `*ErrorCode` | `OrderErrorCode` |
| Exception | `*Exception` | `DomainException` |
| Filter | `*Filter` | `CorrelationIdFilter` |
| Interceptor (SOAP) | `*Interceptor` | `CorrelationIdSoapInterceptor` |

## Configuration Property Naming

Namespace: `framework.<module>.<setting>`

```yaml
framework:
  core:
    clock: system                           # system | fixed (test)
  logging:
    structured: true
    correlation-header: X-Correlation-Id
    mask-fields: password,ssn
  service:
    resilience:
      retry:
        max-attempts: 3
  rest:
    virtual-threads: true
    api-version-header: X-Api-Version
  soap:
    wsdl:
      enabled: true
      path: /wsdl
```

**Rules:**

- Kebab-case for property keys
- Boolean: positive naming (`enabled`, not `disabled`)
- Prefix always `framework` — never `enterprise` or `common`

## Bean Naming

| Bean | Name |
|---|---|
| Virtual thread executor | `applicationTaskExecutor` (Spring convention) |
| Custom beans | camelCase class name default |
| Multiple impls | `<purpose><Type>` e.g., `orderProviderClientFactory` |

## HTTP Conventions (REST)

| Element | Convention |
|---|---|
| Base path | `/api/v{version}/<resource>` |
| Correlation header | `X-Correlation-Id` |
| API version header | `X-Api-Version` |
| Error code field | `code` (matches `ErrorCode.code()`) |
| Pagination | `page`, `size` query params; `X-Total-Count` header |

## SOAP Conventions

| Element | Convention |
|---|---|
| Endpoint suffix | `Endpoint` |
| Namespace | `http://enterprise.framework.com/soap/<service>` |
| Fault code prefix | `EFW-<MODULE>-<NNN>` |
| Correlation | WS-Addressing `MessageID` or custom SOAP header `CorrelationId` |

## Git Branch Naming

| Type | Pattern |
|---|---|
| Feature | `cursor/<description>-e618` (cloud agents) |
| Platform feature | `feature/<ticket>-<description>` |
| Release | `release/<version>` |
| Hotfix | `hotfix/<version>` |

## ADR Naming

```
docs/adr/NNNN-short-title.md

NNNN = zero-padded sequence
title = kebab-case
```

## Tag Naming (Git)

```
v<MAJOR>.<MINOR>.<PATCH>

Example: v1.0.0
```

## Microservice Naming

| Element | Convention | Example |
|---|---|---|
| Artifact ID | `<domain>-service` | `order-service` |
| Spring app name | `spring.application.name` = artifact ID | `order-service` |
| Docker image | `${docker.image.prefix}/<artifact-id>` | `enterprise/order-service` |
