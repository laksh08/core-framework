# Sample REST CRUD Service

Reference microservice demonstrating REST CRUD with `common.rest.service`, JPA, and H2.

## Parent

Inherits `common.service.parent` at version **1.0.0**.

## Run

```bash
./mvnw -pl samples/sample-rest-crud-service -am spring-boot:run
```

Server starts on port **8081**.

## Configuration

```yaml
framework:
  rest:
    security:
      enabled: false   # disabled for local demo
spring:
  datasource:
    url: jdbc:h2:mem:products
```

## Endpoints

| Method | Path | Description |
|---|---|---|
| GET | `/api/v1/products` | List products |
| GET | `/api/v1/products/{id}` | Get product |
| POST | `/api/v1/products` | Create product |
| PUT | `/api/v1/products/{id}` | Update product |
| DELETE | `/api/v1/products/{id}` | Delete product |

## Docker

```bash
docker compose -f docker/docker-compose.yml up sample-rest-crud
```

## Tests

| Type | Class |
|---|---|
| Unit | `ProductServiceTest` |
| Integration | `ProductControllerIT` |
| TestContainers | `ProductRepositoryTestContainersIT` (requires Docker) |
| ArchUnit | `ArchitectureTest` |

```bash
./mvnw -pl samples/sample-rest-crud-service verify
```

## Guide

See [HOW-TO-REST-SERVICE.md](../../docs/guides/HOW-TO-REST-SERVICE.md).
