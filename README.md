# Enterprise Base Framework

A reusable, modular Spring Boot foundation for every microservice in the organization. Designed for long-term maintainability with minimal effort when upgrading Java or Spring Boot.

## Technology Baseline

| Technology | Version |
|---|---|
| Java | 25 |
| Spring Boot | 4.0.6 |
| Spring Framework | 7.x |
| Spring Security | 7.x |
| Jakarta EE | 11 |
| OpenAPI | 3.1 |
| Build | Maven |
| Concurrency | Virtual Threads |
| Native | GraalVM / Spring AOT |

## Philosophy

- **Highly modular** — compose only what each service needs
- **Low coupling, high cohesion** — strict acyclic module graph
- **Convention over configuration** — sensible defaults, override when required
- **Auto-configuration first** — Spring Boot 4 conditional beans
- **Backward compatible** — semantic versioning with deprecation cycles
- **Production ready** — observability, security hooks, native-image profiles
- **Enterprise grade** — SPI extension model, ADR-driven evolution

## Maven Multi-Module Layout

```
enterprise-base-framework/                 (root aggregator)
├── common.dependencies/                   BOM — dependency version alignment
├── common.build.tools/                    Build plugin & profile management
├── common.core/                           Foundation types, SPI, utilities
├── common.logging/                          Structured logging & correlation
├── common.core.service/                   Business logic service layer
├── common.rest.service/                   REST / OpenAPI transport layer
├── common.soap.service/                   SOAP / JAXB transport layer
├── common.all/                            Convenience aggregator starter
└── common.service.parent/                 Parent POM for microservices
```

## Module Dependency Graph

```mermaid
graph TD
    subgraph build["Build Layer"]
        CD[common.dependencies]
        CBT[common.build.tools]
        CSP[common.service.parent]
    end

    subgraph runtime["Runtime Layer"]
        CC[common.core]
        CL[common.logging]
        CCS[common.core.service]
        CRS[common.rest.service]
        CSS[common.soap.service]
        CA[common.all]
    end

    CBT --> CD
    CSP --> CD
    CSP --> CBT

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

    CA --> CC
    CA --> CL
    CA --> CCS
    CA --> CRS
    CA --> CSS
    CA --> CD
```

**Rule:** No cyclic dependencies. Transport modules (`rest`, `soap`) never depend on each other.

## Quick Start for Service Teams

### REST Microservice

```xml
<parent>
    <groupId>com.enterprise.framework</groupId>
    <artifactId>common.service.parent</artifactId>
    <version>${enterprise.framework.version}</version>
</parent>

<dependencies>
    <dependency>
        <groupId>com.enterprise.framework</groupId>
        <artifactId>common.rest.service</artifactId>
    </dependency>
</dependencies>
```

### SOAP Integration Service

```xml
<dependencies>
    <dependency>
        <groupId>com.enterprise.framework</groupId>
        <artifactId>common.soap.service</artifactId>
    </dependency>
</dependencies>
```

### Headless Business Logic Service

```xml
<dependencies>
    <dependency>
        <groupId>com.enterprise.framework</groupId>
        <artifactId>common.core.service</artifactId>
    </dependency>
</dependencies>
```

## Service Archetypes Supported

| Archetype | Modules | Use Case |
|---|---|---|
| REST API | `common.rest.service` | HTTP/JSON APIs, OpenAPI 3.1 |
| SOAP Provider/Consumer | `common.soap.service` | JAXB, WSDL, legacy integration |
| Business Logic | `common.core.service` | Domain services, schedulers, consumers |
| Provider Integration | `common.core.service` + transport | External system adapters |

## Documentation Index

| Document | Location |
|---|---|
| Architecture Overview | [docs/architecture/OVERVIEW.md](docs/architecture/OVERVIEW.md) |
| Dependency Graph | [docs/architecture/DEPENDENCY-GRAPH.md](docs/architecture/DEPENDENCY-GRAPH.md) |
| Sequence Diagrams | [docs/architecture/SEQUENCE-DIAGRAMS.md](docs/architecture/SEQUENCE-DIAGRAMS.md) |
| Module Specifications | [docs/architecture/modules/](docs/architecture/modules/) |
| Architecture Decision Records | [docs/adr/](docs/adr/) |
| Versioning Strategy | [docs/versioning-strategy.md](docs/versioning-strategy.md) |
| Compatibility Matrix | [docs/compatibility-matrix.md](docs/compatibility-matrix.md) |
| Migration Strategy | [docs/migration-strategy.md](docs/migration-strategy.md) |
| Future Upgrade Strategy | [docs/future-upgrade-strategy.md](docs/future-upgrade-strategy.md) |
| Coding Standards | [docs/coding-standards.md](docs/coding-standards.md) |
| Naming Standards | [docs/naming-standards.md](docs/naming-standards.md) |
| Release Process | [docs/release-process.md](docs/release-process.md) |

## Group & Artifact Coordinates

| Property | Value |
|---|---|
| `groupId` | `com.enterprise.framework` |
| Root `artifactId` | `enterprise-base-framework` |
| Version property | `${revision}` (flatten-maven-plugin) |
| Java package root | `com.enterprise.framework` |

## Governance

- All structural changes require an ADR in `docs/adr/`
- Breaking changes require a major version bump and migration guide
- Spring Boot upgrades are centralized in `common.dependencies` only
- Module boundaries are enforced by Maven Enforcer (`banCircularDependencies`, `dependencyConvergence`)

## Status

**Phase:** Core runtime modules implemented (`common.core`, `common.core.service`, `common.all`).

```bash
mvn clean install -DskipTests          # Build framework
mvn clean test -pl common.core,common.core.service,common.all -am  # Run tests (Java 25 required)
```

Runtime modules delivered:
- `common.core` — exceptions, unified error model, validation annotations, ScopedValue context
- `common.core.service` — REST/SOAP handlers, validators, aspect, clients, versioning
- `common.all` — one-line aggregator starter

Transport-specific modules (`common.rest.service`, `common.soap.service`) — architecture complete, implementation pending.
