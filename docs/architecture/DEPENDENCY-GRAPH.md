# Dependency Graph

## Module Dependency Table

| Module | Depends On | Must NOT Depend On |
|---|---|---|
| `common.dependencies` | — (external BOMs only) | Any internal module |
| `common.build.tools` | `common.dependencies` | Runtime modules |
| `common.core` | `common.dependencies` | logging, service, rest, soap |
| `common.logging` | `common.core`, `common.dependencies` | service, rest, soap |
| `common.core.service` | `common.logging`, `common.core` | rest, soap |
| `common.rest.service` | `common.core.service`, `common.logging`, `common.core` | soap |
| `common.soap.service` | `common.core.service`, `common.logging`, `common.core` | rest |
| `common.all` | all runtime modules + `common.dependencies` | — (aggregator only) |
| `common.service.parent` | `common.dependencies`, `common.build.tools` | runtime modules (compile) |

## Detailed Maven Dependency Graph

```mermaid
graph LR
    CD[common.dependencies]

    CBT[common.build.tools] --> CD
    CSP[common.service.parent] --> CD
    CSP --> CBT

    CC[common.core] --> CD

    CL[common.logging] --> CC
    CL --> CD

    CCS[common.core.service] --> CL
    CCS --> CC

    CRS[common.rest.service] --> CCS
    CRS --> CL
    CRS --> CC

    CSS[common.soap.service] --> CCS
    CSS --> CL
    CSS --> CC

    CA[common.all] --> CRS
    CA --> CSS
    CA --> CCS
    CA --> CL
    CA --> CC
    CA --> CD
```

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
| `springdoc-openapi` | `common.rest.service` | REST only |
| `jackson-*` | via Spring Boot BOM | `common.rest.service` |
| `jakarta.xml.bind-api` | `common.dependencies` | `common.soap.service` |
| `micrometer-*` | via Spring Boot BOM | `common.logging`, transport |

## Consumer Dependency Profiles

### Minimal Worker

```
common.service.parent
└── common.core.service
    └── common.logging
        └── common.core
```

### REST API

```
common.service.parent
└── common.rest.service
    └── common.core.service
        └── common.logging
            └── common.core
```

### SOAP Integration

```
common.service.parent
└── common.soap.service
    └── common.core.service
        └── common.logging
            └── common.core
```

### Full Stack (discouraged default)

```
common.service.parent
└── common.all
```

## Enforcer Rules (via `common.build.tools`)

```xml
<!-- Conceptual — implemented in common.build.tools -->
<banCircularDependencies/>
<dependencyConvergence/>
<bannedDependencies>
  <!-- Services cannot depend on common.all AND individual modules -->
</bannedDependencies>
```

## Version Flow

```mermaid
sequenceDiagram
    participant SB as Spring Boot BOM
    participant CD as common.dependencies
    participant MOD as Runtime Module
    participant MS as Microservice

    SB->>CD: import scope (version alignment)
    CD->>MOD: internal BOM entry (no version in child POMs)
    MOD->>MS: transitive + direct starter dep
    MS->>MS: inherits common.service.parent
```

## Anti-Patterns Prevented

| Anti-Pattern | Prevention |
|---|---|
| REST ↔ SOAP cycle | Separate transport modules, shared core.service only |
| Logging pulls WebMVC | `common.logging` has no servlet dependency |
| Version drift across services | Single BOM, enforcer convergence |
| Domain depends on HTTP | `ServiceResult` bridge in core.service |
| Fat JAR bloat | No `common.all` unless explicitly chosen |
