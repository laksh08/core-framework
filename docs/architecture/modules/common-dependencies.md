# Module: common.dependencies

## Responsibilities

- Single source of truth for **all** dependency versions (internal modules + third-party)
- Import and re-export `spring-boot-dependencies` 4.0.6 BOM
- Define Java 25 compiler release property
- Publish as Maven BOM (`packaging: pom`) for `import` scope consumption
- Host compatibility property definitions (`jakarta.version`, `openapi.version`, etc.)

## Why This Module Exists

Without a centralized BOM, each microservice pins its own Spring Boot patch level, creating upgrade debt and security exposure. This module isolates version churn from business code — upgrading Spring Boot is a one-file change.

## Package Structure

No Java packages. Pure Maven POM artifact.

```
common.dependencies/
├── pom.xml
└── STRUCTURE.md
```

## Maven Dependencies

| Dependency | Scope | Purpose |
|---|---|---|
| `spring-boot-dependencies` | `import` | Spring ecosystem alignment |
| (optional) `spring-cloud-dependencies` | `import` | If org uses Spring Cloud — version pinned here |

No compile/runtime dependencies.

## What It Exports

| Export | Mechanism |
|---|---|
| Version properties | `${spring-boot.version}`, `${jackson.version}`, etc. |
| Internal module versions | `${enterprise.framework.version}` via `${revision}` |
| `dependencyManagement` entries | All managed coordinates |
| BOM artifact | `com.enterprise.framework:common.dependencies` |

## What It Depends On

- External: `spring-boot-dependencies` 4.0.6 (import)
- Internal: **none**

## Public APIs

None (non-code module). Public contract is the **managed dependency list** documented in `docs/compatibility-matrix.md`.

## Extension Points

- Add new managed dependency entries via PR to platform team
- Override in service POM only with ADR-approved exceptions (enforcer waiver)

## Auto Configuration

N/A

## SPI Interfaces

N/A

## Design Patterns

| Pattern | Application |
|---|---|
| BOM (Bill of Materials) | Centralized version management |
| Facade | Hides transitive version resolution from consumers |

## UML — BOM Consumption

```mermaid
classDiagram
    class CommonDependenciesBOM {
        +dependencyManagement
        +properties
        +import spring-boot-dependencies
    }
    class MicroservicePOM {
        +parent: common.service.parent
        +dependencies without version
    }
    class RuntimeModule {
        +compile deps
    }
    CommonDependenciesBOM <|-- MicroservicePOM : import
    MicroservicePOM --> RuntimeModule : declares
```

## Dependency Graph Position

```mermaid
graph TD
    SB[spring-boot-dependencies] --> CD[common.dependencies]
    CD --> ALL[all other modules]
```

## Complete Folder Structure

```
common.dependencies/
├── pom.xml                              # packaging=pom, dependencyManagement
└── STRUCTURE.md
```

## Managed Property Keys (Planned)

```xml
<java.version>25</java.version>
<spring-boot.version>4.0.6</spring-boot.version>
<jakarta-ee.version>11</jakarta-ee.version>
<openapi.version>3.1</openapi.version>
<springdoc.version><!-- aligned to SB 4 --></springdoc.version>
<jaxb.version><!-- jakarta.xml.bind --></jaxb.version>
<revision>1.0.0-SNAPSHOT</revision>
```
