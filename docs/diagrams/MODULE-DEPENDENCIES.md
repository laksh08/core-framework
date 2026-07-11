# Module Dependencies — Enterprise Base Framework v1.0.0

Maven module dependency graph, consumption profiles, and dependency rules.

**GroupId:** `com.enterprise.framework`  
**Version:** 1.0.0

---

## Module Inventory

| Module | Artifact ID | Packaging | Purpose |
|---|---|---|---|
| `common.dependencies` | `common.dependencies` | `pom` | BOM — dependency version alignment |
| `common.build.tools` | `common.build.tools` | `pom` | Build plugin and profile management |
| `common.core` | `common.core` | `jar` | Foundation types, exceptions, SPI |
| `common.logging` | `common.logging` | `jar` | Structured logging, correlation, MDC |
| `common.core.service` | `common.core.service` | `jar` | Domain service layer, provider integration |
| `common.rest.service` | `common.rest.service` | `jar` | REST transport, OpenAPI, security |
| `common.soap.service` | `common.soap.service` | `jar` | SOAP transport, JAXB, WSDL |
| `common.all` | `common.all` | `jar` | Convenience aggregator starter |
| `common.service.parent` | `common.service.parent` | `pom` | Parent POM for microservices |

---

## Complete Dependency Graph

```mermaid
graph TB
    subgraph External["External BOMs"]
        SBP["spring-boot-starter-parent<br/>4.0.6"]
        SBB["spring-boot-dependencies<br/>4.0.6"]
    end

    subgraph Build["Build Layer"]
        CD["common.dependencies<br/>(BOM)"]
        CBT["common.build.tools<br/>(Build POM)"]
        CSP["common.service.parent<br/>(Service Parent)"]
    end

    subgraph Runtime["Runtime Layer"]
        CC["common.core"]
        CL["common.logging"]
        CCS["common.core.service"]
        CRS["common.rest.service"]
        CSS["common.soap.service"]
        CA["common.all"]
    end

    subgraph Services["Consuming Microservices"]
        MS1["REST Service"]
        MS2["SOAP Service"]
        MS3["Worker Service"]
    end

    SBP --> CD
    SBB --> CD
    CBT --> CD
    CBT --> SBP
    CSP --> CBT
    CSP --> CD

    CC --> CD
    CL --> CC
    CL --> CD
    CCS --> CL
    CCS --> CC
    CRS --> CCS
    CRS --> CL
    CRS --> CC
    CSS --> CCS
    CSS --> CL
    CSS --> CC

    CA --> CRS
    CA --> CSS
    CA --> CCS
    CA --> CL
    CA --> CC
    CA --> CD

    MS1 --> CSP
    MS1 --> CRS
    MS2 --> CSP
    MS2 --> CSS
    MS3 --> CSP
    MS3 --> CCS
```

---

## Dependency Rules Table

| Module | Depends On | Must NOT Depend On |
|---|---|---|
| `common.dependencies` | External BOMs only | Any internal module |
| `common.build.tools` | `common.dependencies` | Runtime modules |
| `common.core` | `common.dependencies` | logging, service, rest, soap |
| `common.logging` | `common.core`, `common.dependencies` | service, rest, soap |
| `common.core.service` | `common.logging`, `common.core` | rest, soap |
| `common.rest.service` | `common.core.service`, `common.logging`, `common.core` | soap |
| `common.soap.service` | `common.core.service`, `common.logging`, `common.core` | rest |
| `common.all` | All runtime modules + `common.dependencies` | — (aggregator only) |
| `common.service.parent` | `common.dependencies`, `common.build.tools` | Runtime modules (compile) |

**Golden rule:** No cyclic dependencies. Transport modules (`rest`, `soap`) never depend on each other.

---

## Simplified Runtime Graph

```mermaid
graph LR
    CD[common.dependencies]

    CC[common.core] --> CD
    CL[common.logging] --> CC
    CCS[common.core.service] --> CL
    CRS[common.rest.service] --> CCS
    CSS[common.soap.service] --> CCS

    style CD fill:#e8f4e8
    style CC fill:#e8f0ff
    style CL fill:#e8f0ff
    style CCS fill:#fff8e8
    style CRS fill:#ffe8e8
    style CSS fill:#ffe8f0
```

---

## Parent POM Inheritance Chain

```mermaid
graph TD
    SBP["spring-boot-starter-parent<br/>4.0.6"]
    CBT["common.build.tools<br/>Plugin Management"]
    CSP["common.service.parent<br/>Service Parent"]
    MS["Microservice POM<br/>(your service)"]

    SBP --> CD["common.dependencies<br/>(BOM import)"]
    SBP --> CBT
    CBT --> CSP
    CD --> CSP
    CSP --> MS

    style SBP fill:#e8f4e8
    style CSP fill:#fff8e8
    style MS fill:#ffe8e8
```

Microservices inherit:

1. `spring-boot-starter-parent` 4.0.6 (via `common.build.tools`)
2. `common.build.tools` plugin management (compiler, enforcer, checkstyle, etc.)
3. `common.dependencies` BOM import (all dependency versions)
4. `microservice` Maven profile (quality gates, Spring Boot plugin)

---

## Consumer Dependency Profiles

### REST API Service

```mermaid
graph BT
    MS[Microservice] --> CSP[common.service.parent]
    MS --> CRS[common.rest.service]
    CRS --> CCS[common.core.service]
    CRS --> CL[common.logging]
    CRS --> CC[common.core]
    CCS --> CL
    CL --> CC
```

```
common.service.parent
└── common.rest.service
    └── common.core.service
        └── common.logging
            └── common.core
                └── common.dependencies (BOM)
```

**Sample:** `samples/sample-rest-crud-service`

### SOAP Integration Service

```mermaid
graph BT
    MS[Microservice] --> CSP[common.service.parent]
    MS --> CSS[common.soap.service]
    CSS --> CCS[common.core.service]
    CSS --> CL[common.logging]
    CSS --> CC[common.core]
```

```
common.service.parent
└── common.soap.service
    └── common.core.service
        └── common.logging
            └── common.core
```

**Sample:** `samples/sample-soap-service`

### Headless Worker / Batch

```mermaid
graph BT
    MS[Microservice] --> CSP[common.service.parent]
    MS --> CCS[common.core.service]
    CCS --> CL[common.logging]
    CCS --> CC[common.core]
```

```
common.service.parent
└── common.core.service
    └── common.logging
        └── common.core
```

### Provider Integration Service

```mermaid
graph BT
    MS[Microservice] --> CSP[common.service.parent]
    MS --> CCS[common.core.service]
    MS --> WEB[spring-boot-starter-web]
    CCS --> CL[common.logging]
    CCS --> CC[common.core]
```

```
common.service.parent
└── common.core.service
    └── common.logging
        └── common.core
+ spring-boot-starter-web (if exposing HTTP)
```

**Sample:** `samples/sample-provider-integration-service`

### Full Stack (Discouraged)

```
common.service.parent
└── common.all
    ├── common.rest.service
    ├── common.soap.service
    ├── common.core.service
    ├── common.logging
    └── common.core
```

Use only for prototyping. Production services should select specific modules.

---

## External Dependency Ownership

Only `common.dependencies` pins third-party versions. Runtime modules declare dependencies **without version**.

| External Stack | Declared In | Consumed By |
|---|---|---|
| `spring-boot-dependencies` 4.0.6 | `common.dependencies` | All |
| `spring-boot-starter` | `common.core` | Foundation |
| `spring-boot-starter-logging` | `common.logging` | All runtime |
| `spring-boot-starter-web` | `common.rest.service` | REST services only |
| `spring-boot-starter-security` | `common.rest.service`, `common.soap.service` | Transport (optional) |
| `spring-boot-starter-web-services` | `common.soap.service` | SOAP services only |
| `springdoc-openapi` 3.0.3 | `common.dependencies` | `common.rest.service` |
| `jackson-bom` 3.1.2 | `common.dependencies` | `common.rest.service` |
| `jakarta.xml.bind-api` 4.0.2 | `common.dependencies` | `common.soap.service` |
| `micrometer-bom` 1.16.5 | via Spring Boot BOM | `common.logging`, transport |
| `resilience4j` | `common.dependencies` | `common.core.service` |

---

## Transitive Dependency Boundaries

```mermaid
graph LR
    subgraph REST["common.rest.service Classpath"]
        R1[spring-boot-starter-web]
        R2[springdoc-openapi]
        R3[jackson-databind]
        R4[spring-boot-starter-security]
    end

    subgraph SOAP["common.soap.service Classpath"]
        S1[spring-boot-starter-web-services]
        S2[jakarta.xml.bind-api]
        S3[jaxb-runtime]
    end

    subgraph Shared["Shared via core.service"]
        SH1[spring-boot-starter]
        SH2[spring-tx]
        SH3[resilience4j]
        SH4[slf4j + logback]
    end

    REST --> Shared
    SOAP --> Shared

    REST -.-x|NOT present| SOAP
    SOAP -.-x|NOT present| REST
```

**Key isolation:** A REST service does not pull JAXB, Spring-WS, or SOAP dependencies. A SOAP service does not pull springdoc, Jackson MVC converters, or virtual thread executor.

---

## Version Flow

```mermaid
sequenceDiagram
    participant SB as Spring Boot BOM
    participant CD as common.dependencies
    participant MOD as Runtime Module
    participant CSP as common.service.parent
    participant MS as Microservice

    SB->>CD: import scope (version alignment)
    CD->>MOD: internal BOM entry (no version in child POMs)
    CD->>CSP: BOM re-import for services
    MOD->>MS: transitive + direct starter dep
    CSP->>MS: inherits plugins, enforcer, compiler
    MS->>MS: declares only needed modules (no versions)
```

---

## Enforcer Rules

Applied via `common.build.tools` to all microservices:

| Rule | Purpose |
|---|---|
| `banCircularDependencies` | Prevent module cycles |
| `dependencyConvergence` | Single version per artifact |
| `bannedDependencies` | Block known-problematic libraries |
| Duplicate module check | Services cannot depend on `common.all` AND individual modules |

```bash
# Verify enforcer passes
mvn enforcer:enforce
```

---

## Anti-Patterns Prevented

| Anti-Pattern | Prevention |
|---|---|
| REST ↔ SOAP cycle | Separate transport modules, shared `core.service` only |
| Logging pulls WebMVC | `common.logging` has no servlet dependency |
| Version drift across services | Single BOM, enforcer convergence |
| Domain depends on HTTP | `ServiceResult` bridge in `core.service` |
| Fat JAR bloat | No `common.all` unless explicitly chosen |
| Hardcoded versions in services | BOM + enforcer |
| Service depends on build modules | `common.service.parent` has no runtime compile deps |

---

## Module Selection Decision Tree

```mermaid
graph TD
    START[New Microservice] --> Q1{Exposes HTTP JSON API?}
    Q1 -->|Yes| REST[common.rest.service]
    Q1 -->|No| Q2{Exposes SOAP API?}
    Q2 -->|Yes| SOAP[common.soap.service]
    Q2 -->|No| Q3{Calls external providers?}
    Q3 -->|Yes| CORE[common.core.service<br/>+ web if needed]
    Q3 -->|No| CORE2[common.core.service]

    REST --> LOG[common.logging<br/>recommended explicit]
    SOAP --> LOG
    CORE --> LOG
    CORE2 --> LOG

    REST --> PARENT[common.service.parent]
    SOAP --> PARENT
    CORE --> PARENT
    CORE2 --> PARENT
```

---

## Published Artifacts per Release

```
com.enterprise.framework:enterprise-base-framework:pom:1.0.0
com.enterprise.framework:common.dependencies:pom:1.0.0
com.enterprise.framework:common.build.tools:pom:1.0.0
com.enterprise.framework:common.build.tools:jar:build-config:1.0.0
com.enterprise.framework:common.core:jar:1.0.0
com.enterprise.framework:common.logging:jar:1.0.0
com.enterprise.framework:common.core.service:jar:1.0.0
com.enterprise.framework:common.rest.service:jar:1.0.0
com.enterprise.framework:common.soap.service:jar:1.0.0
com.enterprise.framework:common.all:jar:1.0.0
com.enterprise.framework:common.service.parent:pom:1.0.0
```

---

## Related Documents

- [ARCHITECTURE.md](ARCHITECTURE.md) — architecture diagrams and flows
- [docs/architecture/DEPENDENCY-GRAPH.md](../architecture/DEPENDENCY-GRAPH.md) — detailed dependency rules
- [docs/architecture/OVERVIEW.md](../architecture/OVERVIEW.md) — architecture overview
- [docs/adr/0002-modular-bom-architecture.md](../adr/0002-modular-bom-architecture.md) — BOM architecture ADR
- [docs/adr/0003-separation-of-rest-and-soap.md](../adr/0003-separation-of-rest-and-soap.md) — REST/SOAP separation ADR
- [docs/guides/BEST-PRACTICES.md](../guides/BEST-PRACTICES.md) — module selection best practices
