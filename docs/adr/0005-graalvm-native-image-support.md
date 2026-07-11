# ADR-0005: GraalVM Native Image Support

## Status

Accepted

## Context

Cold start latency and memory footprint matter for scale-to-zero and edge deployments. Spring Boot 4 + Spring AOT provide first-class native support. Framework libraries must not break AOT processing.

## Decision

1. `common.build.tools` provides `native` and `aot` Maven profiles
2. Each runtime module ships AOT hints under `META-INF/spring/aot/` and GraalVM reachability metadata where needed (JAXB, Jackson)
3. No runtime classpath scanning beyond Spring Boot conventions
4. `@ConditionalOnClass` guards all optional integrations
5. CI pipeline builds at least one reference service as native image per release

## Consequences

- Positive: Organization can adopt native incrementally per service
- Negative: JAXB native metadata maintenance burden — isolated to `common.soap.service`
- Reflection-heavy patterns prohibited in framework public APIs
