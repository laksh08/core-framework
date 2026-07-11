# Architecture Diagrams — Enterprise Base Framework v1.0.0

Visual architecture reference for the Enterprise Base Framework modular design.

**GroupId:** `com.enterprise.framework`  
**Version:** 1.0.0  
**Baseline:** Java 25, Spring Boot 4.0.6

---

## System Context

The framework is not an application — it is a set of composable libraries and build conventions that service teams inherit through `common.service.parent`.

```mermaid
graph TB
    subgraph External["External Systems"]
        IDP[Identity Provider]
        PROVIDER[External Providers]
        CLIENT[API Clients]
        LEGACY[Legacy SOAP Systems]
    end

    subgraph Framework["Enterprise Base Framework v1.0.0"]
        subgraph Build["Build Layer"]
            CD[common.dependencies<br/>BOM]
            CBT[common.build.tools<br/>Plugins & Quality]
            CSP[common.service.parent<br/>Service Parent POM]
        end

        subgraph Foundation["Foundation Layer"]
            CC[common.core<br/>Exceptions, ServiceResult, SPI]
            CL[common.logging<br/>JSON Logs, Correlation, MDC]
        end

        subgraph Domain["Domain Layer"]
            CCS[common.core.service<br/>Domain Services, Providers]
        end

        subgraph Transport["Transport Layer"]
            CRS[common.rest.service<br/>REST, OpenAPI, Security]
            CSS[common.soap.service<br/>SOAP, JAXB, WSDL]
        end

        subgraph Convenience["Convenience"]
            CA[common.all<br/>Aggregator]
        end
    end

    subgraph Services["Microservices"]
        REST_MS[REST Service]
        SOAP_MS[SOAP Service]
        WORKER[Worker Service]
        PROVIDER_MS[Provider Integration]
    end

    CSP --> CD
    CSP --> CBT
    CBT --> CD

    CL --> CC
    CCS --> CL
    CCS --> CC
    CRS --> CCS
    CSS --> CCS
    CA --> CRS
    CA --> CSS

    REST_MS --> CSP
    REST_MS --> CRS
    SOAP_MS --> CSP
    SOAP_MS --> CSS
    WORKER --> CSP
    WORKER --> CCS
    PROVIDER_MS --> CSP
    PROVIDER_MS --> CCS

    CLIENT -->|HTTP/JSON| REST_MS
    CLIENT -->|HTTP/SOAP| SOAP_MS
    LEGACY -->|SOAP| SOAP_MS
    REST_MS -->|OAuth2| IDP
    PROVIDER_MS -->|HTTP/SOAP| PROVIDER
```

---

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

### Layer responsibilities

| Layer | Modules | Responsibility |
|---|---|---|
| 0 — Build | `common.dependencies`, `common.build.tools`, `common.service.parent` | Version alignment, plugins, parent POM |
| 1 — Foundation | `common.core`, `common.logging` | Types, exceptions, structured logging, correlation |
| 2 — Domain | `common.core.service` | Business logic abstractions, provider integration |
| 3 — Transport | `common.rest.service`, `common.soap.service` | HTTP/JSON and SOAP/XML adapters |
| 4 — Convenience | `common.all` | Aggregator for prototyping |

---

## Service Internal Architecture

```mermaid
graph TB
    subgraph Service["Microservice Internal Layers"]
        subgraph TransportLayer["Transport Layer"]
            CTRL[Controller / Endpoint]
        end

        subgraph DomainLayer["Domain Layer"]
            SVC[Domain Service<br/>@BaseService]
        end

        subgraph IntegrationLayer["Integration Layer"]
            CLIENT[Provider Client<br/>@BaseProviderService]
        end

        subgraph PersistenceLayer["Persistence Layer"]
            REPO[Repository]
        end
    end

    subgraph Framework["Framework Cross-Cutting"]
        LOG[CorrelationIdFilter]
        ERR[Exception Handler]
        SEC[Security]
        OBS[Structured Logging]
    end

    CTRL --> SVC
    SVC --> CLIENT
    SVC --> REPO
    CLIENT -->|Outbound| EXT[External Provider]

    LOG -.-> CTRL
    ERR -.-> CTRL
    SEC -.-> CTRL
    OBS -.-> SVC
```

---

## REST Request Flow

```mermaid
sequenceDiagram
    participant C as Client
    participant F as CorrelationIdFilter
    participant S as Spring Security
    participant CT as Controller
    participant DS as Domain Service
    participant R as Repository
    participant EH as GlobalRestExceptionHandler

    C->>F: HTTP Request + X-Correlation-Id
    F->>F: Set MDC correlationId
    F->>S: Forward request
    S->>S: Validate JWT (if enabled)
    S->>CT: Authorized request
    CT->>DS: Business operation
    DS->>R: Data access
    R-->>DS: Entity
    DS-->>CT: ServiceResult<T>
    CT-->>C: ApiResponse<T> + correlationId

    Note over DS,EH: On exception
    DS->>EH: BusinessException
    EH-->>C: ApiErrorResponse + HTTP 4xx/5xx
```

---

## SOAP Request Flow

```mermaid
sequenceDiagram
    participant C as SOAP Client
    participant DS as MessageDispatcherServlet
    participant I as CorrelationIdInterceptor
    participant EP as @Endpoint
    participant SVC as Domain Service
    participant FH as SoapFaultHandler

    C->>DS: SOAP POST /ws
    DS->>I: Intercept message
    I->>I: Set MDC correlationId
    I->>EP: Unmarshalled request
    EP->>SVC: Business operation
    SVC-->>EP: Response object
    EP-->>C: SOAP Response (marshalled)

    Note over SVC,FH: On exception
    SVC->>FH: BusinessException
    FH-->>C: SOAP Fault (client/server)
```

---

## Provider Integration Flow

```mermaid
sequenceDiagram
    participant C as Inbound Client
    participant CT as Controller
    participant DS as Domain Service
    participant PC as Provider Client
    participant EXT as External Provider

    C->>CT: API Request
    CT->>DS: enrich(customerId)
    DS->>PC: fetchScore(customerId)
    PC->>EXT: HTTP/SOAP + X-Correlation-Id
    EXT-->>PC: Provider Response
    PC-->>DS: ProviderCreditResponse
    DS-->>CT: ServiceResult<T>
    CT-->>C: API Response

    Note over PC,EXT: On provider failure
    EXT-->>PC: Timeout / 5xx
    PC->>PC: throw ProviderException
```

---

## Auto-Configuration Model

```mermaid
graph LR
    subgraph Registration["Boot 4 Registration"]
        IMPORTS["META-INF/spring/<br/>AutoConfiguration.imports"]
        AOT["META-INF/spring/aot/<br/>Reflection Hints"]
    end

    subgraph Conditions["Conditional Activation"]
        CLASS["@ConditionalOnClass"]
        PROP["@ConditionalOnProperty"]
        WEB["@ConditionalOnWebApplication"]
        MISSING["@ConditionalOnMissingBean"]
    end

    subgraph Modules["Auto-Configurations"]
        ACC[CommonCoreAutoConfiguration]
        ALC[CommonLoggingAutoConfiguration]
        ASC[CommonCoreServiceAutoConfiguration]
        ARC[CommonRestAutoConfiguration]
        AOC[OpenApiAutoConfiguration]
        ASoapC[CommonSoapAutoConfiguration]
    end

    IMPORTS --> ACC
    IMPORTS --> ALC
    IMPORTS --> ASC
    IMPORTS --> ARC
    IMPORTS --> AOC
    IMPORTS --> ASoapC

    CLASS --> ACC
    PROP --> ARC
    WEB --> ARC
    MISSING --> ASoapC
    AOT --> ARC
    AOT --> ASoapC
```

Each runtime module ships:

```
src/main/resources/META-INF/spring/
├── org.springframework.boot.autoconfigure.AutoConfiguration.imports
└── aot/   (Spring AOT reflect/proxy hints where required)
```

---

## SPI Extension Architecture

```mermaid
graph TB
    subgraph SPI["SPI Interfaces"]
        CCI[CorrelationIdContributor]
        SEM[ServiceExceptionMapper]
        REHC[RestExceptionHandlerContributor]
        SFM[SoapFaultMapper]
        PCF[ProviderClientFactory]
    end

    subgraph Discovery["Discovery Mechanism"]
        SL[ServiceLoader<br/>META-INF/services/]
        BEAN["@Bean Override<br/>@ConditionalOnMissingBean"]
    end

    subgraph Aggregation["Auto-Config Aggregation"]
        COMP[Composite Bean]
    end

  subgraph Consumers["Service / Library JARs"]
        IMPL1[Custom Implementation 1]
        IMPL2[Custom Implementation 2]
    end

    IMPL1 --> SL
    IMPL2 --> SL
    IMPL1 --> BEAN

    SL --> COMP
    BEAN --> COMP

    CCI --> COMP
    SEM --> COMP
    REHC --> COMP
    SFM --> COMP
    PCF --> COMP
```

---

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
| Resilience | `common.core.service` | Resilience4j integration points |

---

## Physical Repository Topology

```
enterprise-base-framework/
├── pom.xml                              # Root aggregator
├── README.md
├── docs/
│   ├── guides/                          # How-to and reference guides
│   ├── diagrams/                        # Architecture diagrams (this file)
│   ├── architecture/                    # Module architecture docs
│   └── adr/                             # Architecture Decision Records
├── common.dependencies/                 # BOM
├── common.build.tools/                  # Build plugins & quality gates
├── common.core/                         # Foundation types
├── common.logging/                      # Structured logging
├── common.core.service/                 # Domain service layer
├── common.rest.service/                 # REST transport
├── common.soap.service/                 # SOAP transport
├── common.all/                          # Convenience aggregator
├── common.service.parent/               # Microservice parent POM
└── samples/                             # Reference implementations
    ├── sample-rest-crud-service/
    ├── sample-soap-service/
    └── sample-provider-integration-service/
```

---

## Design Patterns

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

---

## Quality Attributes

| Attribute | Tactic |
|---|---|
| Maintainability | Single-responsibility modules, ADRs |
| Testability | Context slice tests, WireMock for providers |
| Portability | Native profile, minimal reflection |
| Observability | Structured JSON logs, correlation, Micrometer hooks |
| Security | Spring Security 7 integration points, dependency scanning |
| Scalability | Virtual threads, stateless service design |
| Upgradeability | Single BOM, parent POM one-line bump |

---

## Related Documents

- [MODULE-DEPENDENCIES.md](MODULE-DEPENDENCIES.md) — dependency graph details
- [docs/architecture/OVERVIEW.md](../architecture/OVERVIEW.md) — architecture overview
- [docs/architecture/DEPENDENCY-GRAPH.md](../architecture/DEPENDENCY-GRAPH.md) — dependency rules
- [docs/guides/BEST-PRACTICES.md](../guides/BEST-PRACTICES.md) — architectural recommendations
