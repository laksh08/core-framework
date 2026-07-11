# Sequence Diagrams

## REST Request Lifecycle

```mermaid
sequenceDiagram
    autonumber
    participant Client
    participant Filter as CorrelationIdFilter
    participant Ctrl as RestController
    participant Svc as DomainService
    participant Prov as ProviderClient
    participant Adv as GlobalExceptionHandler

    Client->>Filter: HTTP Request
    Filter->>Filter: Generate/propagate X-Correlation-Id
    Filter->>Filter: MDC.put(correlationId)
    Filter->>Ctrl: chain.doFilter()
    Ctrl->>Svc: execute(command)
    alt success
        Svc->>Prov: call external (optional)
        Prov-->>Svc: ProviderResponse
        Svc-->>Ctrl: ServiceResult<T>
        Ctrl-->>Client: 200 + ApiResponse<T>
    else domain error
        Svc-->>Ctrl: throw DomainException
        Ctrl->>Adv: @ExceptionHandler
        Adv->>Adv: ServiceExceptionMapper.map()
        Adv-->>Client: 4xx/5xx + ApiErrorResponse
    end
    Filter->>Filter: MDC.clear()
```

## SOAP Request Lifecycle

```mermaid
sequenceDiagram
    autonumber
    participant Client
    participant Endpoint as SoapEndpoint
    participant Interceptor as SoapCorrelationInterceptor
    participant Svc as DomainService
    participant Fault as SoapFaultMapper

    Client->>Interceptor: SOAP Envelope
    Interceptor->>Interceptor: Extract WS-Addressing MessageID / custom header
    Interceptor->>Endpoint: invoke(payload)
    Endpoint->>Svc: execute(command)
    alt success
        Svc-->>Endpoint: ServiceResult<T>
        Endpoint-->>Client: SOAP Response + JAXB payload
    else failure
        Svc-->>Endpoint: throw DomainException
        Endpoint->>Fault: mapToFault(exception)
        Fault-->>Client: SOAP Fault (standardized)
    end
```

## Provider Integration (Outbound)

```mermaid
sequenceDiagram
    autonumber
    participant Svc as IntegrationService
    participant Factory as ProviderClientFactory
    participant Client as ProviderClient
    participant Ext as External System

    Svc->>Factory: createClient(providerId, config)
    Factory-->>Client: configured client
    Svc->>Client: execute(request)
    Client->>Client: apply resilience (retry/circuit breaker)
    Client->>Ext: protocol-specific call
    alt success
        Ext-->>Client: response
        Client-->>Svc: ProviderResponse
    else failure
        Ext-->>Client: error
        Client-->>Svc: throw ProviderException
    end
```

## Auto-Configuration Bootstrap

```mermaid
sequenceDiagram
    autonumber
    participant App as SpringBootApplication
    participant Boot as Spring Boot
    participant CC as CommonCoreAutoConfiguration
    participant CL as CommonLoggingAutoConfiguration
    participant CS as CommonCoreServiceAutoConfiguration
    participant TR as CommonRestAutoConfiguration

    App->>Boot: SpringApplication.run()
    Boot->>CC: load AutoConfiguration.imports
    CC->>CC: @ConditionalOnClass checks
    CC-->>Boot: core beans registered
    Boot->>CL: after CommonCoreAutoConfiguration
    CL->>CL: register MDC, correlation filter
    Boot->>CS: after CommonLoggingAutoConfiguration
    CS->>CS: register service templates, SPI mappers
    alt REST on classpath
        Boot->>TR: @ConditionalOnWebApplication(SERVLET)
        TR->>TR: register exception handler, OpenAPI, virtual threads
    end
```

## Framework Upgrade Flow (Organization)

```mermaid
sequenceDiagram
    autonumber
    participant Platform as Platform Team
    participant CD as common.dependencies
    participant FW as Framework Release
    participant Svc as Microservice Teams

    Platform->>CD: bump spring-boot.version, java.version
    Platform->>FW: run compatibility matrix CI
    FW->>FW: publish RC to Nexus
    Svc->>FW: adopt RC in staging
    Svc-->>Platform: feedback / issues
    Platform->>FW: GA release + migration notes
    Svc->>Svc: bump parent version only
```

## Native Image Build

```mermaid
sequenceDiagram
    autonumber
    participant Dev as Developer
    participant Maven as Maven (native profile)
    participant AOT as Spring AOT
    participant NI as GraalVM Native Image

    Dev->>Maven: mvn -Pnative package
    Maven->>AOT: process-aot goal
    AOT->>AOT: load META-INF/spring/aot hints
    AOT-->>Maven: generated sources
    Maven->>NI: native-image compile
    NI-->>Dev: native executable
```
