# Module: common.service.parent

## Responsibilities

- **Parent POM** inherited by every organizational microservice
- Import `common.dependencies` BOM for version management
- Inherit `common.build.tools` pluginManagement
- Define default `groupId` convention, encoding, Java release
- Pre-configure Spring Boot plugin, test plugins, enforcer
- Provide empty dependency slots documented for service teams
- **Does not** add runtime dependencies — services choose starters

## Why This Module Exists

Microservices need identical build DNA without copying 200-line parent POMs. This module is the single inheritance point between Spring Boot and application code.

## Package Structure

No Java code. Maven parent POM only.

```
common.service.parent/
├── pom.xml
└── STRUCTURE.md
```

## Maven Dependencies

| Dependency | Scope | Purpose |
|---|---|---|
| `common.dependencies` | `import` | BOM |
| `common.build.tools` | `import` | Plugin management |
| `spring-boot-starter-parent` 4.0.6 | `parent` | Spring Boot defaults |

## What It Exports

| Export | Consumer |
|---|---|
| Parent POM inheritance chain | All microservices |
| `${revision}` CI-friendly version | Release pipeline |
| Default profiles (`native`, `ci`) | Build consistency |
| Property placeholders | `service.name`, `docker.image.prefix` |

## What It Depends On

- `spring-boot-starter-parent` (Maven parent)
- `common.dependencies` (import)
- `common.build.tools` (import)

**Does NOT depend on** runtime modules at compile scope.

## Public APIs

None. Contract is the **parent POM structure**.

### Inheritance Chain

```mermaid
graph TD
    SBP[spring-boot-starter-parent 4.0.6]
    CSP[common.service.parent]
    MS[microservice POM]

    SBP --> CSP
    CSP --> MS
```

## Extension Points

Services extend via:

```xml
<properties>
    <!-- service-specific overrides -->
</properties>
<dependencies>
    <!-- choose common.rest.service OR common.soap.service -->
</dependencies>
```

## Auto Configuration

N/A

## SPI Interfaces

N/A

## Design Patterns

| Pattern | Usage |
|---|---|
| Template Method | Standard POM skeleton |
| Convention over Configuration | Default plugins, profiles |

## Parent POM Responsibilities (Planned)

```xml
<!-- Conceptual structure -->
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>4.0.6</version>
</parent>

<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>com.enterprise.framework</groupId>
            <artifactId>common.dependencies</artifactId>
            <version>${revision}</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>

<build>
    <pluginManagement>
        <!-- from common.build.tools -->
    </pluginManagement>
</build>
```

## Complete Folder Structure

```
common.service.parent/
├── pom.xml
└── STRUCTURE.md
```

## Microservice POM Template

```xml
<project>
    <parent>
        <groupId>com.enterprise.framework</groupId>
        <artifactId>common.service.parent</artifactId>
        <version>1.0.0</version>
    </parent>

    <artifactId>order-service</artifactId>
    <name>Order Service</name>

    <dependencies>
        <dependency>
            <groupId>com.enterprise.framework</groupId>
            <artifactId>common.rest.service</artifactId>
        </dependency>
    </dependencies>
</project>
```
