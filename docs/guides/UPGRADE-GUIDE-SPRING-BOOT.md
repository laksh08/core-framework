# Spring Boot Upgrade Guide — Enterprise Base Framework v1.0.0

How Spring Boot upgrades are managed within the Enterprise Base Framework and what service teams need to do.

**Current baseline:** Spring Boot 4.0.6, Spring Framework 7.0.7, Spring Security 7.0.5

---

## Upgrade Ownership Model

```mermaid
graph TD
    subgraph Platform["Platform Team Owns"]
        BOM[common.dependencies BOM]
        BUILD[common.build.tools plugins]
        FW[Framework runtime modules]
        DOCS[Compatibility matrix + migration notes]
    end

    subgraph Services["Service Teams Own"]
        PARENT[Parent POM version bump]
        TESTS[Test suite execution]
        DEPLOY[Staging → production deployment]
    end

    BOM --> PARENT
    BUILD --> PARENT
    FW --> PARENT
    DOCS --> TESTS
    PARENT --> TESTS
    TESTS --> DEPLOY
```

| Layer | Owner | Location |
|---|---|---|
| Spring Boot BOM version | Platform team | `common.dependencies/pom.xml` |
| Java version | Platform team | `common.dependencies`, `common.build.tools` |
| Third-party libs (springdoc, resilience4j) | Platform team | `common.dependencies` |
| Framework public API compatibility | Platform team | All runtime modules |
| Framework auto-configuration updates | Platform team | Runtime modules |
| Service business code | Service teams | Microservice repositories |
| Service test suites | Service teams | Microservice repositories |

**Service teams never edit Spring Boot dependency versions directly.**

---

## How Spring Boot Upgrades Flow

```mermaid
sequenceDiagram
    participant OSS as Spring Boot OSS Release
    participant PT as Platform Team
    participant CD as common.dependencies
    participant CI as Framework CI
    participant RC as RC Release
    participant ST as Service Teams

    OSS->>PT: New Spring Boot version available
    PT->>CD: Bump spring-boot.version property
    PT->>CI: Run full test matrix
    CI-->>PT: Pass / Fail
    PT->>RC: Publish framework RC
    ST->>RC: Pilot in representative services
    ST-->>PT: Feedback
    PT->>ST: Publish GA framework release
    ST->>ST: Bump common.service.parent version
    ST->>ST: Run tests, deploy
```

---

## Upgrade Cadence

| Dependency | Target Cadence | Trigger |
|---|---|---|
| Spring Boot patch (4.0.x) | Within 30 days of OSS release | CVE, bug fixes |
| Spring Boot minor (4.x) | Quarterly evaluation | New features, support window |
| Spring Boot major (4 → 5) | Within 6 months of OSS GA | Spring support policy |
| Spring Framework | Aligned with Boot release | Transitive from Boot BOM |
| Spring Security | Aligned with Boot release | Transitive from Boot BOM |

---

## What Service Teams Do

### For every framework upgrade (including Boot upgrades)

**Step 1:** Read the framework release notes and CHANGELOG.

**Step 2:** Bump parent POM version in your service:

```xml
<parent>
    <groupId>com.enterprise.framework</groupId>
    <artifactId>common.service.parent</artifactId>
    <version>1.0.1</version>  <!-- was 1.0.0 -->
</parent>
```

**Step 3:** Run your full test suite:

```bash
mvn clean verify
```

**Step 4:** Check for deprecation warnings in build output.

**Step 5:** Deploy to staging, run smoke tests, then promote to production.

**That is all.** No POM dependency version edits. No Spring Boot parent changes. No plugin version changes.

---

## What the Platform Team Does

### Patch upgrade (4.0.6 → 4.0.7)

Changes required in exactly two files:

```
common.dependencies/pom.xml    → spring-boot.version property
docs/compatibility-matrix.md   → documentation update
```

No runtime module Java changes expected for patch upgrades.

### Minor upgrade (4.0.x → 4.1.x)

1. Bump `spring-boot.version` in `common.dependencies`
2. Update managed dependency versions affected by Boot BOM change
3. Run full framework CI matrix (unit, integration, native)
4. Update auto-configurations if Spring Boot deprecated/renamed classes
5. Update AOT/native metadata if needed
6. Publish RC → pilot → GA
7. Write migration notes if behavior changes affect services

### Major upgrade (4.x → 5.x)

1. Create `release/2.0` branch (framework major aligns with Boot major)
2. Import new `spring-boot-dependencies` BOM
3. Resolve all deprecated auto-config class renames
4. Update AOT/native metadata for all modules
5. Publish alpha → beta → RC with comprehensive migration guide
6. Maintain `1.x` branch for security patches until org migration complete
7. Coordinate org-wide migration campaign

---

## Single-Point Change Principle

A Spring Boot 4.0.6 → 4.0.7 upgrade requires changes **only** in:

| File | Change |
|---|---|
| `common.dependencies/pom.xml` | `spring-boot.version` property |
| `docs/compatibility-matrix.md` | Version documentation |

Service teams change **one line** — the parent POM version.

---

## Version Alignment

The framework enforces version alignment through the BOM:

| Component | Managed By | Version (v1.0.0) |
|---|---|---|
| `spring-boot-dependencies` | `common.dependencies` | 4.0.6 |
| `spring-framework-bom` | Spring Boot BOM (transitive) | 7.0.7 |
| `spring-security-bom` | `common.dependencies` | 7.0.5 |
| `jackson-bom` | Spring Boot BOM (transitive) | 3.1.2 |
| `micrometer-bom` | Spring Boot BOM (transitive) | 1.16.5 |
| `springdoc-openapi` | `common.dependencies` | 3.0.3 |
| `resilience4j` | `common.dependencies` | (managed) |

**Never override these versions in service POMs.** The Maven Enforcer plugin will flag convergence violations.

---

## Spring Boot 4.0.6 Key Changes (from 3.x)

If migrating from Spring Boot 3.x to the framework (which uses Boot 4.0.6):

| Area | Change | Action |
|---|---|---|
| Jakarta EE | EE 11 | Package names remain `jakarta.*` |
| Spring Framework | 7.x | Check deprecated API usage |
| Spring Security | 7.x | OAuth2 config may need updates |
| Jackson | 3.x primary | Jackson 2 still available via `jackson-2-bom` |
| Virtual threads | Default in framework | Enabled via `framework.rest.virtual-threads-enabled` |
| AOT / Native | Enhanced | Framework ships AOT hints per module |
| `spring.factories` | Removed | Use `AutoConfiguration.imports` |
| `@ApplicationModuleTest` | New in Boot 4 | Use for module slice tests |

---

## Automated Safeguards

The framework CI enforces these checks on every BOM bump:

| Safeguard | Tool | Purpose |
|---|---|---|
| Dependency convergence | Maven Enforcer | No version conflicts |
| Context load tests | `spring-boot-starter-test` | Auto-config compatibility |
| Native smoke | CI `native` profile | AOT regressions |
| OWASP dependency check | CI `security` profile | CVE detection |
| Unit + integration tests | Maven Surefire/Failsafe | Behavior regression |
| Sample service builds | Framework samples | End-to-end validation |

---

## Java Upgrade Strategy

Java upgrades follow the same centralized model:

1. Platform bumps `java.version` in `common.dependencies`
2. Platform updates `maven-compiler-plugin` `--release` in `common.build.tools`
3. Platform runs framework test suite on new JDK in CI
4. Platform publishes framework release **before** mandating org JDK upgrade
5. Service teams adopt JDK via CI image update — no code changes expected

| Java Version | Framework Support |
|---|---|
| 25 | Current (v1.0.0) |
| 21 | Previous LTS (supported via framework branch) |

---

## Rollback Procedure

| Scenario | Action |
|---|---|
| Framework patch with Boot regression | Revert service parent to previous patch version |
| Boot upgrade breaks specific service | Service pins previous framework version while platform prepares hotfix |
| Native build failure after Boot upgrade | Disable `-Pnative` profile; continue on JVM while platform fixes metadata |
| Widespread regression | Platform yanks bad release, publishes hotfix `X.Y.Z+1` |

Rollback for service teams is always a single parent POM version revert.

---

## GraalVM / Native Image

Spring Boot upgrades may affect native image compatibility:

| Concern | Mitigation |
|---|---|
| New Spring classes need reflection hints | Platform updates AOT metadata in framework modules |
| JAXB native support changes | Platform updates SOAP module reachability metadata |
| springdoc AOT processing changes | Platform updates REST module AOT hints |
| Service-specific native failures | Service adds hints in `META-INF/native-image/` |

Track native build status in CI after every Boot upgrade:

```bash
mvn -Pnative native:compile
```

---

## Monitoring After Upgrade

After deploying a service with a new framework (Boot) version:

| Check | How |
|---|---|
| Application starts | Health endpoint returns UP |
| API responses correct | Smoke test critical endpoints |
| Error handling works | Trigger known error conditions |
| Logs formatted correctly | Verify JSON structure and correlation ID |
| OpenAPI generates | `GET /v3/api-docs` (REST) |
| WSDL accessible | `GET /ws/*.wsdl` (SOAP) |
| Performance baseline | Compare load test results (within 5%) |
| No new deprecation warnings | Review CI build logs |

---

## Communication Timeline

| Event | Channel | Lead Time |
|---|---|---|
| Boot upgrade evaluation started | Slack `#platform-releases` | — |
| Framework RC with new Boot version | Slack + email to tech leads | 2 weeks before GA |
| Breaking behavior changes | ADR + migration guide | 1 sprint minimum |
| Framework GA | Nexus + release notes | — |
| Org-wide upgrade campaign | Email + Slack | After GA validation |

---

## FAQ

### Can I use a different Spring Boot version than the framework?

No. The framework BOM enforces a single Boot version. Using a different version causes convergence violations and unsupported behavior.

### Do I need to change my code for Boot patch upgrades?

Not expected. Patch upgrades (4.0.6 → 4.0.7) should require only a parent POM version bump.

### Do I need to change my code for Boot minor upgrades?

Rarely. Review framework release notes. Minor Boot upgrades may deprecate APIs your service uses directly (not through framework abstractions).

### What if my service uses a Spring Boot feature not covered by the framework?

Use the feature with confidence that the Boot version is BOM-managed. If the feature requires configuration not exposed by framework properties, configure it using standard Spring Boot properties. Report gaps to the platform team.

### How do I know which framework version includes which Boot version?

Check `docs/compatibility-matrix.md` or the `common.dependencies/pom.xml` `spring-boot.version` property.

---

## Related Documents

- [docs/future-upgrade-strategy.md](../future-upgrade-strategy.md) — long-term upgrade strategy
- [docs/compatibility-matrix.md](../compatibility-matrix.md) — version compatibility
- [MIGRATION-GUIDE.md](MIGRATION-GUIDE.md) — service migration paths
- [RELEASE-CHECKLIST.md](RELEASE-CHECKLIST.md) — pre-deployment validation
- [docs/adr/0007-version-alignment-with-spring-boot-bom.md](../adr/0007-version-alignment-with-spring-boot-bom.md) — version alignment ADR
