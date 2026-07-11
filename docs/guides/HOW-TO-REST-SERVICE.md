# How to Create a REST Service

This guide walks through creating a production-ready REST microservice using **Enterprise Base Framework v1.0.0** with `common.service.parent` and `common.rest.service`.

**Reference implementation:** `samples/sample-rest-crud-service`

---

## Prerequisites

| Requirement | Version |
|---|---|
| Java | 25 |
| Maven | 3.9.9+ |
| Spring Boot (via framework) | 4.0.6 |
| Framework | 1.0.0 |

Ensure your Maven `settings.xml` can resolve artifacts from the enterprise Nexus repository (`com.enterprise.framework`).

---

## Step 1 — Create the Maven Project

Create a new Maven module with `common.service.parent` as the parent POM.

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

    <groupId>com.enterprise.orders</groupId>
    <artifactId>order-service</artifactId>
    <packaging>jar</packaging>

    <name>Order Service</name>
    <description>REST API for order management</description>

    <dependencies>
        <!-- Framework REST transport layer -->
        <dependency>
            <groupId>com.enterprise.framework</groupId>
            <artifactId>common.rest.service</artifactId>
        </dependency>

        <!-- Explicit logging (recommended for clarity) -->
        <dependency>
            <groupId>com.enterprise.framework</groupId>
            <artifactId>common.logging</artifactId>
        </dependency>

        <!-- Add your data/persistence dependencies as needed -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>

        <!-- Test dependencies -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-webmvc-test</artifactId>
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

### What the parent provides

`common.service.parent` inherits from `common.build.tools` and imports `common.dependencies` BOM. You get:

- Java 25 compiler settings (`--release 25`)
- Quality gates (Checkstyle, PMD, SpotBugs, JaCoCo) via the `microservice` profile
- Maven Enforcer (dependency convergence, banned dependencies)
- Spring Boot Maven plugin configuration
- Version alignment for all Spring Boot and third-party dependencies

**Do not** declare versions on framework or Spring Boot dependencies — the BOM manages them.

---

## Step 2 — Define Package Structure

Follow organizational package conventions:

```
com.enterprise.orders/
├── OrderServiceApplication.java    # @SpringBootApplication entry point
├── api/                            # Controllers and external DTOs
│   ├── OrderController.java
│   └── dto/
├── domain/                         # Entities and value objects
│   └── Order.java
├── service/                        # Domain/business logic
│   └── OrderService.java
├── repository/                     # Persistence (if applicable)
│   └── OrderRepository.java
└── config/                         # Service-specific @Configuration (optional)
```

---

## Step 3 — Create the Application Entry Point

```java
package com.enterprise.orders;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class OrderServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
    }
}
```

No `@ComponentScan` customization is required. Spring Boot scans the application class package and sub-packages automatically.

---

## Step 4 — Implement the Domain Service

Domain services return `ServiceResult<T>` for expected outcomes and throw typed framework exceptions for exceptional cases.

```java
package com.enterprise.orders.service;

import com.enterprise.framework.core.annotation.BaseService;
import com.enterprise.framework.core.exception.BusinessException;
import com.enterprise.framework.core.model.ServiceResult;
import com.enterprise.orders.domain.Order;
import com.enterprise.orders.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@BaseService
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional(readOnly = true)
    public ServiceResult<Order> findById(Long id) {
        return orderRepository.findById(id)
                .map(ServiceResult::success)
                .orElseThrow(() -> new BusinessException("Order not found: " + id));
    }

    public ServiceResult<Order> create(Order order) {
        return ServiceResult.success(orderRepository.save(order));
    }
}
```

Key rules:

- Use `@BaseService` to mark domain services for architecture validation
- Keep transaction boundaries in the service layer, not controllers
- Throw `BusinessException` or `ValidationException` — never raw `RuntimeException`
- Return `ServiceResult` for successful operations

---

## Step 5 — Implement the REST Controller

Extend `BaseRestController` for standard response envelopes and correlation ID propagation.

```java
package com.enterprise.orders.api;

import com.enterprise.framework.core.annotation.BaseRestEndpoint;
import com.enterprise.framework.logging.correlation.CorrelationIdContext;
import com.enterprise.framework.rest.api.ApiResponse;
import com.enterprise.framework.rest.controller.BaseRestController;
import com.enterprise.orders.domain.Order;
import com.enterprise.orders.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/orders")
@BaseRestEndpoint
public class OrderController extends BaseRestController {

    private final OrderService orderService;

    public OrderController(CorrelationIdContext correlationIdContext, OrderService orderService) {
        super(correlationIdContext);
        this.orderService = orderService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Order>> get(@PathVariable Long id) {
        return ok(orderService.findById(id));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Order>> create(@RequestBody Order order) {
        return ok(orderService.create(order));
    }
}
```

### Response envelope

All successful responses use `ApiResponse<T>`:

```json
{
  "data": { "id": 1, "status": "PENDING" },
  "meta": {
    "correlationId": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
    "timestamp": "2026-07-11T20:00:00Z"
  }
}
```

Error responses are handled automatically by `GlobalRestExceptionHandler` and return `ApiErrorResponse`.

---

## Step 6 — Configure application.yml

```yaml
spring:
  application:
    name: order-service

server:
  port: 8080

logging:
  framework:
    service-name: order-service
    json-logging-enabled: true
    correlation-header: X-Correlation-Id

framework:
  rest:
    virtual-threads-enabled: true
    security:
      enabled: true
      issuer-uri: https://auth.enterprise.local/realms/enterprise
      jwk-set-uri: https://auth.enterprise.local/realms/enterprise/protocol/openid-connect/certs
    openapi:
      enabled: true
      title: Order Service API
      version: v1
      description: Order management REST API

management:
  endpoints:
    web:
      exposure:
        include: health,info,loggers
```

### Configuration namespaces

| Namespace | Module | Purpose |
|---|---|---|
| `framework.rest.*` | `common.rest.service` | Virtual threads, security, OpenAPI |
| `logging.framework.*` | `common.logging` | Structured JSON logs, correlation, masking |
| `framework.core.*` | `common.core` | Core framework settings |
| `framework.service.*` | `common.core.service` | Resilience, provider settings |

For local development, disable security:

```yaml
framework:
  rest:
    security:
      enabled: false
```

---

## Step 7 — Verify Auto-Configuration

The framework registers auto-configurations via `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`. When `common.rest.service` is on the classpath, the following activate automatically:

| Auto-Configuration | Provides |
|---|---|
| `CommonRestAutoConfiguration` | MVC conventions, Jackson customization |
| `GlobalRestExceptionHandler` | HTTP error mapping |
| `OpenApiAutoConfiguration` | OpenAPI 3.1 / Swagger UI |
| `VirtualThreadConfig` | Virtual thread `TaskExecutor` (default on) |
| `RestSecurityConfigurer` | OAuth2 resource server (when enabled) |

Verify the context loads:

```bash
mvn clean verify
```

---

## Step 8 — Write Tests

### Unit test (domain service)

```java
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock OrderRepository repository;
    @InjectMocks OrderService service;

    @Test
    void findById_returnsOrder() {
        Order order = new Order();
        when(repository.findById(1L)).thenReturn(Optional.of(order));

        ServiceResult<Order> result = service.findById(1L);

        assertThat(result.getData()).isEqualTo(order);
    }
}
```

### Web slice test (controller)

```java
@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired MockMvc mockMvc;
    @MockitoBean OrderService orderService;
    @MockitoBean CorrelationIdContext correlationIdContext;

    @Test
    void get_returnsOrder() throws Exception {
        when(correlationIdContext.getCurrentIdOrDefault(any())).thenReturn("test-id");
        when(orderService.findById(1L)).thenReturn(ServiceResult.success(new Order()));

        mockMvc.perform(get("/api/v1/orders/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists())
                .andExpect(jsonPath("$.meta.correlationId").value("test-id"));
    }
}
```

### Integration test

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class OrderControllerIT {

    @Autowired TestRestTemplate restTemplate;

    @Test
    void healthEndpointIsUp() {
        ResponseEntity<String> response = restTemplate.getForEntity("/actuator/health", String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }
}
```

---

## Step 9 — Build and Run

```bash
# From service directory
mvn clean spring-boot:run

# From framework root (reactor build)
mvn -pl samples/sample-rest-crud-service -am spring-boot:run
```

### Verify endpoints

| Endpoint | Purpose |
|---|---|
| `GET /api/v1/orders` | List orders |
| `GET /actuator/health` | Health check |
| `GET /v3/api-docs` | OpenAPI specification |
| `GET /swagger-ui.html` | Swagger UI |

Send a request with correlation header:

```bash
curl -H "X-Correlation-Id: test-123" http://localhost:8080/api/v1/orders/1
```

---

## Step 10 — Optional: Native Image Build

Enable the native profile for GraalVM compilation:

```bash
mvn -Pnative native:compile
```

Native builds require AOT processing. The framework ships reachability metadata in each module's `META-INF/spring/aot/` directory.

---

## Request Lifecycle

```mermaid
sequenceDiagram
    participant Client
    participant Filter as CorrelationIdFilter
    participant Controller as OrderController
    participant Service as OrderService
    participant Handler as GlobalRestExceptionHandler

    Client->>Filter: HTTP Request + X-Correlation-Id
    Filter->>Filter: Set MDC correlationId
    Filter->>Controller: Forward request
    Controller->>Service: findById(id)
    Service-->>Controller: ServiceResult<Order>
    Controller-->>Client: ApiResponse + correlationId in meta

    Note over Service,Handler: On exception
    Service->>Handler: BusinessException
    Handler-->>Client: ApiErrorResponse + HTTP 404
```

---

## Dependency Selection Guide

| Need | Add Dependency |
|---|---|
| REST API only | `common.rest.service` |
| Structured logging | `common.logging` (transitive via rest, but explicit is clearer) |
| Database access | `spring-boot-starter-data-jpa` (or your driver) |
| Full framework (discouraged) | `common.all` — pulls REST + SOAP |

**Never** add both `common.rest.service` and `common.soap.service` unless you have a documented dual-transport requirement.

---

## Common Mistakes

| Mistake | Correct Approach |
|---|---|
| Declaring dependency versions manually | Let BOM manage versions |
| Business logic in controllers | Move to `@Service` classes |
| Custom `@ControllerAdvice` before adopting framework handler | Use `RestExceptionHandlerContributor` SPI |
| Returning raw objects without `ApiResponse` | Extend `BaseRestController` and use `ok()` |
| Disabling virtual threads without load testing | Keep enabled unless pinning is proven |
| Using `common.all` for REST-only service | Use `common.rest.service` only |

---

## Next Steps

- [HOW-TO-PROVIDER-INTEGRATION.md](HOW-TO-PROVIDER-INTEGRATION.md) — outbound provider clients
- [EXTENSION-GUIDE.md](EXTENSION-GUIDE.md) — SPI customization
- [BEST-PRACTICES.md](BEST-PRACTICES.md) — architectural recommendations
- [TROUBLESHOOTING.md](TROUBLESHOOTING.md) — common issues
