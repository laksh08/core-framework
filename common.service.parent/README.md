# Enterprise Framework Service Parent

Parent POM inherited by every organizational microservice.

## Usage

```xml
<parent>
    <groupId>com.enterprise.framework</groupId>
    <artifactId>common.service.parent</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</parent>

<artifactId>payment-service</artifactId>
```

## What You Get

- Spring Boot 4.0.6 defaults via inheritance chain
- Enterprise BOM (`common.dependencies`) dependency management
- Build plugin management (`common.build.tools`)
- Quality gates (PMD, SpotBugs, Checkstyle, JaCoCo) when `src/main/java` exists
- Build config auto-unpack (checkstyle, PMD, SpotBugs, formatter rules)
- Enforcer rules (Maven ≥ 3.9.9, Java ≥ 25)

## What You Add

Choose transport modules explicitly — no runtime dependencies are added automatically:

```xml
<dependencies>
    <!-- REST API -->
    <dependency>
        <groupId>com.enterprise.framework</groupId>
        <artifactId>common.rest.service</artifactId>
    </dependency>
</dependencies>
```

## Profiles

| Profile | Activation | Effect |
|---|---|---|
| `microservice` | `src/main/java` exists | Enables quality plugins + config unpack |
| `framework-reactor` | Building inside framework repo | Uses source-tree configs |
| `native` | Manual `-Pnative` | GraalVM native image |
| `ci` | Manual `-Pci` | Strict enforcer + duplicate finder |
| `format` | Manual `-Pformat` | Code formatter + POM sort |

## Properties

| Property | Default | Override |
|---|---|---|
| `docker.image.prefix` | `enterprise` | Per-team registry prefix |
| `spring.application.name` | `${project.artifactId}` | Service discovery name |
