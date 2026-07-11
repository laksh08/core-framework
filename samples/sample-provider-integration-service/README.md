# Sample Provider Integration Service

Reference microservice demonstrating outbound provider integration with `common.core.service` and WireMock tests.

## Run

```bash
mvn -pl samples/sample-provider-integration-service -am spring-boot:run
```

## Tests

```bash
mvn -pl samples/sample-provider-integration-service test
```

Uses WireMock to simulate the external credit provider.
