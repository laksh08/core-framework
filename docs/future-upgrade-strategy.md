# Future Upgrade Strategy

## Objective

Minimize organizational effort when upgrading Java, Spring Boot, Spring Framework, or Spring Security by centralizing change and automating validation.

## Upgrade Ownership

| Layer | Owner | Location |
|---|---|---|
| Java version | Platform team | `common.build.tools`, `common.dependencies` |
| Spring Boot BOM | Platform team | `common.dependencies` |
| Third-party libs (springdoc, resilience4j) | Platform team | `common.dependencies` |
| Framework public API | Platform team | All runtime modules |
| Service business code | Service teams | Microservice repos |

## Upgrade Cadence

| Dependency | Target Cadence | Trigger |
|---|---|---|
| Spring Boot patch | Within 30 days of OSS release | CVE, bug fixes |
| Spring Boot minor | Quarterly evaluation | New features, support window |
| Spring Boot major | Within 6 months of OSS GA | Spring support policy |
| Java (LTS) | Evaluate on LTS + 6 months | Org JDK policy |
| GraalVM | Align with Spring Boot native support | Native profile CI |

## Upgrade Process (Platform Team)

```mermaid
flowchart TD
    A[Spring Boot Release] --> B[Bump common.dependencies]
    B --> C[Update compatibility matrix]
    C --> D[Run full CI matrix]
    D --> E{Pass?}
    E -->|No| F[Fix framework + metadata]
    F --> D
    E -->|Yes| G[Publish RC framework]
    G --> H[Pilot 3 representative services]
    H --> I{Pass?}
    I -->|No| F
    I -->|Yes| J[GA + migration notes]
    J --> K[Org-wide parent bump campaign]
```

## Single-Point Change Principle

A Spring Boot 4.0.6 → 4.0.7 upgrade requires changes **only** in:

```
common.dependencies/pom.xml    → spring-boot.version property
docs/compatibility-matrix.md   → documentation
```

No runtime module Java changes expected for patch upgrades.

## Automated Safeguards

| Safeguard | Tool | Purpose |
|---|---|---|
| Dependency convergence | Maven Enforcer | No version conflicts |
| API compatibility | japicmp (future) | Detect binary breaks |
| Native smoke | CI `native` profile | AOT regressions |
| Spring Boot compatibility verifier | spring-boot-starter-test | Context load tests |
| OWASP dependency check | CI `ci` profile | CVE detection |

## Java Upgrade Strategy

1. Bump `java.version` in `common.dependencies`
2. Update `maven-compiler-plugin` `--release` in `common.build.tools`
3. Run framework test suite on new JDK in CI
4. Publish framework release **before** mandating org JDK upgrade
5. Service teams adopt JDK via CI image update — no code changes expected

## Spring Boot Major Upgrade Strategy (4 → 5)

1. Create `release/2.0` branch (framework major = Boot major)
2. Import new `spring-boot-dependencies` BOM
3. Resolve deprecated auto-config class renames
4. Update AOT/native metadata for all modules
5. Publish alpha → beta → RC with migration guide
6. Maintain `1.x` branch for security patches until org migration complete

## GraalVM / Native Evolution

- Track Spring Boot native documentation per release
- Maintain reference native services (REST + SOAP)
- Automate reachability metadata generation where possible (`native-image-agent`)
- Flag libraries incompatible with native in compatibility matrix

## Risk Mitigation

| Risk | Mitigation |
|---|---|
| Transitive breaking change in Spring | Lock BOM import; no overrides |
| SPI breaking change impact | japicmp + deprecation cycle |
| Native metadata drift | CI native build gate |
| Virtual thread pinning regression | Load test in RC phase |
| Org-wide upgrade fatigue | Parent POM one-line bump |

## Long-Term Modularization

Future transport modules (not v1):

- `common.messaging.service` (Kafka/Rabbit)
- `common.graphql.service`
- `common.grpc.service`

Each follows ADR-0002 pattern: sibling to REST/SOAP, depends on `common.core.service` only.

## Success Metrics

| Metric | Target |
|---|---|
| Platform upgrade PRs touching runtime Java | < 5% of patch upgrades |
| Service upgrade effort | Parent version bump only |
| RC to GA defects | < 3 P1 issues |
| Native build success rate | > 95% of REST services |
