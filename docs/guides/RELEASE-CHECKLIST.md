# Release Checklist — Enterprise Base Framework v1.0.0

Pre-deployment and pre-release checklists for services and framework releases.

---

## Service Deployment Checklist

Complete before deploying any microservice to staging or production.

### Build and Dependencies

- [ ] Parent POM is `com.enterprise.framework:common.service.parent:1.0.0` (or current GA)
- [ ] Correct transport module selected (`common.rest.service`, `common.soap.service`, or `common.core.service`)
- [ ] No `common.all` dependency (unless ADR-approved)
- [ ] No hardcoded dependency versions in service POM
- [ ] `mvn clean verify` passes locally
- [ ] `mvn enforcer:enforce` passes — no convergence violations
- [ ] `mvn dependency:tree` reviewed — no unexpected transitive dependencies
- [ ] `mvn checkstyle:check` passes
- [ ] `mvn pmd:check` passes (if quality gates enabled)
- [ ] SpotBugs reports no high-priority issues

### Code Quality

- [ ] Unit tests pass with ≥ 80% line coverage on domain layer
- [ ] Integration tests pass (`@SpringBootTest`)
- [ ] Provider clients tested with WireMock (no live provider dependencies in CI)
- [ ] ArchUnit architecture tests pass (if configured)
- [ ] No `System.out.println` in production code
- [ ] No field `@Autowired` injection
- [ ] Javadoc on public API endpoints

### Configuration

- [ ] `spring.application.name` set
- [ ] `logging.framework.service-name` matches application name
- [ ] `logging.framework.json-logging-enabled: true` for staging/production
- [ ] `logging.framework.masking.enabled: true` for staging/production
- [ ] Framework property namespaces used (not ad-hoc properties for framework concerns)
- [ ] Environment-specific config in profiles (`application-staging.yml`, `application-production.yml`)
- [ ] No secrets in source control — use secrets manager or environment variables
- [ ] Production security enabled (`framework.rest.security.enabled: true`)

### Observability

- [ ] Correlation ID propagates through logs (`correlationId` field in JSON output)
- [ ] Correlation ID returned in REST response `meta` block
- [ ] Health endpoint accessible: `GET /actuator/health`
- [ ] Log level appropriate for environment (INFO in production, DEBUG only if needed)
- [ ] Sensitive fields masked in logs (password, SSN, card numbers, tokens)

### API Contract (REST Services)

- [ ] All endpoints return `ApiResponse<T>` envelope
- [ ] Error responses use `ApiErrorResponse` format
- [ ] OpenAPI spec generates: `GET /v3/api-docs`
- [ ] Swagger UI accessible (if enabled for environment)
- [ ] API versioned via URL path (`/api/v1/...`)
- [ ] Controllers extend `BaseRestController`
- [ ] Controllers annotated with `@BaseRestEndpoint`

### API Contract (SOAP Services)

- [ ] WSDL accessible at configured location
- [ ] JAXB packages registered in `soap.framework.jaxb-packages`
- [ ] SOAP faults mapped via `SoapFaultMapper` (default or custom)
- [ ] Payload logging masking enabled (`soap.framework.logging.mask-payload: true`)

### Provider Integration

- [ ] Provider URLs externalized in configuration (not hardcoded)
- [ ] Timeouts configured (connect and read)
- [ ] Provider failures wrapped in `ProviderException`
- [ ] Circuit breaker configured for critical providers
- [ ] Retry policy configured where appropriate

### Security

- [ ] Complete [SECURITY-CHECKLIST.md](SECURITY-CHECKLIST.md)
- [ ] OWASP dependency check passes: `mvn -Psecurity verify`
- [ ] SBOM generated: `mvn -Psbom package`
- [ ] No known CVEs at CVSS ≥ 9 (or waivers documented)

### Performance

- [ ] Load test baseline established
- [ ] Virtual threads enabled (or disabled with documented justification)
- [ ] No thread pinning detected (`-Djdk.tracePinnedThreads=full`)
- [ ] Database connection pool sized appropriately

### Deployment

- [ ] Docker image builds successfully (if containerized)
- [ ] Container runs as non-root user
- [ ] Health check configured in orchestrator (Kubernetes/Docker)
- [ ] Resource limits set (CPU, memory)
- [ ] Rollback plan documented (revert to previous image/version)
- [ ] Deployment runbook updated

---

## Framework Release Checklist (Platform Team)

Complete before cutting a framework GA release.

### Pre-Release

- [ ] All modules at same `${revision}` version
- [ ] `mvn clean verify` passes on Java 25
- [ ] All unit tests pass across all modules
- [ ] Integration tests pass on all sample services
- [ ] `mvn -Pnative verify` passes on reference REST service
- [ ] `mvn -Pnative verify` passes on reference SOAP service (advisory for v1.0)
- [ ] Maven Enforcer: no convergence violations
- [ ] Checkstyle, PMD, SpotBugs pass on all modules
- [ ] JaCoCo coverage ≥ 80% on all runtime modules

### Documentation

- [ ] `CHANGELOG.md` updated with all changes
- [ ] Release notes written (`docs/RELEASE-NOTES-X.Y.Z.md`)
- [ ] Migration guide updated (if breaking changes)
- [ ] Compatibility matrix updated (`docs/compatibility-matrix.md`)
- [ ] ADRs committed for structural changes
- [ ] Deprecation warnings reviewed and documented
- [ ] Sample services updated and verified

### Security

- [ ] OWASP dependency check clean (or waivers documented)
- [ ] CycloneDX SBOM generated for all modules
- [ ] No known CVEs at CVSS ≥ 9 in dependency tree
- [ ] Security scan results reviewed by security team

### Release Process

- [ ] Release branch created: `release/X.Y`
- [ ] RC published to Nexus: `X.Y.Z-RCn`
- [ ] Pilot validation completed (minimum 1 week, 3 representative services)
- [ ] Pilot feedback addressed
- [ ] GA version tagged: `vX.Y.Z`
- [ ] GA artifacts published to Nexus releases repository
- [ ] GPG signatures verified on all artifacts
- [ ] SLSA provenance attestation generated (org policy)

### Communication

- [ ] Slack `#platform-releases` announcement (RC and GA)
- [ ] Email digest to tech leads (GA)
- [ ] Migration guide distributed (if breaking changes)
- [ ] JIRA release ticket updated and closed

### Post-Release

- [ ] Release branch merged to `main`
- [ ] `main` bumped to next snapshot version (`X.Y+1.0-SNAPSHOT`)
- [ ] Pilot feedback archived in release ticket
- [ ] Compatibility matrix support lifecycle updated
- [ ] Previous release branch maintained for hotfixes (if applicable)

---

## Hotfix Release Checklist

For emergency patches (`X.Y.Z+1`):

- [ ] Branch created from release tag: `hotfix/X.Y.Z`
- [ ] Minimal fix only — no features
- [ ] Root cause identified and documented
- [ ] Unit tests added for the fix
- [ ] Affected integration tests pass
- [ ] Fast-track CI completed
- [ ] Tagged and published within 24h for P1 security issues
- [ ] Affected services notified immediately
- [ ] Merged back to `main` and release branch

---

## Rollback Checklist

If a deployment must be rolled back:

- [ ] Identify rollback target version (previous GA or last known good)
- [ ] Revert parent POM version (services) or redeploy previous image
- [ ] Verify health endpoint returns UP
- [ ] Verify critical API paths respond correctly
- [ ] Verify logs show expected correlation ID format
- [ ] Notify stakeholders of rollback
- [ ] Create incident ticket with root cause analysis
- [ ] Plan fix-forward or hotfix

---

## Related Documents

- [SECURITY-CHECKLIST.md](SECURITY-CHECKLIST.md) — security review
- [docs/release-process.md](../release-process.md) — platform release process
- [MIGRATION-GUIDE.md](MIGRATION-GUIDE.md) — migration validation
- [BEST-PRACTICES.md](BEST-PRACTICES.md) — architectural recommendations
