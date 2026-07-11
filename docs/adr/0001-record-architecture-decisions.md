# ADR-0001: Record Architecture Decisions

## Status

Accepted

## Context

An enterprise framework used by thousands of microservices requires documented, reviewable architectural decisions. Informal decisions in chat or wikis become lost knowledge during staff turnover and Spring Boot upgrades.

## Decision

All significant structural, dependency, and API decisions are recorded as Architecture Decision Records (ADRs) in `docs/adr/` using the format:

- Title with sequential number
- Status: Proposed | Accepted | Deprecated | Superseded
- Context, Decision, Consequences

## Consequences

- Positive: Traceable rationale, onboarding speed, upgrade audit trail
- Negative: Documentation overhead — mitigated by lightweight templates
- ADR required for: new modules, dependency additions, breaking API changes, Spring Boot major bumps
