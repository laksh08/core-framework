# common.core

Foundation module: exceptions, unified error model, validation annotations, request context, and core auto-configuration.

## Unified Error Response

```json
{
  "returnStatus": {
    "returnCode": "F",
    "errorCode": "SA-400",
    "errorMessage": "Validation failed",
    "errorCategory": "VALIDATION",
    "errorDetails": ["name: required"]
  }
}
```

| `returnCode` | Meaning |
|---|---|
| `P` | Pass / success |
| `F` | Fail |

## Exceptions

| Class | Category | Default Code |
|---|---|---|
| `BusinessException` | BUSINESS | SA-422 |
| `TechnicalException` | TECHNICAL | SA-500 |
| `ValidationException` | VALIDATION | SA-400 |
| `AuthenticationException` | AUTHENTICATION | SA-401 |
| `AuthorizationException` | AUTHORIZATION | SA-403 |
| `ProviderException` | PROVIDER | SA-502 |
| `SoapFaultException` | SOAP_FAULT | SA-500 |

## Validation Annotations

- `@NoScript` — blocks script injection patterns
- `@NoSqlInjection` — blocks SQL injection patterns
- `@NoHtml` — blocks HTML tags
- `@AllowedValues({"A","B"})` — whitelist values

## Request Context (ScopedValue)

```java
RequestContext.runWith(context, () -> {
    String version = RequestContext.current().orElseThrow().apiVersion();
});
```

## Configuration

```yaml
framework:
  core:
    default-api-version: v1
    virtual-threads-enabled: true
```

## Dependency

```xml
<dependency>
    <groupId>com.enterprise.framework</groupId>
    <artifactId>common.core</artifactId>
</dependency>
```

## Testing

```bash
./mvnw -pl common.core test
```

| Test | Purpose |
|---|---|
| `FrameworkArchitectureTest` | ArchUnit module rules |
| `FrameworkExceptionsTest` | Exception hierarchy |
| `ValidationAnnotationsTest` | Custom validators |
| `RequestContextTest` | ScopedValue context |
| `UnifiedErrorResponseMapperTest` | Error mapping |

## Related docs

- [Architecture overview](../docs/architecture/OVERVIEW.md)
- [Extension guide](../docs/guides/EXTENSION-GUIDE.md)
