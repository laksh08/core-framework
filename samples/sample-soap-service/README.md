# Sample SOAP Service

Reference SOAP microservice using `common.soap.service` with JAXB-generated payloads.

## Parent

Inherits `common.service.parent` at version **1.0.0**.

## Run

```bash
./mvnw -pl samples/sample-soap-service -am spring-boot:run
```

Server starts on port **8082**. WSDL is published at `/ws/accounts.wsdl`.

## Configuration

```yaml
spring:
  webservices:
    path: /ws
soap:
  framework:
    enabled: true
    wsdl:
      enabled: true
      location: /ws/accounts.wsdl
```

## Operations

| Operation | Request | Response |
|---|---|---|
| `GetAccount` | `accountId` | `accountId`, `status` |

Known accounts: `A-100` (ACTIVE), `A-200` (SUSPENDED).

## Docker

```bash
docker compose -f docker/docker-compose.yml up sample-soap
```

## Tests

| Type | Class |
|---|---|
| Unit | `AccountServiceTest` |
| Integration | `AccountEndpointSoapIT` |
| SOAP Mock (WireMock) | `SoapProviderWireMockTest` |

```bash
./mvnw -pl samples/sample-soap-service verify
```

## Guide

See [HOW-TO-SOAP-SERVICE.md](../../docs/guides/HOW-TO-SOAP-SERVICE.md).
