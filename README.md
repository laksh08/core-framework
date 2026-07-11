# Enterprise Base Framework 1.0.0

A reusable, modular Spring Boot foundation for every microservice in the organization. Version **1.0.0** is the first general-availability release with full runtime modules, sample services, CI/CD pipelines, and comprehensive documentation.

## Technology Baseline

| Technology | Version |
|---|---|
| Java | 25 |
| Spring Boot | 4.0.6 |
| Spring Framework | 7.0.7 |
| Spring Security | 7.0.5 |
| JUnit | 6.0.3 |
| Jakarta EE | 11 |
| OpenAPI | 3.1 |
| Build | Maven 3.9.9 (Wrapper included) |
| Concurrency | Virtual Threads |
| Native | GraalVM / Spring AOT |

## Quick Start

```bash
./mvnw clean install                    # Build entire framework + samples
./mvnw -Psbom package                   # Generate CycloneDX SBOM
./mvnw -Psecurity dependency-check:check # OWASP dependency scan
./mvnw -Pmutation -pl common.core test  # Mutation tests (PIT)
docker compose -f docker/docker-compose.yml up --build
```

## Maven Multi-Module Layout

```
enterprise-base-framework/
├── common.dependencies/       BOM — version alignment
├── common.build.tools/        Quality gates, plugins, build profiles
├── common.core/               Exceptions, validation, request context
├── common.logging/            JSON logging, MDC, correlation, masking
├── common.core.service/       Domain services, validation, outbound clients
├── common.rest.service/       REST, OAuth2, OpenAPI, exception handling
├── common.soap.service/       SOAP, JAXB, WSDL, fault mapping
├── common.all/                One-line aggregator starter
├── common.service.parent/     Parent POM for microservices
├── samples/                   Reference REST, SOAP, provider services
└── benchmarks/                JMH performance benchmarks
```

## Module Dependency Graph

```mermaid
graph TD
    CD[common.dependencies] --> CBT[common.build.tools]
    CBT --> CSP[common.service.parent]
    CC[common.core] --> CL[common.logging]
    CL --> CCS[common.core.service]
    CCS --> CRS[common.rest.service]
    CCS --> CSS[common.soap.service]
    CRS --> CA[common.all]
    CSS --> CA
    CC --> CA
```

## Service Archetypes

| Archetype | Modules | Sample |
|---|---|---|
| REST API | `common.rest.service` | `samples/sample-rest-crud-service` |
| SOAP Provider | `common.soap.service` | `samples/sample-soap-service` |
| Provider Integration | `common.core.service` + transport | `samples/sample-provider-integration-service` |
| Full Stack | `common.all` | All capabilities in one dependency |

## Documentation

### Guides

| Guide | Location |
|---|---|
| REST Service | [docs/guides/HOW-TO-REST-SERVICE.md](docs/guides/HOW-TO-REST-SERVICE.md) |
| SOAP Service | [docs/guides/HOW-TO-SOAP-SERVICE.md](docs/guides/HOW-TO-SOAP-SERVICE.md) |
| Provider Integration | [docs/guides/HOW-TO-PROVIDER-INTEGRATION.md](docs/guides/HOW-TO-PROVIDER-INTEGRATION.md) |
| Migration Guide | [docs/guides/MIGRATION-GUIDE.md](docs/guides/MIGRATION-GUIDE.md) |
| Best Practices | [docs/guides/BEST-PRACTICES.md](docs/guides/BEST-PRACTICES.md) |
| Coding Guidelines | [docs/guides/CODING-GUIDELINES.md](docs/guides/CODING-GUIDELINES.md) |
| Extension Guide | [docs/guides/EXTENSION-GUIDE.md](docs/guides/EXTENSION-GUIDE.md) |
| Customization Guide | [docs/guides/CUSTOMIZATION-GUIDE.md](docs/guides/CUSTOMIZATION-GUIDE.md) |
| Troubleshooting | [docs/guides/TROUBLESHOOTING.md](docs/guides/TROUBLESHOOTING.md) |
| FAQ | [docs/guides/FAQ.md](docs/guides/FAQ.md) |
| Release Checklist | [docs/guides/RELEASE-CHECKLIST.md](docs/guides/RELEASE-CHECKLIST.md) |
| Security Checklist | [docs/guides/SECURITY-CHECKLIST.md](docs/guides/SECURITY-CHECKLIST.md) |
| Spring Boot Upgrade | [docs/guides/UPGRADE-GUIDE-SPRING-BOOT.md](docs/guides/UPGRADE-GUIDE-SPRING-BOOT.md) |

### Architecture

| Document | Location |
|---|---|
| Overview | [docs/architecture/OVERVIEW.md](docs/architecture/OVERVIEW.md) |
| Dependency Graph | [docs/diagrams/MODULE-DEPENDENCIES.md](docs/diagrams/MODULE-DEPENDENCIES.md) |
| Architecture Diagrams | [docs/diagrams/ARCHITECTURE.md](docs/diagrams/ARCHITECTURE.md) |
| ADRs | [docs/adr/](docs/adr/) |
| Release Notes 1.0.0 | [docs/RELEASE-NOTES-1.0.0.md](docs/RELEASE-NOTES-1.0.0.md) |
| Changelog | [CHANGELOG.md](CHANGELOG.md) |

### Module READMEs

Each module has a dedicated README: [common.core](common.core/README.md), [common.logging](common.logging/README.md), [common.core.service](common.core.service/README.md), [common.rest.service](common.rest.service/README.md), [common.soap.service](common.soap.service/README.md), [common.all](common.all/README.md), [common.dependencies](common.dependencies/README.md), [common.build.tools](common.build.tools/README.md), [common.service.parent](common.service.parent/README.md).

## Testing Strategy

| Layer | Tooling |
|---|---|
| Unit tests | JUnit 6, AssertJ, Mockito |
| Integration tests | Spring Boot Test, Failsafe |
| Architecture tests | ArchUnit |
| Mutation tests | PIT (`-Pmutation`) |
| Performance | JMH (`benchmarks/`) |
| Contract / HTTP mocking | WireMock |
| SOAP mocking | Spring WS `MockWebServiceClient` |
| Container tests | TestContainers |

## CI/CD & DevOps

| Asset | Location |
|---|---|
| GitHub Actions | [.github/workflows/ci.yml](.github/workflows/ci.yml) |
| Jenkins | [Jenkinsfile](Jenkinsfile) |
| Docker | [docker/](docker/) |
| SBOM | CycloneDX (`-Psbom`) |
| OWASP | Dependency Check (`-Psecurity`) |
| SonarQube | [sonar-project.properties](sonar-project.properties) |
| Renovate | [renovate.json](renovate.json) |
| Dependabot | [.github/dependabot.yml](.github/dependabot.yml) |

## Coordinates

| Property | Value |
|---|---|
| `groupId` | `com.enterprise.framework` |
| Version | `1.0.0` |
| Java package | `com.enterprise.framework` |

## Status

**Release 1.0.0 — General Availability**

All runtime modules, sample projects, documentation, and CI/CD pipelines are complete and verified with `./mvnw clean install`.
