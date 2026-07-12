# common.all

Convenience aggregator — one dependency imports `common.core` + `common.core.service` and all auto-configurations.

## Usage

```xml
<dependency>
    <groupId>com.enterprise.framework</groupId>
    <artifactId>common.all</artifactId>
</dependency>
```

## Auto-Configuration

Imports:

- `CommonCoreAutoConfiguration`
- `CommonCoreServiceAutoConfiguration`
- `FrameworkAllAutoConfiguration`

Registered via `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`.

## When to Use

| Scenario | Dependency |
|---|---|
| Full framework (recommended for new services) | `common.all` |
| Headless worker (no web) | `common.core` only |
| Custom transport selection | `common.core` + `common.core.service` |
