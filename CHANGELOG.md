# Changelog

All notable changes to the Enterprise Base Framework are documented in this file.

The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and the project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0] - 2026-07-11

### Added

- Initial GA release of modular Spring Boot 4 foundation
- Runtime modules: `common.core`, `common.logging`, `common.core.service`, `common.rest.service`, `common.soap.service`, `common.all`
- Build modules: `common.dependencies`, `common.build.tools`, `common.service.parent`
- Sample projects: REST CRUD, SOAP, Provider Integration
- Comprehensive documentation under `docs/guides/` and `docs/diagrams/`
- CI/CD: GitHub Actions, Jenkins, Docker Compose, SBOM, OWASP Dependency Check
- Testing: unit, integration, ArchUnit, WireMock, TestContainers, JMH benchmarks, PIT mutation profile
- Maven Wrapper 3.9.9

### Technology baseline

- Java 25
- Spring Boot 4.0.6
- JUnit 6.0.3
- Micrometer 1.16.5

[1.0.0]: https://github.com/laksh08/core-framework/releases/tag/v1.0.0
