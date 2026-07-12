# Enterprise Framework Samples

Reference microservice implementations demonstrating REST, SOAP, and provider integration patterns. Every sample inherits `common.service.parent` and targets **Java 25** with **Spring Boot 4.0.6**.

## Samples

| Module | Port | Description | Guide |
|---|---|---|---|
| `sample-rest-crud-service` | 8081 | REST CRUD with JPA/H2 | [HOW-TO-REST-SERVICE.md](../docs/guides/HOW-TO-REST-SERVICE.md) |
| `sample-soap-service` | 8082 | SOAP account lookup | [HOW-TO-SOAP-SERVICE.md](../docs/guides/HOW-TO-SOAP-SERVICE.md) |
| `sample-provider-integration-service` | 8083 | Outbound provider client | [HOW-TO-PROVIDER-INTEGRATION.md](../docs/guides/HOW-TO-PROVIDER-INTEGRATION.md) |

## Build

```bash
./mvnw clean install -pl samples -am
```

## Run individually

```bash
./mvnw -pl samples/sample-rest-crud-service spring-boot:run
./mvnw -pl samples/sample-soap-service spring-boot:run
./mvnw -pl samples/sample-provider-integration-service spring-boot:run
```

## Docker Compose

```bash
docker compose -f docker/docker-compose.yml up --build
```

## Testing

| Sample | Unit | Integration | WireMock | TestContainers | ArchUnit |
|---|---|---|---|---|---|
| REST CRUD | Yes | `ProductControllerIT` | — | `ProductRepositoryTestContainersIT` (Docker) | Yes |
| SOAP | Yes | `AccountEndpointSoapIT` | `SoapProviderWireMockTest` | — | — |
| Provider | Yes | — | `CreditProviderClientWireMockTest` | — | — |

## Parent POM

All samples use:

```xml
<parent>
    <groupId>com.enterprise.framework</groupId>
    <artifactId>common.service.parent</artifactId>
    <version>1.0.0</version>
</parent>
```
