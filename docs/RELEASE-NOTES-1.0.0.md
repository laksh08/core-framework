# Release Notes — Enterprise Base Framework 1.0.0

**Release date:** 2026-07-11  
**Baseline:** Java 25, Spring Boot 4.0.6, Maven 3.9.9

## Highlights

- Complete modular runtime: `common.core`, `common.logging`, `common.core.service`, `common.rest.service`, `common.soap.service`, `common.all`
- Build system: BOM, plugin management, quality gates, native profiles
- Three reference sample microservices
- CI/CD: GitHub Actions, Jenkins, Docker Compose
- Security: OWASP Dependency Check, CycloneDX SBOM, SonarQube configuration

## Modules

| Module | Version | Description |
|---|---|---|
| common.dependencies | 1.0.0 | BOM |
| common.build.tools | 1.0.0 | Plugin management |
| common.core | 1.0.0 | Foundation types |
| common.logging | 1.0.0 | Structured logging |
| common.core.service | 1.0.0 | Domain service layer |
| common.rest.service | 1.0.0 | REST transport |
| common.soap.service | 1.0.0 | SOAP transport |
| common.all | 1.0.0 | Aggregator |
| common.service.parent | 1.0.0 | Microservice parent |

## Breaking Changes

None — initial GA release.

## Migration

See [MIGRATION-GUIDE.md](guides/MIGRATION-GUIDE.md).

## Upgrade

See [UPGRADE-GUIDE.md](UPGRADE-GUIDE.md).
