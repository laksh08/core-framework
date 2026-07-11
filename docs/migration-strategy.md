# Migration Strategy

## Overview

Migration is designed so service teams change **one parent POM version** for framework upgrades. Structural migrations are rare and ADR-documented.

## Migration Paths

### Greenfield Service (New)

1. Generate service from org archetype (future) or copy POM template
2. Set parent to `common.service.parent:${version}`
3. Add exactly one transport dependency:
   - REST → `common.rest.service`
   - SOAP → `common.soap.service`
   - Headless → `common.core.service`
4. Extend `BaseRestController` / `BaseSoapEndpoint` / `AbstractDomainService`
5. Configure `application.yml` with `framework.*` namespace only

### Existing Spring Boot Service → Framework Adoption

**Phase 1 — Build alignment (non-breaking)**

1. Change parent to `common.service.parent`
2. Remove explicit versions from dependencies (BOM manages)
3. Run `mvn dependency:tree` — resolve convergence warnings
4. Deploy — no behavior change expected

**Phase 2 — Logging adoption**

1. Add `common.logging` (or inherit via starter module)
2. Remove custom logback XML unless overriding `logging.framework.*`
3. Verify `correlationId` appears in JSON logs
4. Map existing MDC keys → `CorrelationIdContributor` SPI if needed

**Phase 3 — API standardization (REST)**

1. Add `common.rest.service`
2. Replace custom `@ControllerAdvice` with framework handler (migrate one controller at a time)
3. Adopt `ApiResponse` / `ApiErrorResponse` envelope
4. Enable OpenAPI via `springdoc` auto-config — deprecate manual Swagger config

**Phase 4 — Domain layer extraction**

1. Move business logic to `@DomainService` classes extending `AbstractDomainService`
2. Controllers become thin — map `ServiceResult` only
3. External calls via `ProviderClient` SPI

### Framework Minor Upgrade (1.0 → 1.1)

1. Read `CHANGELOG.md` and migration notes for target version
2. Bump parent version in service POM
3. Run full test suite + contract tests
4. Check deprecation warnings in CI
5. Deploy to staging → canary → production

### Framework Major Upgrade (1.x → 2.x)

1. Platform publishes migration guide 30 days before GA
2. Services upgrade parent in feature branch
3. Address breaking SPI/API changes per module
4. Parallel run in staging with production traffic replay
5. Rollback = revert parent version only

### Spring Boot Upgrade (within framework)

Handled entirely by platform team in `common.dependencies`. Service teams:

1. Bump `common.service.parent` to framework release that includes new Boot version
2. Run tests — no POM dependency version edits
3. Review framework release notes for behavior changes

## Rollback Strategy

| Scenario | Rollback Action |
|---|---|
| Framework patch regression | Revert parent to previous patch version |
| Spring Boot upgrade issue | Platform releases hotfix framework patch |
| Native build failure | Disable native profile; continue on JVM |

## Data & Schema Migrations

Out of scope for framework v1. Service-owned (Flyway/Liquibase).

## Feature Flag Integration

Framework properties support gradual adoption:

```yaml
framework:
  rest:
    virtual-threads: false          # rollback virtual threads
    legacy-error-format: true       # temporary dual-format (future)
  logging:
    structured: true
    correlation-header: X-Request-Id
```

## Communication Plan

| Event | Channel | Lead Time |
|---|---|---|
| RC available | Slack #platform + email | 2 weeks before GA |
| Breaking change | ADR + migration guide | 1 sprint minimum |
| GA release | Nexus + release notes | — |
| Deprecation notice | Javadoc + changelog | 2 minor versions |

## Validation Checklist (per service migration)

- [ ] Parent POM updated
- [ ] `mvn enforcer:enforce` passes
- [ ] No duplicate logging configuration
- [ ] Correlation ID in logs and response headers
- [ ] OpenAPI spec generates (REST)
- [ ] SOAP WSDL accessible (SOAP)
- [ ] Contract tests pass
- [ ] Load test baseline within 5% (virtual threads)
- [ ] Native build passes (if applicable)
