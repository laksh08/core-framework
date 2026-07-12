# Sample Provider Integration Service

Reference service demonstrating outbound provider integration with `common.core.service` clients and WireMock contract tests.

## Parent

Inherits `common.service.parent` at version **1.0.0**.

## Run

```bash
./mvnw -pl samples/sample-provider-integration-service -am spring-boot:run
```

Server starts on port **8083**.

## Configuration

```yaml
provider:
  credit:
    base-url: http://localhost:9090
```

With Docker Compose, WireMock runs on port **9090** with stub mappings in `docker/wiremock/`.

## Endpoints

| Method | Path | Description |
|---|---|---|
| GET | `/api/v1/credit/{customerId}` | Enriched credit score from external provider |

## Architecture

```
CreditController → CreditEnrichmentService → CreditProviderClient → External Provider (WireMock)
```

## Docker

```bash
docker compose -f docker/docker-compose.yml up sample-provider-integration wiremock-provider
```

## Tests

| Type | Class |
|---|---|
| WireMock | `CreditProviderClientWireMockTest` |

```bash
./mvnw -pl samples/sample-provider-integration-service verify
```

## Guide

See [HOW-TO-PROVIDER-INTEGRATION.md](../../docs/guides/HOW-TO-PROVIDER-INTEGRATION.md).
