# common.core.service

Service layer module: validation, exception handling, HTTP clients, serialization, API versioning, and virtual-thread support.

## Features

- **Global REST Exception Handler** — `@RestControllerAdvice` returning `UnifiedErrorResponse`
- **Global SOAP Exception Handler** — SOAP 1.1 fault envelope with embedded unified response
- **Content-Type routing** — `ContentTypeAwareExceptionResolver` selects JSON, XML, or SOAP fault
- **BaseServiceValidationAspect** — validates first method argument before `@BaseService` execution
- **HeaderInterceptor** — normalizes multi-value headers to comma-separated strings
- **MessageIntegrityVerifier** — SHA256, SHA512, HMAC-SHA256, HMAC-SHA512
- **API versioning** — `X-API-Version` header (default `v1`)
- **Jackson** — non-null serialization, version-based field filter
- **Clients** — `RestTemplate`, `RestClient`, `WebClient` beans

## Configuration

```yaml
framework:
  service:
    virtual-threads-enabled: true
    validation:
      enabled: true
      validate-correlation-id: true
    integrity:
      enabled: true
      algorithm: SHA256
      secret: ${INTEGRITY_SECRET}
    versioning:
      default-version: v1
      supported-versions: [v1]
```

## Example Controller

```java
@BaseRestEndpoint
@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ServiceResult<OrderResponse> create(@RequestBody OrderRequest request) {
        return orderService.create(request);
    }
}

@BaseService
@Service
public class OrderService extends AbstractDomainService {

    public ServiceResult<OrderResponse> create(OrderRequest request) {
        return execute(() -> new OrderResponse("ORD-001"));
    }
}
```

## SOAP Fault Example

When `Content-Type: application/soap+xml`, errors return:

```xml
<soapenv:Fault>
  <faultcode>SA-500</faultcode>
  <faultstring>Provider unavailable</faultstring>
  <detail><!-- UnifiedErrorResponse XML --></detail>
</soapenv:Fault>
```

## Dependency

```xml
<dependency>
    <groupId>com.enterprise.framework</groupId>
    <artifactId>common.core.service</artifactId>
</dependency>
```

## Testing

```bash
./mvnw -pl common.core.service test
```

| Test | Purpose |
|---|---|
| `HeaderValidatorTest` | Correlation ID validation |
| `MessageIntegrityVerifierTest` | Hash/HMAC verification |
| `CommonCoreServiceAutoConfigurationTest` | Service bean wiring |

## Related docs

- [HOW-TO-PROVIDER-INTEGRATION.md](../docs/guides/HOW-TO-PROVIDER-INTEGRATION.md)
