# common.logging

Structured JSON logging, MDC management, correlation ID propagation, and sensitive field masking for all enterprise services.

## Features

- **JSON logging** via Logstash encoder (`logging.framework.json-logging-enabled`)
- **MDC keys**: `correlationId`, `traceId`, `spanId`, `serviceName`
- **CorrelationIdFilter** — servlet filter for HTTP requests
- **SensitiveFieldMasker** — masks account numbers, SSN, PAN, card numbers, CVV, passwords, OTP, JWT, Bearer tokens, API keys (last 4 visible)
- **Regex-based masking** — configurable patterns via `logging.framework.masking`
- **Actuator loggers security** — `/actuator/loggers` restricted to `ROLE_BASE_ADMIN`
- **External properties** — `logging.framework.*` namespace

## Usage

```xml
<dependency>
    <groupId>com.enterprise.framework</groupId>
    <artifactId>common.logging</artifactId>
</dependency>
```

## Configuration

```yaml
logging:
  framework:
    json-logging-enabled: true
    correlation-header: X-Correlation-Id
    service-name: ${spring.application.name}
    masking:
      enabled: true
      visible-suffix-length: 4
    actuator:
      restrict-loggers-endpoint: true
      loggers-admin-role: BASE_ADMIN
```

## SPI

Implement `CorrelationIdContributor` to add custom MDC keys at request start.

## Auto-Configuration

`CommonLoggingAutoConfiguration` — registered via `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`

## Testing

```bash
./mvnw -pl common.logging test
```

| Test | Purpose |
|---|---|
| `LoggingArchitectureTest` | ArchUnit package rules |
| `CorrelationIdFilterTest` | Servlet filter behavior |
| `SensitiveFieldMaskerTest` | PII masking |
| `MdcManagerTest` | MDC lifecycle |
| `CommonLoggingAutoConfigurationTest` | Auto-config wiring |

## Related docs

- [Best practices](../docs/guides/BEST-PRACTICES.md)
- [Troubleshooting](../docs/guides/TROUBLESHOOTING.md)
