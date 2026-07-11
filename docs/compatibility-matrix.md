# Compatibility Matrix

## Platform Baseline (v1.0.0)

| Component | Version | Notes |
|---|---|---|
| Java | 25 | LTS target; `--release 25` |
| Spring Boot | 4.0.6 | Parent + BOM import |
| Spring Framework | 7.0.x | Transitive from Boot |
| Spring Security | 7.0.x | Optional in transport modules |
| Jakarta EE | 11 | Servlet, Validation, XML Binding |
| Jakarta Servlet | 6.1 | Via Spring Boot 4 |
| Jakarta Validation | 3.1 | API only in common.core |
| Jakarta XML Binding | 4.0 | common.soap.service |
| OpenAPI | 3.1 | springdoc-openapi |
| Jackson | 2.19.x | Managed by Spring Boot BOM |
| GraalVM | 24.x+ | Native image profile |
| Maven | 3.9.9+ | Build requirement |

## Module ↔ Java Feature Matrix

| Feature | common.core | common.logging | common.core.service | common.rest | common.soap |
|---|---|---|---|---|---|
| Virtual Threads | — | — | — | ✅ default | — |
| Spring AOT | ✅ hints | ✅ | ✅ | ✅ | ✅ JAXB |
| Native Image | ✅ | ✅ | ✅ | ✅ | ⚠️ JAXB metadata |
| Records / Sealed | ✅ recommended | ✅ | ✅ | ✅ | ✅ |
| Pattern Matching | ✅ | — | — | — | — |

## Service Archetype Compatibility

| Archetype | Required Modules | Verified With |
|---|---|---|
| REST API | `common.rest.service` | Tomcat, virtual threads, OpenAPI UI |
| SOAP Provider | `common.soap.service` | Spring-WS, JAXB marshalling |
| SOAP Consumer | `common.soap.service` | `WebServiceTemplate` |
| Headless Worker | `common.core.service` | `@Scheduled`, messaging (future) |
| Provider Integration | `common.core.service` + transport | Resilience4j, outbound clients |
| Native REST | `common.rest.service` + `-Pnative` | GraalVM CE/EE |
| Native SOAP | `common.soap.service` + `-Pnative` | Extended reachability metadata |

## Spring Boot 4.0.6 Managed Dependencies (Key)

| Dependency | Version Source | Override Allowed |
|---|---|---|
| `spring-boot-starter-web` | Spring Boot BOM | No |
| `spring-boot-starter-security` | Spring Boot BOM | No |
| `spring-boot-starter-web-services` | Spring Boot BOM | No |
| `jackson-databind` | Spring Boot BOM | No |
| `micrometer-core` | Spring Boot BOM | No |
| `springdoc-openapi` | common.dependencies | Platform team only |
| `resilience4j` | common.dependencies | Platform team only |

## Known Constraints

| Constraint | Impact | Mitigation |
|---|---|---|
| JAXB native reflection | SOAP native builds | Dedicated reachability metadata in soap module |
| synchronized blocks in JDBC drivers | Virtual thread pinning | Document driver versions; use virtual-thread-friendly drivers |
| springdoc + native | AOT processing | Pre-compute OpenAPI at build time |
| WS-Security + native | Larger metadata set | Optional profile `soap-ws-security` |

## Test Matrix (CI per Release)

| Scenario | JDK | Profile | Status Gate |
|---|---|---|---|
| Unit tests all modules | 25 | default | Required |
| Integration REST sample | 25 | default | Required |
| Integration SOAP sample | 25 | default | Required |
| Native REST sample | 25 | native | Required |
| Native SOAP sample | 25 | native | Advisory (v1.0) |
| SB upgrade smoke | 25 | default | Required on BOM bump |

## Browser / Client Compatibility (REST)

| Client | OpenAPI 3.1 | JSON API Envelope |
|---|---|---|
| Standard HTTP clients | N/A | ✅ |
| Swagger UI (springdoc) | ✅ | ✅ |
| Generated clients (openapi-generator) | ✅ | Configurable |

## Support Lifecycle

| Framework Version | Support Status | End of Support |
|---|---|---|
| 1.0.x | Active | TBD after 1.1.0 GA |
| 0.x (pre-GA) | None | N/A |
