# Module: common.soap.service

## Responsibilities

- Spring Web Services / Spring-WS endpoint base classes
- JAXB marshalling configuration (`Jaxb2Marshaller` beans)
- SOAP fault mapping via `SoapFaultMapper` SPI
- WS-Security integration hooks (policy-driven, not mandated)
- SOAP correlation header propagation (works with `common.logging`)
- WSDL publication conventions
- Client-side `WebServiceTemplate` factory for provider consumption
- Native-image JAXB reflection configuration

## Why This Module Exists

Legacy and B2B integrations require SOAP/JAXB. Isolating this in its own module prevents JAXB, WS-Security, and XML stacks from bloating REST-only microservices.

## Package Structure

```
com.enterprise.framework.soap
├── endpoint/
│   ├── BaseSoapEndpoint.java
│   └── SoapEndpointSupport.java
├── fault/
│   ├── SoapFaultMapper.java
│   ├── StandardSoapFault.java
│   └── SoapFaultBuilder.java
├── interceptor/
│   ├── CorrelationIdSoapInterceptor.java
│   └── PayloadLoggingInterceptor.java
├── jaxb/
│   ├── JaxbContextFactory.java
│   └── JaxbConfiguration.java
├── client/
│   ├── SoapClientFactory.java
│   └── SoapClientProperties.java
├── wsdl/
│   └── WsdlPublicationConfig.java
└── config/
    ├── CommonSoapAutoConfiguration.java
    └── SoapProperties.java
```

## Maven Dependencies

| Dependency | Optional | Purpose |
|---|---|---|
| `common.core.service` | No | Domain bridge |
| `common.logging` | No | Correlation |
| `common.core` | No | Exceptions, `ServiceResult` |
| `spring-boot-starter-web-services` | No | Spring-WS |
| `jakarta.xml.bind-api` | No | JAXB API |
| `jaxb-runtime` | No | JAXB implementation |
| `spring-boot-starter-security` | Yes | WS-Security hooks |
| `spring-ws-security` | Yes | WS-Security support |

**No dependency on:** `common.rest.service`, `spring-webmvc` (beyond minimal servlet for WSDL)

## What It Exports

| Export | Description |
|---|---|
| `BaseSoapEndpoint` | `ServiceResult` → SOAP response mapping |
| `SoapFaultMapper` SPI | Exception → SOAP Fault |
| `JaxbContextFactory` | Shared JAXB contexts |
| `SoapClientFactory` | Outbound SOAP client builder |
| `soap.framework.*` properties | Endpoint path, WSDL location |

## What It Depends On

- `common.core.service` (transitively: logging, core)
- `common.dependencies`

## Public APIs

```java
abstract class BaseSoapEndpoint {
    protected <T> T executeAndMarshal(ServiceCallback<T> callback);
    protected void handleFault(DomainException ex);
}

interface SoapFaultMapper {
    StandardSoapFault map(Throwable throwable);
}

class SoapClientFactory {
    WebServiceTemplate create(String serviceId);
}
```

## Extension Points

| Point | Mechanism |
|---|---|
| `SoapFaultMapper` | SPI + `@Bean` |
| `JaxbContextFactory` | Register additional `@XmlRootElement` packages |
| WS-Security policy | `SoapSecurityConfigurer` bean |
| Interceptors | `SoapInterceptorRegistry` |

## Auto Configuration

**Class:** `CommonSoapAutoConfiguration`

| Bean | Condition |
|---|---|
| `JaxbConfiguration` | `@ConditionalOnClass(JAXBContext)` |
| `CorrelationIdSoapInterceptor` | `@ConditionalOnProperty` default on |
| `SoapFaultMapper` | composite default |
| `SoapClientFactory` | `@ConditionalOnMissingBean` |
| `WsdlPublicationConfig` | `@ConditionalOnProperty(soap.framework.wsdl.enabled)` |

**Order:** `@AutoConfigureAfter(CommonCoreServiceAutoConfiguration)`

## SPI Interfaces

```
com.enterprise.framework.soap.fault.SoapFaultMapper
com.enterprise.framework.soap.jaxb.JaxbContextFactory
```

## Design Patterns

| Pattern | Usage |
|---|---|
| Adapter | `ServiceResult` → JAXB payload |
| Builder | `SoapFaultBuilder` |
| Factory | `SoapClientFactory`, `JaxbContextFactory` |
| Interceptor | Spring-WS interceptor chain |
| Strategy | `SoapFaultMapper` implementations |

## UML — SOAP Layer

```mermaid
classDiagram
    class BaseSoapEndpoint {
        #executeAndMarshal(callback)
        #handleFault(ex)
    }
    class SoapFaultMapper {
        <<interface>>
        +map(throwable)
    }
    class StandardSoapFault {
        +String faultCode
        +String faultString
        +Object detail
    }
    class JaxbContextFactory {
        +JAXBContext create(packages)
    }
    class SoapClientFactory {
        +WebServiceTemplate create(serviceId)
    }
    BaseSoapEndpoint --> SoapFaultMapper
    SoapFaultMapper --> StandardSoapFault
```

## Sequence — SOAP Fault Path

```mermaid
sequenceDiagram
    participant EP as BaseSoapEndpoint
    participant S as DomainService
    participant FM as SoapFaultMapper
    participant C as Client

    C->>EP: SOAP Request
    EP->>S: execute(command)
    S-->>EP: ProviderException
    EP->>FM: map(exception)
    FM-->>EP: StandardSoapFault
    EP-->>C: SOAP Fault envelope
```

## Complete Folder Structure

```
common.soap.service/
├── pom.xml
├── STRUCTURE.md
└── src/
    ├── main/
    │   ├── java/com/enterprise/framework/soap/
    │   │   ├── client/
    │   │   ├── config/
    │   │   ├── endpoint/
    │   │   ├── fault/
    │   │   ├── interceptor/
    │   │   ├── jaxb/
    │   │   └── wsdl/
    │   └── resources/
    │       ├── META-INF/
    │       │   ├── spring/
    │       │   │   ├── org.springframework.boot.autoconfigure.AutoConfiguration.imports
    │       │   │   └── aot/
    │       │   ├── services/
    │       │   └── native-image/
    │       │       └── jaxb-reachability-metadata.json
    │       └── application-framework-soap.yml
    └── test/
        └── java/com/enterprise/framework/soap/
```
