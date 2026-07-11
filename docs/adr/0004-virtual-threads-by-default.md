# ADR-0004: Virtual Threads by Default

## Status

Accepted

## Context

Java 25 and Spring Boot 4 provide mature virtual thread support. The organization's services are I/O-bound (database, HTTP client, messaging). Platform thread pools limit throughput under load.

## Decision

- `common.rest.service` enables virtual threads by default via `framework.rest.virtual-threads=true`
- Tomcat / `applicationTaskExecutor` configured for virtual threads when on Servlet stack
- Opt-out via property: `framework.rest.virtual-threads=false`
- Native-image builds validated with virtual thread configuration

## Consequences

- Positive: Improved scalability without reactive programming complexity
- Negative: Pinning issues with synchronized blocks in third-party libs — document in compatibility matrix
- Requires pinning analysis during Spring Boot upgrades
