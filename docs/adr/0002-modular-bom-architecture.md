# ADR-0002: Modular BOM Architecture

## Status

Accepted

## Context

Monolithic "framework-all" JARs force unnecessary transitive dependencies (SOAP stack in REST services). Spring Boot 4 encourages modular auto-configuration. The organization has REST, SOAP, headless, and integration service archetypes.

## Decision

Adopt a **Maven multi-module** layout with:

1. `common.dependencies` as the sole BOM for version alignment
2. Separate transport modules (`common.rest.service`, `common.soap.service`)
3. Shared domain layer (`common.core.service`) with no transport deps
4. `common.all` as optional convenience facade, not the default

Enforce acyclic dependencies via Maven Enforcer.

## Consequences

- Positive: Minimal classpath per service, faster native-image builds, clearer ownership
- Negative: More modules to publish — mitigated by automated release pipeline
- Teams must choose correct starter module — documented in README
