# ADR-0006: SPI Extension Model

## Status

Accepted

## Context

Enterprise teams need customization (custom error mapping, provider clients, correlation headers) without forking the framework. Spring `@Bean` override alone is insufficient for library-style contributions from multiple JARs.

## Decision

Combine two extension mechanisms:

1. **Spring `@ConditionalOnMissingBean`** — service teams override beans in `@Configuration`
2. **Java `ServiceLoader` SPI** — libraries contribute implementations via `META-INF/services/`

SPI interfaces live in the module that owns the concern:

| SPI | Module |
|---|---|
| `CorrelationIdContributor` | `common.logging` |
| `ServiceExceptionMapper` | `common.core.service` |
| `RestExceptionHandlerContributor` | `common.rest.service` |
| `SoapFaultMapper` | `common.soap.service` |
| `ProviderClientFactory` | `common.core.service` |

Auto-configurations aggregate SPI implementations into composite beans.

## Consequences

- Positive: Extensible without modifying framework source; supports multi-JAR composition
- Negative: ServiceLoader ordering ambiguity — resolved via `@Order` annotation on SPI impls
- SPI changes are breaking API — require major version bump
