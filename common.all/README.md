# common.all

Convenience aggregator — one dependency imports all framework modules and auto-configurations.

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
- `CommonLoggingAutoConfiguration`
- `CommonCoreServiceAutoConfiguration`
- `CommonRestAutoConfiguration`
- `CommonSoapAutoConfiguration`
- `FrameworkAllAutoConfiguration`

## When to Use

| Scenario | Dependency |
|---|---|
| Full stack (REST + SOAP + logging) | `common.all` |
| REST-only microservice | `common.rest.service` + `common.core.service` + `common.logging` |
| SOAP-only microservice | `common.soap.service` + `common.core.service` + `common.logging` |
| Headless worker | `common.core` + `common.core.service` + `common.logging` |

## Testing

```bash
./mvnw -pl common.all test
```

`FrameworkAllAutoConfigurationTest` verifies the aggregator auto-configuration loads without conflict.
