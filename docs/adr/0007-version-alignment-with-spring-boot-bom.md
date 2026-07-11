# ADR-0007: Version Alignment with Spring Boot BOM

## Status

Accepted

## Context

Spring Boot 4.0.6 manages hundreds of transitive dependency versions. Duplicating or overriding versions in the enterprise BOM creates drift and security vulnerabilities.

## Decision

1. `common.dependencies` **imports** `spring-boot-dependencies` 4.0.6 as primary BOM
2. Enterprise BOM adds only:
   - Internal module versions (`com.enterprise.framework:*`)
   - Libraries not in Spring Boot BOM (springdoc, org-specific clients)
3. Never override Spring-managed versions without ADR and compatibility testing
4. `common.service.parent` inherits `spring-boot-starter-parent` for plugin alignment

## Consequences

- Positive: Spring Boot upgrade = bump one import version + run compatibility matrix
- Negative: Less control over individual Spring JAR patches — acceptable trade-off
- Platform team owns upgrade cadence aligned with Spring OSS support timeline
