# Module: common.build.tools

## Responsibilities

- Centralize Maven **pluginManagement** (compiler, surefire, failsafe, flatten, enforcer, native-image)
- Define reusable Maven **profiles**: `native`, `aot`, `ci`, `coverage`
- Enforce Java 25 `--release` compilation
- Configure GraalVM native-image plugin coordinates
- Host Checkstyle / SpotBugs / OWASP dependency-check plugin versions (optional gates)

## Why This Module Exists

Build logic duplicated across hundreds of `pom.xml` files becomes unmaintainable. Plugin version drift breaks reproducible builds. This module ensures every service compiles, tests, and builds native images identically.

## Package Structure

No Java packages.

```
common.build.tools/
├── pom.xml
├── src/main/resources/
│   └── checkstyle/
│       └── enterprise-checkstyle.xml      # shared rules reference
└── STRUCTURE.md
```

## Maven Dependencies

| Dependency | Scope | Purpose |
|---|---|---|
| `common.dependencies` | `import` | Plugin version alignment |

## What It Exports

| Export | Consumer |
|---|---|
| `pluginManagement` | `common.service.parent`, root aggregator |
| Profile definitions (`native`, `aot`) | Microservices via parent |
| Enforcer rule configuration | All modules |
| `flatten-maven-plugin` CI-friendly versioning | Release pipeline |

## What It Depends On

- `common.dependencies` (import BOM for plugin versions)

## Public APIs

None. Contract is the **parent POM pluginManagement section**.

## Extension Points

- Services may add plugins but not override managed versions without platform approval
- `ci` profile hooks for org-specific SonarQube / Nexus staging

## Auto Configuration

N/A

## SPI Interfaces

N/A

## Design Patterns

| Pattern | Application |
|---|---|
| Template Method | Standard build lifecycle across all services |
| Convention over Configuration | Sensible plugin defaults |

## UML — Build Inheritance

```mermaid
classDiagram
    class CommonBuildTools {
        +pluginManagement
        +profiles: native, aot, ci
        +enforcerRules
    }
    class CommonServiceParent {
        +inherits plugins
    }
    class Microservice {
        +mvn package -Pnative
    }
    CommonBuildTools <|-- CommonServiceParent
    CommonServiceParent <|-- Microservice
```

## Native Profile Sequence

```mermaid
sequenceDiagram
    participant POM as common.build.tools
    participant AOT as spring-boot-maven-plugin
    participant GRAAL as native-maven-plugin

    POM->>AOT: process-aot (profile native)
    AOT->>GRAAL: compile native-image
```

## Complete Folder Structure

```
common.build.tools/
├── pom.xml
├── src/main/resources/
│   └── checkstyle/
│       └── enterprise-checkstyle.xml
└── STRUCTURE.md
```

## Key Plugin Management (Planned)

| Plugin | Purpose |
|---|---|
| `maven-compiler-plugin` | `--release 25`, `-parameters` |
| `maven-enforcer-plugin` | Java version, convergence, ban cycles |
| `flatten-maven-plugin` | `${revision}` resolution |
| `spring-boot-maven-plugin` | repackage, AOT |
| `native-maven-plugin` | GraalVM native compile |
| `maven-surefire-plugin` | unit tests |
| `maven-failsafe-plugin` | integration tests |
