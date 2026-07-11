# Module: common.all

## Responsibilities

- Convenience **aggregator** module for greenfield services needing full framework stack
- Re-exports all runtime module dependencies via single Maven coordinate
- Optional meta-`@Import` configuration for explicit opt-in (discouraged for production specialization)
- Documents transitive dependency tree for security audit

## Why This Module Exists

Prototypes, internal tools, and training projects benefit from one-line dependency inclusion. Production services should prefer **explicit** transport module dependencies to minimize classpath surface.

## Package Structure

```
com.enterprise.framework.all
└── config/
    ├── FrameworkAllAutoConfiguration.java   # @Import aggregate
    └── package-info.java
```

## Maven Dependencies

| Dependency | Purpose |
|---|---|
| `common.core` | Foundation |
| `common.logging` | Logging |
| `common.core.service` | Service layer |
| `common.rest.service` | REST (optional via classifier — see below) |
| `common.soap.service` | SOAP (optional via classifier) |

### Classifier Strategy (Planned)

| Artifact | Classifier | Contents |
|---|---|---|
| `common.all` | (default) | core + logging + core.service only |
| `common.all` | `rest` | + common.rest.service |
| `common.all` | `soap` | + common.soap.service |
| `common.all` | `full` | all transport modules (discouraged) |

## What It Exports

| Export | Description |
|---|---|
| Single Maven coordinate | Simplified dependency declaration |
| `FrameworkAllAutoConfiguration` | Imports submodule auto-configs |
| BOM-style re-export | Versions from `common.dependencies` |

## What It Depends On

- All runtime modules
- `common.dependencies`

## Public APIs

Minimal — re-exports submodule public APIs. No new domain APIs.

```java
// Marker import only
@Import({
    CommonCoreAutoConfiguration.class,
    CommonLoggingAutoConfiguration.class,
    CommonCoreServiceAutoConfiguration.class
    // transport configs imported via classifiers
})
class FrameworkAllAutoConfiguration {}
```

## Extension Points

None unique — delegates to submodule SPIs.

## Auto Configuration

**Class:** `FrameworkAllAutoConfiguration`

- Imports core/logging/service auto-configurations unconditionally
- Transport configs loaded only when respective classes are on classpath (classifier-controlled)

## SPI Interfaces

None — inherits from submodules.

## Design Patterns

| Pattern | Usage |
|---|---|
| Facade | Single entry coordinate |
| Module (JPMS sense) | Aggregate without new logic |

## UML

```mermaid
classDiagram
    class CommonAll {
        <<facade>>
        +re-exports modules
    }
    class CommonCore
    class CommonLogging
    class CommonCoreService
    class CommonRestService
    class CommonSoapService
    CommonAll --> CommonCore
    CommonAll --> CommonLogging
    CommonAll --> CommonCoreService
    CommonAll ..> CommonRestService : classifier rest
    CommonAll ..> CommonSoapService : classifier soap
```

## Usage Guidance

| Scenario | Recommendation |
|---|---|
| New REST microservice | Use `common.rest.service` directly |
| Prototype / hackathon | `common.all:classifier:rest` acceptable |
| SOAP integration | `common.soap.service` directly |
| Both REST + SOAP (rare) | Two modules explicitly — not `full` classifier |

## Complete Folder Structure

```
common.all/
├── pom.xml
├── STRUCTURE.md
└── src/
    ├── main/
    │   ├── java/com/enterprise/framework/all/config/
    │   └── resources/
    │       └── META-INF/spring/
    │           └── org.springframework.boot.autoconfigure.AutoConfiguration.imports
    └── test/
        └── java/com/enterprise/framework/all/
```
