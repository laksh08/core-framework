# Release Process

## Roles

| Role | Responsibility |
|---|---|
| Platform Lead | Approves GA, owns BOM |
| Framework Maintainers | Merge PRs, cut releases |
| CI/CD System | Build, test, publish, sign |
| Service Champions | Pilot RC in representative services |

## Release Types

| Type | Branch | Version | Frequency |
|---|---|---|---|
| Snapshot | `main` | `X.Y.Z-SNAPSHOT` | Continuous |
| RC | `release/X.Y` | `X.Y.Z-RCn` | As needed |
| GA | `release/X.Y` | `X.Y.Z` | Quarterly target |
| Hotfix | `hotfix/X.Y.Z` | `X.Y.Z+1` | Emergency |

## Pipeline Stages

```mermaid
flowchart LR
  A[PR Merge] --> B[CI Build]
  B --> C[Unit Tests]
  C --> D[Integration Tests]
  D --> E[Native Smoke]
  E --> F[Publish Snapshot]
  
  G[Release Branch] --> H[RC Build]
  H --> I[Pilot Validation]
  I --> J[GA Tag]
  J --> K[Nexus Release Repo]
  K --> L[CHANGELOG + Notes]
```

## Pre-Release Checklist

- [ ] All modules at same `${revision}`
- [ ] `mvn clean verify` passes on Java 25
- [ ] `mvn -Pnative verify` passes on reference services
- [ ] Enforcer: no convergence violations
- [ ] Compatibility matrix updated
- [ ] Migration notes written (if needed)
- [ ] ADRs committed for structural changes
- [ ] Deprecation warnings reviewed
- [ ] Security scan (OWASP) clean or waivers documented

## Version Cut Procedure

```bash
# 1. Create release branch
git checkout -b release/1.0 main

# 2. Set version (flatten resolves on build)
# pom.xml: <revision>1.0.0-RC1</revision>

# 3. Build and deploy RC
mvn clean deploy -Prelease

# 4. Pilot validation (1 week minimum)

# 5. Promote to GA
# <revision>1.0.0</revision>
git tag v1.0.0
mvn clean deploy -Prelease
git checkout main
git merge release/1.0
```

## Artifact Publication

| Repository | Contents |
|---|---|
| Nexus `maven-snapshots` | SNAPSHOT builds from `main` |
| Nexus `maven-releases` | GA and RC (RC in staging until promoted) |

Published artifacts per release:

```
com.enterprise.framework:enterprise-base-framework:pom
com.enterprise.framework:common.dependencies:pom
com.enterprise.framework:common.build.tools:pom
com.enterprise.framework:common.core:jar
com.enterprise.framework:common.logging:jar
com.enterprise.framework:common.core.service:jar
com.enterprise.framework:common.rest.service:jar
com.enterprise.framework:common.soap.service:jar
com.enterprise.framework:common.all:jar (+ classifiers)
com.enterprise.framework:common.service.parent:pom
```

## Signing & Provenance

- GPG sign all release artifacts
- Generate SBOM (CycloneDX) per module — attached to release
- SLSA provenance attestation (org policy)

## Communication

| Artifact | Audience | When |
|---|---|---|
| `CHANGELOG.md` | All developers | GA |
| Migration guide | Affected teams | RC |
| Slack #platform-releases | All | RC + GA |
| Email digest | Tech leads | GA |

## Rollback / Recall

1. Mark Nexus release as bad via yank metadata
2. Publish hotfix patch `X.Y.Z+1`
3. Notify org to avoid bad version
4. Never delete released artifacts from Nexus — yank only

## Hotfix Process

1. Branch from release tag: `hotfix/1.0.1`
2. Minimal fix only — no features
3. Fast-track CI (unit + affected integration)
4. Tag and publish within 24h for P1 security issues

## Post-Release

- Merge release branch to `main`
- Bump `main` to next snapshot: `1.1.0-SNAPSHOT`
- Archive pilot feedback in release ticket
- Update compatibility matrix support lifecycle
