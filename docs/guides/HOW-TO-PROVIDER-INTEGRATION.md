# How to Implement Provider Integration

This guide describes the provider integration pattern for outbound calls to external systems using **Enterprise Base Framework v1.0.0**.

**Reference implementation:** `samples/sample-provider-integration-service`

---

## Overview

Provider integration services call external APIs (REST, SOAP, or proprietary protocols) while keeping domain logic transport-agnostic. The framework provides:

- `@BaseProviderService` annotation for architecture validation
- `ProviderException` for outbound failure taxonomy
- `RestClient` bean for HTTP integrations
- `WebServiceTemplate` for SOAP consumer integrations
- Resilience4j integration points (retry, circuit breaker)
- Correlation ID propagation to outbound calls
- Structured logging with payload masking

```mermaid
graph LR
    subgraph Service["Your Microservice"]
        API[Controller / Worker]
        DS[Domain Service]
        PC[Provider Client]
    end

    subgraph External["External Provider"]
        EP[Provider API]
    end

    API --> DS
    DS --> PC
    PC -->|HTTP/SOAP| EP
```

---

## When to Use This Pattern

| Scenario | Module Choice |
|---|---|
| Outbound REST to third party | `common.core.service` + `spring-boot-starter-web` |
| Outbound SOAP to legacy system | `common.core.service` + `common.soap.service` (client only) |
| Inbound REST + outbound provider | `common.rest.service` + provider client |
| Headless batch/worker with providers | `common.core.service` only |

Provider clients live in the `.client` or `.integration` package — never in controllers or endpoints.

---

## Step 1 — Create the Maven Project

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>com.enterprise.framework</groupId>
        <artifactId>common.service.parent</artifactId>
        <version>1.0.0</version>
    </parent>

    <groupId>com.enterprise.credit</groupId>
    <artifactId>credit-enrichment-service</artifactId>
    <packaging>jar</packaging>

    <name>Credit Enrichment Service</name>

    <dependencies>
        <dependency>
            <groupId>com.enterprise.framework</groupId>
            <artifactId>common.core.service</artifactId>
        </dependency>
        <dependency>
            <groupId>com.enterprise.framework</groupId>
            <artifactId>common.logging</artifactId>
        </dependency>

        <!-- REST transport for inbound API (if exposing HTTP) -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>

        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.wiremock</groupId>
            <artifactId>wiremock-standalone</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```

---

## Step 2 — Define Package Structure

```
com.enterprise.credit/
├── CreditEnrichmentApplication.java
├── api/                            # Inbound REST (optional)
│   └── CreditController.java
├── service/                        # Orchestration / domain logic
│   └── CreditEnrichmentService.java
├── client/                         # Outbound provider clients
│   ├── CreditProviderClient.java
│   └── ProviderCreditResponse.java
└── config/                         # Provider-specific configuration
    └── ProviderConfig.java
```

---

## Step 3 — Define Provider Response DTOs

Use records for immutable provider response models:

```java
package com.enterprise.credit.client;

public record ProviderCreditResponse(
        String customerId,
        int score,
        String rating,
        String providerReference
) {}
```

---

## Step 4 — Implement the Provider Client

Provider clients are `@Service` beans annotated with `@BaseProviderService`. They wrap outbound calls and translate failures to `ProviderException`.

```java
package com.enterprise.credit.client;

import com.enterprise.framework.core.annotation.BaseProviderService;
import com.enterprise.framework.core.exception.ProviderException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
@BaseProviderService
public class CreditProviderClient {

    private final RestClient restClient;
    private final String baseUrl;

    public CreditProviderClient(RestClient restClient,
                                @Value("${provider.credit.base-url}") String baseUrl) {
        this.restClient = restClient;
        this.baseUrl = baseUrl;
    }

    public ProviderCreditResponse fetchScore(String customerId) {
        try {
            return restClient.get()
                    .uri(baseUrl + "/credit/{customerId}", customerId)
                    .retrieve()
                    .body(ProviderCreditResponse.class);
        } catch (Exception ex) {
            throw new ProviderException(
                    "Provider call failed for customer " + customerId, ex);
        }
    }
}
```

### Provider client rules

1. **One client per external provider** — do not multiplex unrelated APIs in one class
2. **Catch and wrap** — never let raw `RestClientException` escape the client boundary
3. **No business logic** — clients translate protocol; services apply business rules
4. **Configuration externalized** — base URLs, timeouts, and credentials in `application.yml` or secrets manager
5. **Correlation propagation** — the framework's `RestClient` builder adds correlation headers automatically

---

## Step 5 — Implement the Domain Service

The domain service orchestrates provider calls and returns `ServiceResult`:

```java
package com.enterprise.credit.service;

import com.enterprise.framework.core.annotation.BaseService;
import com.enterprise.framework.core.model.ServiceResult;
import com.enterprise.credit.client.CreditProviderClient;
import com.enterprise.credit.client.ProviderCreditResponse;
import org.springframework.stereotype.Service;

@Service
@BaseService
public class CreditEnrichmentService {

    private final CreditProviderClient creditProviderClient;

    public CreditEnrichmentService(CreditProviderClient creditProviderClient) {
        this.creditProviderClient = creditProviderClient;
    }

    public ServiceResult<ProviderCreditResponse> enrich(String customerId) {
        return ServiceResult.success(creditProviderClient.fetchScore(customerId));
    }
}
```

For services with complex orchestration, extend `AbstractDomainService`:

```java
@Service
@BaseService
public class CreditEnrichmentService extends AbstractDomainService {

    private final CreditProviderClient creditProviderClient;

    public CreditEnrichmentService(CreditProviderClient creditProviderClient) {
        this.creditProviderClient = creditProviderClient;
    }

    public ServiceResult<ProviderCreditResponse> enrich(String customerId) {
        return execute(() -> creditProviderClient.fetchScore(customerId));
    }
}
```

---

## Step 6 — Expose an Inbound API (Optional)

If the service exposes HTTP, add a thin controller:

```java
package com.enterprise.credit.api;

import com.enterprise.framework.core.model.ServiceResult;
import com.enterprise.credit.client.ProviderCreditResponse;
import com.enterprise.credit.service.CreditEnrichmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/credit")
public class CreditController {

    private final CreditEnrichmentService enrichmentService;

    public CreditController(CreditEnrichmentService enrichmentService) {
        this.enrichmentService = enrichmentService;
    }

    @GetMapping("/{customerId}")
    public ResponseEntity<ProviderCreditResponse> getCredit(@PathVariable String customerId) {
        ServiceResult<ProviderCreditResponse> result = enrichmentService.enrich(customerId);
        return ResponseEntity.ok(result.getData());
    }
}
```

For production APIs, prefer `common.rest.service` with `BaseRestController` and `ApiResponse` envelopes.

---

## Step 7 — Configure Provider Settings

```yaml
spring:
  application:
    name: credit-enrichment-service

provider:
  credit:
    base-url: https://credit-provider.enterprise.local/api
    connect-timeout: 5s
    read-timeout: 30s

framework:
  service:
    resilience:
      retry:
        max-attempts: 3
      circuit-breaker:
        failure-rate-threshold: 50
        wait-duration-in-open-state: 30s

logging:
  framework:
    service-name: credit-enrichment-service

server:
  port: 8083
```

---

## Step 8 — ProviderClientFactory SPI (Multi-Provider)

When a service integrates with multiple providers of the same contract, use the `ProviderClientFactory` SPI:

```java
package com.enterprise.credit.integration;

import com.enterprise.framework.service.integration.ProviderClient;
import com.enterprise.framework.service.integration.ProviderClientFactory;
import com.enterprise.framework.service.integration.ProviderRequest;
import com.enterprise.framework.service.integration.ProviderResponse;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(100)
public class CreditProviderClientFactory implements ProviderClientFactory {

    @Override
    public boolean supports(String providerId) {
        return "credit-bureau".equals(providerId);
    }

    @Override
    public <RQ, RS> ProviderClient<RQ, RS> create(String providerId) {
        return request -> {
            // Delegate to specific client implementation
            ProviderCreditResponse response = /* call provider */;
            return ProviderResponse.success((RS) response);
        };
    }
}
```

Register via SPI file:

```
# META-INF/services/com.enterprise.framework.service.integration.ProviderClientFactory
com.enterprise.credit.integration.CreditProviderClientFactory
```

The auto-configuration aggregates all `ProviderClientFactory` implementations and routes by `providerId`.

---

## Step 9 — Test with WireMock

Isolate provider tests from external dependencies:

```java
package com.enterprise.credit.client;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.web.client.RestClient;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.assertj.core.api.Assertions.assertThat;

class CreditProviderClientWireMockTest {

    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort())
            .build();

    @Test
    void fetchScore_returnsCreditData() {
        wireMock.stubFor(get(urlPathEqualTo("/credit/CUST-001"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {
                                  "customerId": "CUST-001",
                                  "score": 750,
                                  "rating": "GOOD",
                                  "providerReference": "REF-123"
                                }
                                """)));

        RestClient restClient = RestClient.builder().build();
        CreditProviderClient client = new CreditProviderClient(
                restClient, "http://localhost:" + wireMock.getPort());

        ProviderCreditResponse response = client.fetchScore("CUST-001");

        assertThat(response.score()).isEqualTo(750);
        assertThat(response.rating()).isEqualTo("GOOD");
    }

    @Test
    void fetchScore_providerDown_throwsProviderException() {
        wireMock.stubFor(get(urlPathEqualTo("/credit/CUST-002"))
                .willReturn(aResponse().withStatus(503)));

        RestClient restClient = RestClient.builder().build();
        CreditProviderClient client = new CreditProviderClient(
                restClient, "http://localhost:" + wireMock.getPort());

        assertThatThrownBy(() -> client.fetchScore("CUST-002"))
                .isInstanceOf(ProviderException.class);
    }
}
```

---

## Integration Flow

```mermaid
sequenceDiagram
    participant Client as Inbound Client
    participant Controller as CreditController
    participant Service as CreditEnrichmentService
    participant Provider as CreditProviderClient
    participant External as Credit Bureau API

    Client->>Controller: GET /api/v1/credit/CUST-001
    Controller->>Service: enrich("CUST-001")
    Service->>Provider: fetchScore("CUST-001")
    Provider->>External: GET /credit/CUST-001 + X-Correlation-Id
    External-->>Provider: 200 JSON
    Provider-->>Service: ProviderCreditResponse
    Service-->>Controller: ServiceResult
    Controller-->>Client: 200 OK

    Note over Provider,External: On provider failure
    External-->>Provider: 503
    Provider->>Provider: throw ProviderException
    Provider-->>Service: ProviderException
```

---

## Resilience Configuration

Resilience4j is conditionally auto-configured when on the classpath:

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

Apply per-provider overrides via `RetryPolicyConfigurer` and `CircuitBreakerConfigurer` beans.

---

## Error Handling Matrix

| Layer | Exception | Handling |
|---|---|---|
| Provider client | `ProviderException` | Wrap all outbound failures |
| Domain service | `BusinessException` | Business rule violations |
| Domain service | `ValidationException` | Input validation |
| REST controller | — | `GlobalRestExceptionHandler` maps to HTTP |
| SOAP endpoint | — | `SoapFaultHandler` maps to SOAP fault |

`ProviderException` maps to HTTP 502/503 in REST services and server faults in SOAP services.

---

## Security Considerations

- Store provider API keys in secrets manager, not `application.yml`
- Use mTLS for provider connections where supported
- Enable payload masking in logs (`logging.framework.masking.enabled: true`)
- Validate provider TLS certificates — do not disable SSL verification
- Apply rate limiting on inbound APIs that trigger provider calls

See [SECURITY-CHECKLIST.md](SECURITY-CHECKLIST.md) for the full security review list.

---

## Common Mistakes

| Mistake | Correct Approach |
|---|---|
| Business logic in provider client | Keep clients as thin protocol adapters |
| Hardcoded provider URLs | Externalize in configuration |
| Swallowing provider exceptions | Wrap in `ProviderException` with cause |
| No timeout configuration | Set connect/read timeouts explicitly |
| Testing against live providers | Use WireMock or contract stubs |
| Missing correlation ID on outbound calls | Use framework-provided `RestClient` bean |

---

## Next Steps

- [EXTENSION-GUIDE.md](EXTENSION-GUIDE.md) — `ProviderClientFactory` SPI
- [BEST-PRACTICES.md](BEST-PRACTICES.md) — integration patterns
- [TROUBLESHOOTING.md](TROUBLESHOOTING.md) — provider timeout and circuit breaker issues
