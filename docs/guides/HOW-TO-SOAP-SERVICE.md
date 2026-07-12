# How to Create a SOAP Service

This guide walks through creating a SOAP microservice using **Enterprise Base Framework v1.0.0** with `common.service.parent` and `common.soap.service`.

**Reference implementation:** `samples/sample-soap-service`

---

## Prerequisites

| Requirement | Version |
|---|---|
| Java | 25 |
| Maven | 3.9.9+ |
| Spring Boot (via framework) | 4.0.6 |
| Framework | 1.0.0 |

Familiarity with WSDL/XSD contract design and JAXB code generation is recommended.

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

    <groupId>com.enterprise.accounts</groupId>
    <artifactId>account-soap-service</artifactId>
    <packaging>jar</packaging>

    <name>Account SOAP Service</name>
    <description>SOAP provider for account operations</description>

    <dependencies>
        <dependency>
            <groupId>com.enterprise.framework</groupId>
            <artifactId>common.soap.service</artifactId>
        </dependency>
        <dependency>
            <groupId>com.enterprise.framework</groupId>
            <artifactId>common.logging</artifactId>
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

`common.soap.service` transitively provides:

- `common.core.service` — domain service abstractions
- `common.logging` — correlation and structured logging
- `common.core` — exception taxonomy
- `spring-boot-starter-web-services` — Spring-WS
- Jakarta XML Binding (JAXB) runtime

**No REST/WebMVC dependencies** are pulled — this is intentional per ADR-0003.

---

## Step 2 — Define Package Structure

```
com.enterprise.accounts/
├── AccountSoapApplication.java
├── endpoint/                       # Spring-WS @Endpoint classes
│   └── AccountEndpoint.java
├── service/                        # Domain logic
│   └── AccountService.java
├── generated/                      # JAXB classes from XSD (generated)
│   └── ...
└── config/                         # Optional service-specific config
```

---

## Step 3 — Define the XSD Contract

Place your schema in `src/main/resources/xsd/`:

```xml
<!-- src/main/resources/xsd/account-service.xsd -->
<?xml version="1.0" encoding="UTF-8"?>
<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema"
           xmlns:tns="http://enterprise.example.com/soap/accounts"
           targetNamespace="http://enterprise.example.com/soap/accounts"
           elementFormDefault="qualified">

    <xs:element name="GetAccountRequest">
        <xs:complexType>
            <xs:sequence>
                <xs:element name="accountId" type="xs:string"/>
            </xs:sequence>
        </xs:complexType>
    </xs:element>

    <xs:element name="GetAccountResponse">
        <xs:complexType>
            <xs:sequence>
                <xs:element name="accountId" type="xs:string"/>
                <xs:element name="balance" type="xs:decimal"/>
                <xs:element name="status" type="xs:string"/>
            </xs:sequence>
        </xs:complexType>
    </xs:element>
</xs:schema>
```

### Generate JAXB classes

Add the JAXB Maven plugin to your build (versions managed by `common.dependencies`):

```xml
<plugin>
    <groupId>org.jvnet.jaxb</groupId>
    <artifactId>jaxb-maven-plugin</artifactId>
    <executions>
        <execution>
            <goals>
                <goal>generate</goal>
            </goals>
            <configuration>
                <schemaDirectory>${project.basedir}/src/main/resources/xsd</schemaDirectory>
                <generatePackage>com.enterprise.accounts.generated</generatePackage>
            </configuration>
        </execution>
    </executions>
</plugin>
```

Run `mvn generate-sources` to produce JAXB model classes.

---

## Step 4 — Create the Application Entry Point

```java
package com.enterprise.accounts;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class AccountSoapApplication {

    public static void main(String[] args) {
        SpringApplication.run(AccountSoapApplication.class, args);
    }
}
```

---

## Step 5 — Implement the Domain Service

```java
package com.enterprise.accounts.service;

import com.enterprise.framework.core.annotation.BaseService;
import com.enterprise.framework.core.exception.BusinessException;
import com.enterprise.accounts.generated.GetAccountResponseType;
import org.springframework.stereotype.Service;

@Service
@BaseService
public class AccountService {

    public GetAccountResponseType lookup(String accountId) {
        if (accountId == null || accountId.isBlank()) {
            throw new BusinessException("Account ID is required");
        }

        GetAccountResponseType response = new GetAccountResponseType();
        response.setAccountId(accountId);
        response.setBalance(new java.math.BigDecimal("1500.00"));
        response.setStatus("ACTIVE");
        return response;
    }
}
```

---

## Step 6 — Implement the SOAP Endpoint

Use Spring-WS `@Endpoint` annotations. Map requests by namespace and local part.

```java
package com.enterprise.accounts.endpoint;

import com.enterprise.accounts.generated.GetAccountRequestType;
import com.enterprise.accounts.generated.GetAccountResponseType;
import com.enterprise.accounts.service.AccountService;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

@Endpoint
public class AccountEndpoint {

    private static final String NAMESPACE = "http://enterprise.example.com/soap/accounts";

    private final AccountService accountService;

    public AccountEndpoint(AccountService accountService) {
        this.accountService = accountService;
    }

    @PayloadRoot(namespace = NAMESPACE, localPart = "GetAccountRequest")
    @ResponsePayload
    public GetAccountResponseType getAccount(@RequestPayload GetAccountRequestType request) {
        return accountService.lookup(request.getAccountId());
    }
}
```

The framework's `CommonSoapAutoConfiguration` registers:

- `MessageDispatcherServlet` mapped to `/ws/*` (configurable)
- JAXB marshaller/unmarshaller for configured packages
- WSDL publication endpoint
- SOAP fault handler with `SoapFaultMapper` SPI
- Correlation ID SOAP interceptor
- Payload logging interceptor (with masking)

---

## Step 7 — Configure application.yml

```yaml
spring:
  application:
    name: account-soap-service

server:
  port: 8082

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

logging:
  framework:
    service-name: account-soap-service
    correlation-header: X-Correlation-Id

management:
  endpoints:
    web:
      exposure:
        include: health,info
```

### Configuration reference

| Property | Default | Description |
|---|---|---|
| `soap.framework.enabled` | `true` | Master switch for SOAP auto-config |
| `soap.framework.servlet-mapping` | `/ws/*` | Servlet URL pattern |
| `soap.framework.wsdl.enabled` | `true` | Publish WSDL at runtime |
| `soap.framework.wsdl.location` | `/ws/demo.wsdl` | WSDL URL path |
| `soap.framework.jaxb-packages` | demo package | JAXB context scan packages |
| `soap.framework.logging.mask-payload` | `true` | Mask sensitive SOAP payload fields |
| `soap.framework.response.strip-namespaces` | `true` | Strip namespace prefixes in responses |

Register your generated JAXB package in `jaxb-packages` — this is required for marshalling.

---

## Step 8 — SOAP Fault Handling

The framework maps exceptions to SOAP faults via `SoapFaultMapper`. Default behavior:

| Exception | SOAP Fault |
|---|---|
| `BusinessException` | Client fault (validation/business rule) |
| `ValidationException` | Client fault |
| `ProviderException` | Server fault |
| Unhandled `Exception` | Server fault (generic message, no stack trace in payload) |

### Custom fault mapping

Implement `SoapFaultMapper` and register via SPI:

```
# src/main/resources/META-INF/services/com.enterprise.framework.soap.fault.SoapFaultMapper
com.enterprise.accounts.soap.CustomSoapFaultMapper
```

Or override the bean:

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

---

## Step 9 — Write Tests

### Unit test (domain service)

```java
@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @InjectMocks AccountService service;

    @Test
    void lookup_returnsAccount() {
        GetAccountResponseType response = service.lookup("ACC-001");
        assertThat(response.getAccountId()).isEqualTo("ACC-001");
        assertThat(response.getStatus()).isEqualTo("ACTIVE");
    }

    @Test
    void lookup_blankId_throwsBusinessException() {
        assertThatThrownBy(() -> service.lookup(""))
                .isInstanceOf(BusinessException.class);
    }
}
```

### SOAP endpoint test

Use Spring-WS test support or send raw SOAP envelopes:

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AccountEndpointIT {

    @Autowired TestRestTemplate restTemplate;

    @Test
    void wsdlIsAccessible() {
        ResponseEntity<String> response = restTemplate.getForEntity("/ws/accounts.wsdl", String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("GetAccountRequest");
    }
}
```

---

## Step 10 — Build and Run

```bash
mvn clean spring-boot:run
```

### Verify the service

```bash
# WSDL
curl http://localhost:8082/ws/accounts.wsdl

# SOAP request
curl -X POST http://localhost:8082/ws \
  -H "Content-Type: text/xml" \
  -H "X-Correlation-Id: soap-test-001" \
  -d '<?xml version="1.0"?>
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                  xmlns:acc="http://enterprise.example.com/soap/accounts">
  <soapenv:Body>
    <acc:GetAccountRequest>
      <acc:accountId>ACC-001</acc:accountId>
    </acc:GetAccountRequest>
  </soapenv:Body>
</soapenv:Envelope>'
```

---

## SOAP Request Lifecycle

```mermaid
sequenceDiagram
    participant Client
    participant Servlet as MessageDispatcherServlet
    participant Interceptor as CorrelationIdSoapInterceptor
    participant Endpoint as AccountEndpoint
    participant Service as AccountService
    participant Fault as SoapFaultHandler

    Client->>Servlet: SOAP POST /ws
    Servlet->>Interceptor: Extract/set correlation ID
    Interceptor->>Endpoint: Unmarshalled GetAccountRequest
    Endpoint->>Service: lookup(accountId)
    Service-->>Endpoint: GetAccountResponseType
    Endpoint-->>Client: SOAP Response

    Note over Service,Fault: On BusinessException
    Service->>Fault: BusinessException
    Fault-->>Client: SOAP Fault (Client)
```

---

## SOAP Consumer (Client) Pattern

For outbound SOAP calls, use `WebServiceTemplate` configured by the framework:

```java
@Service
@BaseProviderService
public class LegacyAccountClient {

    private final WebServiceTemplate webServiceTemplate;
    private final String endpointUrl;

    public LegacyAccountClient(WebServiceTemplate webServiceTemplate,
                               @Value("${provider.legacy.soap-url}") String endpointUrl) {
        this.webServiceTemplate = webServiceTemplate;
        this.endpointUrl = endpointUrl;
    }

    public GetAccountResponseType fetchAccount(String accountId) {
        GetAccountRequestType request = new GetAccountRequestType();
        request.setAccountId(accountId);
        return (GetAccountResponseType) webServiceTemplate.marshalSendAndReceive(endpointUrl, request);
    }
}
```

Configure client properties:

```yaml
soap:
  framework:
    client:
      connect-timeout: 5s
      read-timeout: 30s
```

---

## Native Image Considerations

SOAP services require additional JAXB reachability metadata. The `common.soap.service` module ships AOT hints, but service-specific JAXB classes need registration:

1. Run with `-Pnative` profile
2. If build fails, add reflection hints for your generated JAXB classes in `src/main/resources/META-INF/native-image/`
3. Test native image thoroughly — JAXB reflection is the primary risk area

Native SOAP builds are **advisory** in v1.0.0 CI (REST native is required; SOAP native is recommended).

---

## Common Mistakes

| Mistake | Correct Approach |
|---|---|
| Adding `common.rest.service` alongside SOAP | Use only `common.soap.service` |
| Forgetting to register JAXB packages | Add to `soap.framework.jaxb-packages` |
| Wrong namespace in `@PayloadRoot` | Match XSD `targetNamespace` exactly |
| Custom SOAP fault handling in endpoint | Use `SoapFaultMapper` SPI |
| Logging full SOAP payloads in production | Keep `mask-payload: true` |

---

## Next Steps

- [HOW-TO-PROVIDER-INTEGRATION.md](HOW-TO-PROVIDER-INTEGRATION.md) — outbound integrations
- [EXTENSION-GUIDE.md](EXTENSION-GUIDE.md) — `SoapFaultMapper` SPI details
- [BEST-PRACTICES.md](BEST-PRACTICES.md) — SOAP-specific recommendations
- [TROUBLESHOOTING.md](TROUBLESHOOTING.md) — JAXB and WSDL issues
