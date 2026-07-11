# Sample REST CRUD Service

Reference microservice demonstrating REST CRUD with `common.rest.service`.

## Run

```bash
mvn -pl samples/sample-rest-crud-service -am spring-boot:run -Dspring-boot.run.profiles=default
```

## Endpoints

| Method | Path | Description |
|---|---|---|
| GET | `/api/v1/products` | List products |
| GET | `/api/v1/products/{id}` | Get product |
| POST | `/api/v1/products` | Create product |
| PUT | `/api/v1/products/{id}` | Update product |
| DELETE | `/api/v1/products/{id}` | Delete product |

## Tests

```bash
mvn -pl samples/sample-rest-crud-service test
```
