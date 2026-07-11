# common.soap.service

SOAP transport layer with JAXB marshalling, fault handling, interceptors, WSDL exposure, and XSD code generation.

## Features

- **PayloadPrefixInterceptor** — strips namespaces from SOAP responses
- **SoapFaultHandler** — maps exceptions to SOAP 1.1 faults with unified error detail
- **PayloadLoggingInterceptor** — masked SOAP payload logging
- **WSDL exposure** — classpath WSDL publication
- **JAXB from XSD** — Maven plugin generates model classes at build time
- **CorrelationIdSoapInterceptor** — SOAP header + MDC propagation
- **SoapClientFactory** — outbound `WebServiceTemplate` builder

## JAXB Code Generation (Recommended Plugin)

For **Java 25**, use **`org.jvnet.jaxb:jaxb-maven-plugin`** (v4.0.8+):

| Capability | Support |
|---|---|
| Multiple XSDs | Yes — add multiple `<execution>` blocks or schema directories |
| Package customization | Yes — via `.xjb` binding files |
| Episodes | Yes — `<episode>true</episode>` for incremental compilation |
| Jakarta EE 11 / JAXB 4 | Yes |

Example binding (`demo-bindings.xjb`):

```xml
<jxb:bindings schemaLocation="../demo/demo-service.xsd" node="/xs:schema">
    <jxb:schemaBindings>
        <jxb:package name="com.enterprise.framework.soap.generated.demo"/>
    </jxb:schemaBindings>
</jxb:bindings>
```

## Usage

```xml
<dependency>
    <groupId>com.enterprise.framework</groupId>
    <artifactId>common.soap.service</artifactId>
</dependency>
```

## Configuration

```yaml
soap:
  framework:
    enabled: true
    wsdl:
      enabled: true
      location: /ws/demo.wsdl
    logging:
      enabled: true
      mask-payload: true
    response:
      strip-namespaces: true
    jaxb-packages:
      - com.enterprise.framework.soap.generated.demo
```

## SPI

- `SoapFaultMapper` — custom exception → fault mapping
- `JaxbContextFactory` — register additional JAXB packages

## Auto-Configuration

`CommonSoapAutoConfiguration` + `SoapWebServiceConfiguration`

## Testing

```bash
./mvnw -pl common.soap.service test
```

| Test | Purpose |
|---|---|
| `SoapArchitectureTest` | No REST dependency (ArchUnit) |
| `SoapFaultBuilderTest` | Fault envelope construction |
| `DefaultSoapFaultMapperTest` | Exception mapping |
| `PayloadPrefixInterceptorTest` | Namespace stripping |
| `SoapPropertiesTest` | Configuration defaults |

## Related docs

- [HOW-TO-SOAP-SERVICE.md](../docs/guides/HOW-TO-SOAP-SERVICE.md)
