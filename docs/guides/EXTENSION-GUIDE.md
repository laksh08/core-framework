# Extension Guide — SPI Extension Model

How to extend the Enterprise Base Framework v1.0.0 without modifying framework source code.

**ADR:** [docs/adr/0006-spi-extension-model.md](../adr/0006-spi-extension-model.md)

---

## Overview

The framework uses two complementary extension mechanisms:

1. **Spring `@ConditionalOnMissingBean`** — override individual beans in `@Configuration`
2. **Java `ServiceLoader` SPI** — contribute implementations from multiple JARs

```mermaid
graph TD
    subgraph Mechanisms["Extension Mechanisms"]
        A["@ConditionalOnMissingBean"]
        B["ServiceLoader SPI"]
    end

    subgraph UseCases["When to Use"]
        A --> A1[Replace a single bean]
        A --> A2[Service-specific override]
        B --> B1[Library contributes behavior]
        B --> B2[Multiple implementations aggregated]
        B --> B3[Shared extension JARs]
    end
```

SPI interfaces live in the module that owns the concern. Auto-configurations aggregate SPI implementations into composite beans at startup.

---

## SPI Registry

| SPI Interface | Module | Purpose |
|---|---|---|
| `CorrelationIdContributor` | `common.logging` | Add custom MDC keys from request context |
| `ServiceExceptionMapper` | `common.core.service` | Map domain exceptions to error codes |
| `RestExceptionHandlerContributor` | `common.rest.service` | Extend HTTP error responses |
| `SoapFaultMapper` | `common.soap.service` | Map exceptions to SOAP fault codes |
| `ProviderClientFactory` | `common.core.service` | Register outbound provider clients |

---

## Mechanism 1 — Bean Override

Override any framework bean by declaring your own with the same type. The framework's bean is skipped when `@ConditionalOnMissingBean` is present.

### Example: Custom REST exception handler contributor

```java
@Configuration
public class OrderServiceConfig {

    @Bean
    public RestExceptionHandlerContributor orderExceptionContributor() {
        return (exception, builder) -> {
            if (exception instanceof OrderException orderEx) {
                builder.code(orderEx.getErrorCode())
                       .message(orderEx.getMessage())
                       .httpStatus(HttpStatus.CONFLICT);
            }
        };
    }
}
```

### Example: Custom SOAP fault mapper

```java
@Configuration
public class SoapConfig {

    @Bean
    @ConditionalOnMissingBean
    public SoapFaultMapper soapFaultMapper() {
        return new CustomSoapFaultMapper();
    }
}
```

### Rules for bean overrides

- Declare in a `@Configuration` class in your service's `.config` package
- Use `@ConditionalOnMissingBean` on your bean if publishing a library
- Do not use `@Primary` unless absolutely necessary — prefer `@ConditionalOnMissingBean`
- One bean per type — do not declare multiple beans of the same framework type

---

## Mechanism 2 — ServiceLoader SPI

### Registration

Create a file at:

```
src/main/resources/META-INF/services/<fully-qualified-interface-name>
```

The file contains one implementation class per line:

```
com.enterprise.orders.logging.OrderCorrelationContributor
com.enterprise.orders.mapper.OrderExceptionMapper
```

### Ordering

When multiple SPI implementations exist, ordering is controlled via Spring's `@Order` annotation:

```java
@Component
@Order(100)  // Lower number = higher priority
public class PrimaryCorrelationContributor implements CorrelationIdContributor { }

@Component
@Order(200)
public class SecondaryCorrelationContributor implements CorrelationIdContributor { }
```

For `ServiceLoader`-only registration (no Spring component):

```java
@Order(100)
public class OrderCorrelationContributor implements CorrelationIdContributor {
    // Implementation
}
```

---

## SPI Reference

### CorrelationIdContributor

**Module:** `common.logging`  
**Interface:** `com.enterprise.framework.logging.correlation.CorrelationIdContributor`

Contribute additional MDC (Mapped Diagnostic Context) keys from inbound request context.

```java
public interface CorrelationIdContributor {
    void contribute(HttpServletRequest request, Map<String, String> mdc);
}
```

**Implementation example:**

```java
@Order(100)
public class TenantCorrelationContributor implements CorrelationIdContributor {

    @Override
    public void contribute(HttpServletRequest request, Map<String, String> mdc) {
        String tenantId = request.getHeader("X-Tenant-Id");
        if (tenantId != null) {
            mdc.put("tenantId", tenantId);
        }
    }
}
```

**Registration:**

```
# META-INF/services/com.enterprise.framework.logging.correlation.CorrelationIdContributor
com.enterprise.orders.logging.TenantCorrelationContributor
```

**Use cases:**

- Multi-tenant correlation (tenant ID in MDC)
- Custom trace propagation headers
- Business context keys (user ID, session ID)

---

### ServiceExceptionMapper

**Module:** `common.core.service`  
**Interface:** `com.enterprise.framework.service.mapper.ServiceExceptionMapper`

Map domain exceptions to standardized error codes.

```java
public interface ServiceExceptionMapper {
    boolean supports(Throwable throwable);
    ErrorCode map(Throwable throwable);
}
```

**Implementation example:**

```java
@Order(100)
public class OrderExceptionMapper implements ServiceExceptionMapper {

    @Override
    public boolean supports(Throwable throwable) {
        return throwable instanceof OrderException;
    }

    @Override
    public ErrorCode map(Throwable throwable) {
        OrderException ex = (OrderException) throwable;
        return new ErrorCode(ex.getCode(), ex.getMessage());
    }
}
```

**Use cases:**

- Map service-specific exceptions to standard error codes
- Translate legacy exception types during migration
- Enrich error codes with business context

---

### RestExceptionHandlerContributor

**Module:** `common.rest.service`  
**Interface:** `com.enterprise.framework.rest.exception.RestExceptionHandlerContributor`

Extend the global REST exception handler with custom error response fields.

```java
public interface RestExceptionHandlerContributor {
    void contribute(Throwable exception, ApiErrorResponse.Builder builder);
}
```

**Implementation example:**

```java
@Bean
public RestExceptionHandlerContributor validationContributor() {
    return (exception, builder) -> {
        if (exception instanceof ValidationException ve) {
            builder.code("VALIDATION_ERROR")
                   .message(ve.getMessage())
                   .details(ve.getFieldErrors());
        }
    };
}
```

**Use cases:**

- Add custom error response fields
- Map service-specific exceptions to HTTP status codes
- Include validation field errors in response

---

### SoapFaultMapper

**Module:** `common.soap.service`  
**Interface:** `com.enterprise.framework.soap.fault.SoapFaultMapper`

Map exceptions to SOAP fault codes and messages.

```java
public interface SoapFaultMapper {
    String mapFaultCode(Throwable throwable);
    String mapFaultMessage(Throwable throwable);
    boolean isClientFault(Throwable throwable);
}
```

**Implementation example:**

```java
@Order(100)
public class OrderSoapFaultMapper implements SoapFaultMapper {

    @Override
    public String mapFaultCode(Throwable throwable) {
        if (throwable instanceof BusinessException) {
            return "BUSINESS_ERROR";
        }
        return "SERVER_ERROR";
    }

    @Override
    public String mapFaultMessage(Throwable throwable) {
        return throwable.getMessage();
    }

    @Override
    public boolean isClientFault(Throwable throwable) {
        return throwable instanceof BusinessException
                || throwable instanceof ValidationException;
    }
}
```

**Registration:**

```
# META-INF/services/com.enterprise.framework.soap.fault.SoapFaultMapper
com.enterprise.orders.soap.OrderSoapFaultMapper
```

**Use cases:**

- Custom SOAP fault codes per business domain
- Legacy system fault code compatibility
- Client vs server fault classification

---

### ProviderClientFactory

**Module:** `common.core.service`  
**Interface:** `com.enterprise.framework.service.integration.ProviderClientFactory`

Register outbound provider client implementations for multi-provider routing.

```java
public interface ProviderClientFactory {
    boolean supports(String providerId);
    <RQ, RS> ProviderClient<RQ, RS> create(String providerId);
}
```

**Implementation example:**

```java
@Component
@Order(100)
public class PaymentProviderFactory implements ProviderClientFactory {

    private final StripePaymentClient stripeClient;
    private final PaypalPaymentClient paypalClient;

    public PaymentProviderFactory(StripePaymentClient stripeClient,
                                  PaypalPaymentClient paypalClient) {
        this.stripeClient = stripeClient;
        this.paypalClient = paypalClient;
    }

    @Override
    public boolean supports(String providerId) {
        return "stripe".equals(providerId) || "paypal".equals(providerId);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <RQ, RS> ProviderClient<RQ, RS> create(String providerId) {
        return switch (providerId) {
            case "stripe" -> (ProviderClient<RQ, RS>) stripeClient::execute;
            case "paypal" -> (ProviderClient<RQ, RS>) paypalClient::execute;
            default -> throw new ProviderException("Unknown provider: " + providerId);
        };
    }
}
```

**Use cases:**

- Multiple payment providers behind one interface
- Provider failover routing
- Shared provider client library across services

---

## Publishing Extension Libraries

When multiple services share the same extensions, package them as a library JAR:

```
com.enterprise.extensions/
├── order-extensions/
│   ├── pom.xml
│   └── src/main/
│       ├── java/.../OrderExceptionMapper.java
│       └── resources/META-INF/services/...
```

Service POM:

```xml
<dependency>
    <groupId>com.enterprise.extensions</groupId>
    <artifactId>order-extensions</artifactId>
    <version>1.0.0</version>
</dependency>
```

The SPI implementations are discovered automatically at startup.

---

## Extension Lifecycle

```mermaid
sequenceDiagram
    participant App as Spring Boot Startup
    participant AC as AutoConfiguration
    participant SL as ServiceLoader
    participant Bean as Composite Bean

    App->>AC: Load auto-configurations
    AC->>SL: Discover SPI implementations
    SL-->>AC: List of implementations (ordered)
    AC->>Bean: Create composite bean
    Note over Bean: Aggregates all SPI impls
    AC->>App: Register beans
```

1. Spring Boot loads auto-configurations from `AutoConfiguration.imports`
2. Auto-configuration calls `ServiceLoader.load(SpiInterface.class)`
3. Implementations are sorted by `@Order`
4. A composite bean delegates to all implementations in order
5. Service `@Bean` overrides take precedence over defaults

---

## SPI Versioning and Compatibility

| Change Type | Version Impact |
|---|---|
| Add method to SPI interface | **Major** — breaking for implementors |
| Add new SPI interface | Minor — additive |
| Change method signature | **Major** — breaking |
| Add default method | Minor — backward compatible |
| Deprecate SPI method | Minor with deprecation notice |

SPI changes require a **major framework version bump** and migration guide.

Deprecation cycle: SPI methods are deprecated for **2 minor versions** before removal.

---

## Testing SPI Implementations

### Unit test

```java
@Test
void map_orderException_returnsErrorCode() {
    OrderExceptionMapper mapper = new OrderExceptionMapper();
    OrderException ex = new OrderException("ORD-001", "Duplicate order");

    assertThat(mapper.supports(ex)).isTrue();
    ErrorCode code = mapper.map(ex);
    assertThat(code.code()).isEqualTo("ORD-001");
}
```

### Integration test

```java
@SpringBootTest
class SpiIntegrationTest {

    @Autowired
    List<RestExceptionHandlerContributor> contributors;

    @Test
    void customContributorIsRegistered() {
        assertThat(contributors)
                .anyMatch(c -> c instanceof OrderExceptionContributor);
    }
}
```

---

## Anti-Patterns

| Anti-Pattern | Why | Alternative |
|---|---|---|
| Modifying framework source | Breaks upgrades | SPI or bean override |
| `@Primary` on framework beans | Unpredictable override | `@ConditionalOnMissingBean` |
| SPI impl with side effects in constructor | Breaks ServiceLoader | Lazy initialization in method |
| Multiple SPI files for same interface in one JAR | Only one file allowed | Combine implementations in one file |
| Ignoring `@Order` | Non-deterministic behavior | Always annotate with `@Order` |
| Stateful SPI implementations | Thread safety issues | Stateless implementations |

---

## Related Guides

- [CUSTOMIZATION-GUIDE.md](CUSTOMIZATION-GUIDE.md) — configuration and bean customization
- [BEST-PRACTICES.md](BEST-PRACTICES.md) — architectural recommendations
- [CODING-GUIDELINES.md](CODING-GUIDELINES.md) — SPI development standards
