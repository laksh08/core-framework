# Enterprise Framework Dependencies BOM

Single source of truth for all dependency and plugin versions across the organization.

## Usage

Import in any POM (automatic when inheriting `common.service.parent`):

```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>com.enterprise.framework</groupId>
            <artifactId>common.dependencies</artifactId>
            <version>${enterprise.framework.version}</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

Declare dependencies **without version**:

```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
</dependency>
```

## Managed Stacks

| Category | BOM / Property |
|---|---|
| Spring Boot | `4.0.6` (parent) |
| Spring Cloud | `2025.1.2` |
| Spring Modulith | `2.0.6` |
| Jackson | `2.19.0` |
| OpenTelemetry | `1.49.0` |
| Testcontainers | `2.0.5` |
| Springdoc OpenAPI | `3.0.3` |

See `pom.xml` properties section for the complete version catalog.

## Parent Chain

```
org.springframework.boot:spring-boot-starter-parent:4.0.6
    └── com.enterprise.framework:common.dependencies
```

## Rules

- All version changes happen in this module only
- Never override Spring Boot BOM-managed versions without an ADR
- Internal framework modules use `${enterprise.framework.version}` (= `${revision}`)
