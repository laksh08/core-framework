# Customization Guide — Enterprise Base Framework v1.0.0

How to customize framework behavior through configuration, bean overrides, and selective feature adoption.

---

## Customization Hierarchy

The framework follows a clear override precedence:

```mermaid
graph TD
    A[Framework Defaults] --> B[Configuration Properties]
    B --> C["@Bean Override"]
    C --> D[SPI Implementation]
    D --> E[Service-Specific Code]

    style A fill:#e8f4e8
    style E fill:#ffe8e8
```

1. **Configuration properties** — change behavior without code (preferred)
2. **Bean override** — replace a specific framework bean
3. **SPI implementation** — contribute to aggregated framework behavior
4. **Service-specific code** — custom controllers, services, clients

Always prefer configuration over code. Prefer SPI over bean replacement. Prefer bean replacement over forking.

---

## Configuration Customization

### REST Module (`framework.rest.*`)

```yaml
framework:
  rest:
    virtual-threads-enabled: true        # default: true
    security:
      enabled: true                        # default: true
      issuer-uri: https://auth.example.com/realms/enterprise
      jwk-set-uri: https://auth.example.com/realms/enterprise/protocol/openid-connect/certs
      principal-claim: sub                 # default: sub
      tenant-claim: tenant_id              # default: tenant_id
      roles-claim: roles                   # default: roles
      permit-all-paths:                    # default: actuator, swagger
        - /actuator/health
        - /actuator/health/**
        - /v3/api-docs/**
        - /swagger-ui/**
        - /api/v1/public/**
    openapi:
      enabled: true                        # default: true
      title: Order Service API
      version: v1
      description: Order management REST API
```

#### Disable security for local development

```yaml
# application-local.yml
framework:
  rest:
    security:
      enabled: false
```

#### Disable virtual threads

```yaml
framework:
  rest:
    virtual-threads-enabled: false
```

Use when JDBC driver pinning is detected or CPU-bound workloads dominate.

#### Customize OpenAPI metadata

```yaml
framework:
  rest:
    openapi:
      title: Customer Service API
      version: v2
      description: Customer lifecycle management
```

---

### Logging Module (`logging.framework.*`)

```yaml
logging:
  framework:
    enabled: true                          # default: true
    json-logging-enabled: true             # default: true
    correlation-header: X-Correlation-Id   # default: X-Correlation-Id
    service-name: order-service
    external-config-location: classpath:custom-logback.xml
    masking:
      enabled: true
      visible-suffix-length: 4
      mask-character: "*"
      sensitive-field-names:
        - password
        - ssn
        - accountNumber
        - cardNumber
        - apiKey
      regex-patterns:
        - "(?i)(ssn)\\s*[:=]\\s*\\d{3}-?\\d{2}-?\\d{4}"
    mdc:
      trace-id-enabled: true
      span-id-enabled: true
      correlation-id-enabled: true
    actuator:
      restrict-loggers-endpoint: true
      loggers-admin-role: BASE_ADMIN
```

#### Switch to plain text logging (temporary)

```yaml
logging:
  framework:
    json-logging-enabled: false
```

#### Add custom sensitive field names

```yaml
logging:
  framework:
    masking:
      sensitive-field-names:
        - password
        - nationalId
        - taxNumber
```

#### Use external logback configuration

```yaml
logging:
  framework:
    external-config-location: classpath:logback-custom.xml
```

Place `logback-custom.xml` in `src/main/resources/`. Include framework appenders for correlation support.

---

### SOAP Module (`soap.framework.*`)

```yaml
soap:
  framework:
    enabled: true
    servlet-mapping: /ws/*
    wsdl:
      enabled: true
      location: /ws/accounts.wsdl
    logging:
      enabled: true
      mask-payload: true
    response:
      strip-namespaces: true
      payload-prefix: ""
    jaxb-packages:
      - com.enterprise.accounts.generated
      - com.enterprise.payments.generated
```

#### SOAP client configuration

```yaml
soap:
  framework:
    client:
      connect-timeout: 5s
      read-timeout: 30s
```

---

### Core Service Module (`framework.service.*`)

```yaml
framework:
  service:
    resilience:
      retry:
        max-attempts: 3
        wait-duration: 500ms
      circuit-breaker:
        sliding-window-size: 10
        failure-rate-threshold: 50
        wait-duration-in-open-state: 30s
```

---

### Core Module (`framework.core.*`)

```yaml
framework:
  core:
    clock: system    # system | fixed (for testing)
```

---

## Bean Override Customization

Override framework beans by declaring your own `@Bean` methods. The framework skips its default when `@ConditionalOnMissingBean` is present on the framework side.

### Custom ObjectMapper

```java
@Configuration
public class JacksonConfig {

    @Bean
    @ConditionalOnMissingBean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        return mapper;
    }
}
```

### Custom RestClient

```java
@Configuration
public class ProviderConfig {

    @Bean
    @ConditionalOnMissingBean
    public RestClient restClient(RestClient.Builder builder) {
        return builder
                .requestInterceptor((request, body, execution) -> {
                    // Add custom headers
                    return execution.execute(request, body);
                })
                .build();
    }
}
```

### Custom security filter chain

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/v1/public/**").permitAll()
                .requestMatchers("/actuator/health").permitAll()
                .anyRequest().authenticated()
            )
            .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));
        return http.build();
    }
}
```

When providing a custom `SecurityFilterChain`, set `framework.rest.security.enabled: false` to prevent the framework's default security config from conflicting.

---

## Response Customization

### REST error response fields

Use `RestExceptionHandlerContributor` SPI to add fields to error responses:

```java
@Bean
public RestExceptionHandlerContributor customFieldsContributor() {
    return (exception, builder) -> {
        builder.detail("supportContact", "platform@enterprise.local");
        if (exception instanceof BusinessException be) {
            builder.detail("errorCategory", "BUSINESS");
        }
    };
}
```

### SOAP fault customization

Override `SoapFaultMapper` to customize fault codes:

```java
@Bean
public SoapFaultMapper customSoapFaultMapper() {
    return new SoapFaultMapper() {
        @Override
        public String mapFaultCode(Throwable throwable) {
            if (throwable instanceof ValidationException) return "VALIDATION";
            if (throwable instanceof BusinessException) return "BUSINESS";
            return "INTERNAL";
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
    };
}
```

---

## Selective Feature Adoption

When migrating an existing service, enable framework features incrementally:

### Phase 1: Logging only

```xml
<dependency>
    <groupId>com.enterprise.framework</groupId>
    <artifactId>common.logging</artifactId>
</dependency>
```

```yaml
logging:
  framework:
    service-name: legacy-order-service
    json-logging-enabled: true
```

### Phase 2: Add REST conventions

```xml
<dependency>
    <groupId>com.enterprise.framework</groupId>
    <artifactId>common.rest.service</artifactId>
</dependency>
```

Migrate controllers one at a time. Keep legacy controllers alongside new ones during transition.

### Phase 3: Full adoption

Enable security, OpenAPI, and virtual threads after all controllers are migrated.

---

## Environment-Specific Customization

### Profile-based configuration

```
src/main/resources/
├── application.yml              # Shared defaults
├── application-local.yml          # Local development
├── application-staging.yml      # Staging overrides
└── application-production.yml   # Production overrides
```

```yaml
# application-local.yml
framework:
  rest:
    security:
      enabled: false

logging:
  framework:
    json-logging-enabled: false    # human-readable for local dev

# application-production.yml
framework:
  rest:
    security:
      enabled: true
      issuer-uri: ${AUTH_ISSUER_URI}
      jwk-set-uri: ${AUTH_JWK_SET_URI}

logging:
  framework:
    json-logging-enabled: true
    masking:
      enabled: true
```

### Spring profile activation

```bash
# Local
mvn spring-boot:run -Dspring-boot.run.profiles=local

# Production (via environment)
export SPRING_PROFILES_ACTIVE=production
```

---

## Customization Decision Matrix

| Need | Mechanism | Example |
|---|---|---|
| Change log format | `logging.framework.*` properties | `json-logging-enabled: false` |
| Add MDC key | `CorrelationIdContributor` SPI | Tenant ID from header |
| Custom error HTTP status | `RestExceptionHandlerContributor` SPI | Map `OrderException` → 409 |
| Custom SOAP fault code | `SoapFaultMapper` SPI/bean | `BUSINESS_ERROR` fault code |
| Replace ObjectMapper | `@Bean` override | Custom date format |
| Add security paths | `framework.rest.security.permit-all-paths` | Public API paths |
| Disable feature entirely | Property toggle | `soap.framework.enabled: false` |
| Multi-provider routing | `ProviderClientFactory` SPI | Stripe vs PayPal |
| Custom retry policy | `RetryPolicyConfigurer` bean | Per-provider retry |

---

## What NOT to Customize

| Do Not Customize | Reason | Alternative |
|---|---|---|
| `ServiceResult` structure | Breaks transport mapping | Use payload types inside `ServiceResult` |
| `ApiResponse` envelope shape | Breaks API contract | Add fields via `meta` or `details` |
| Auto-configuration class names | Internal implementation | Bean override or SPI |
| Framework module POMs | Breaks upgrades | Service-level dependencies |
| Enforcer rules | Org-wide policy | Request exception via ADR |
| BOM versions in service POM | Version drift | Bump parent version |

---

## Related Guides

- [EXTENSION-GUIDE.md](EXTENSION-GUIDE.md) — SPI extension model details
- [BEST-PRACTICES.md](BEST-PRACTICES.md) — when to customize vs adopt defaults
- [TROUBLESHOOTING.md](TROUBLESHOOTING.md) — issues from incorrect customization
