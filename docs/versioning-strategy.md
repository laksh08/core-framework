# Versioning Strategy

## Principles

1. **Semantic Versioning 2.0.0** for all `com.enterprise.framework` artifacts
2. **Lockstep internal versioning** — all modules share `${revision}` (e.g., `1.2.0`)
3. **Spring Boot alignment** — framework major version tracks Spring Boot major (framework `4.x` ↔ Spring Boot `4.x`)
4. **No independent module versions** — prevents dependency hell between `common.core` 1.2 and `common.rest.service` 1.3

## Version Format

```
MAJOR.MINOR.PATCH[-QUALIFIER]

Examples:
  1.0.0-SNAPSHOT    # development
  1.0.0-RC1         # release candidate
  1.0.0             # general availability
  1.0.1             # patch (bugfix, dep patch bump)
  2.0.0             # breaking API or Spring Boot major
```

## What Constitutes a Version Bump

| Change Type | Bump | Example |
|---|---|---|
| SPI interface method added (default impl provided) | MINOR | New `CorrelationIdContributor` hook |
| SPI interface method removed/changed | MAJOR | Rename `ServiceExceptionMapper.map()` |
| New module | MINOR | `common.messaging.service` (future) |
| Spring Boot patch bump (4.0.6 → 4.0.7) | PATCH | Centralized in BOM |
| Spring Boot minor (4.0 → 4.1) | MINOR | After compatibility validation |
| Spring Boot major (4.x → 5.x) | MAJOR | New framework major line |
| Internal refactor, no API change | PATCH | Implementation-only |
| Deprecated API added | MINOR | `@Deprecated(forRemoval=true)` |
| Deprecated API removed | MAJOR | After 2 minor deprecation cycle |

## CI-Friendly Versioning

Use `${revision}` property + `flatten-maven-plugin`:

```xml
<version>${revision}</version>
<properties>
    <revision>1.0.0-SNAPSHOT</revision>
</properties>
```

Released artifacts are flattened to concrete versions in Nexus.

## Consumer Version Declaration

Microservices inherit version via parent only:

```xml
<parent>
    <groupId>com.enterprise.framework</groupId>
    <artifactId>common.service.parent</artifactId>
    <version>1.2.0</version>
</parent>
```

Individual framework module dependencies **omit version** — resolved from BOM.

## Branching Model

| Branch | Version | Purpose |
|---|---|---|
| `main` | `X.Y.Z-SNAPSHOT` | Integration |
| `release/X.Y` | `X.Y.Z-RCn` → `X.Y.Z` | Stabilization |
| `hotfix/X.Y.Z` | `X.Y.Z+1` | Emergency patch |

## Deprecation Policy

- Deprecate for minimum **2 minor releases** before removal
- Javadoc `@deprecated` with replacement guidance
- Migration notes in `docs/migration-strategy.md`
- Bytecode `@Deprecated(forRemoval=true, since="X.Y")`

## Alignment with Spring Boot

| Framework Version | Spring Boot | Java |
|---|---|---|
| 1.0.x | 4.0.6 | 25 |
| 1.1.x (planned) | 4.1.x | 25 |
| 2.0.x (planned) | 5.0.x | TBD |
