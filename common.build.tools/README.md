# Enterprise Framework Build Tools

Centralized Maven plugin management, quality gates, code formatting rules, and build profiles for all organizational microservices.

## Module Hierarchy

```
spring-boot-starter-parent 4.0.6
    └── common.dependencies          (BOM — all dependency versions)
            └── common.build.tools   (plugin management + quality configs)
                    └── common.service.parent  (microservice parent)
                            └── your-service
```

## Quick Reference

| Goal | Command |
|---|---|
| Build framework | `mvn clean install` |
| Build with CI gates | `mvn clean verify -Pci` |
| Format code + sort POM | `mvn -Pformat formatter:format sortpom:sort` |
| Native image | `mvn -Pnative package` |
| AOT only | `mvn -Paot package` |
| Quality reports | `mvn verify` → `target/reports/` |

## Quality Gate Policy

| Tool | Fail Build On | Ignore |
|---|---|---|
| **PMD** | Priority 1–3 (High, Critical, Medium) | Priority 4–5 (Low) |
| **SpotBugs** | `Medium` threshold and above (High/Medium) | Low priority |
| **Checkstyle** | `severity=error` violations only | Warnings (`failsOnWarning=false`) |
| **JaCoCo** | Coverage below `${quality.jacoco.line.coverage.minimum}` | — |

HTML reports are generated under `${project.build.directory}/reports/`:

| Report | Path |
|---|---|
| PMD | `reports/pmd/pmd.html` |
| SpotBugs | `reports/spotbugs/spotbugs.html` |
| Checkstyle | `reports/checkstyle/checkstyle-report.html` |
| JaCoCo | `reports/jacoco/index.html` |

---

## Plugin Reference

### maven-compiler-plugin

Compiles Java sources with `--release 25`, `-parameters` for Spring reflection, and `-Xlint:all`.

**Annotation processors** (pre-configured):

- Lombok
- MapStruct
- Spring Boot Configuration Processor

```xml
<!-- Inherited automatically — no configuration required -->
```

---

### maven-surefire-plugin

Runs **unit tests** matching `*Test.java` / `*Tests.java`. Excludes `*IT.java` and `*IntegrationTest.java`.

| Setting | Value |
|---|---|
| JVM arg | `@{argLine}` (JaCoCo agent) + dynamic agent loading |
| Module path | Disabled (`useModulePath=false`) |

---

### maven-failsafe-plugin

Runs **integration tests** matching `*IT.java` / `*IntegrationTest.java`. Bound to `integration-test` and `verify` phases.

---

### flatten-maven-plugin

Resolves CI-friendly `${revision}` placeholders in published POMs.

| Setting | Value |
|---|---|
| Mode | `resolveCiFriendliesOnly` |
| Phases | `process-resources` (flatten), `clean` (clean) |

---

### maven-enforcer-plugin

Enforces build standards on every module (active in `ci` profile and service parent).

| Rule | Requirement |
|---|---|
| `requireMavenVersion` | ≥ 3.9.9 |
| `requireJavaVersion` | ≥ 25 |
| `dependencyConvergence` | No version conflicts |
| `banDuplicatePomDependencyVersions` | No duplicate version declarations |
| `requirePluginVersions` | All plugins must have versions |

---

### versions-maven-plugin

Audits dependency and plugin updates. Does **not** allow major version bumps or snapshots by default.

```bash
mvn versions:display-dependency-updates
mvn versions:display-plugin-updates
mvn versions:display-property-updates
```

---

### maven-dependency-plugin

Analyzes dependency tree, copies/unpacks artifacts. Used by `common.service.parent` to unpack the `build-config` JAR containing quality rule files.

```bash
mvn dependency:tree
mvn dependency:analyze
```

---

### maven-source-plugin

Attaches `-sources.jar` to every release artifact for IDE navigation and Maven Central requirements.

---

### maven-javadoc-plugin

Generates Javadoc with `doclint=all,-missing`. Does not fail the build on Javadoc errors (`failOnError=false`) to avoid blocking SNAPSHOT builds.

---

### maven-jar-plugin

Creates JAR artifacts with implementation and specification entries in the manifest.

---

### maven-resources-plugin

Copies and filters resources with UTF-8 encoding.

---

### jacoco-maven-plugin

Code coverage via JaCoCo agent injected into Surefire and Failsafe.

| Execution | Phase | Goal |
|---|---|---|
| `jacoco-prepare-agent` | default | `prepare-agent` |
| `jacoco-prepare-agent-integration` | default | `prepare-agent-integration` |
| `jacoco-report` | verify | `report` → HTML |
| `jacoco-report-integration` | verify | `report-integration` |
| `jacoco-check` | verify | `check` (coverage threshold) |

---

### maven-pmd-plugin

Static analysis for code smells, bugs, and security issues using PMD 7.

| Setting | Value |
|---|---|
| Ruleset | `pmd/pmd.xml` |
| `minimumPriority` | `3` (fail on High/Critical/Medium) |
| `failOnViolation` | `true` |
| HTML report | `reports/pmd/pmd.html` |

```bash
mvn pmd:check pmd:pmd
```

---

### spotbugs-maven-plugin

Bytecode analysis for bug patterns using SpotBugs 4.9.

| Setting | Value |
|---|---|
| `effort` | `Max` |
| `threshold` | `Medium` (fail on Medium and High) |
| `failOnError` | `true` |
| Exclude filter | `spotbugs/spotbugs.xml` |
| HTML report | `reports/spotbugs/spotbugs.html` |

```bash
mvn spotbugs:check spotbugs:spotbugs
```

---

### maven-checkstyle-plugin

Style and convention enforcement using Checkstyle 10.

| Setting | Value |
|---|---|
| Config | `checkstyle/checkstyle.xml` |
| Suppressions | `checkstyle/suppressions.xml` |
| `failsOnError` | `true` |
| `failsOnWarning` | `false` (warnings ignored) |
| HTML report | Generated via XSLT → `reports/checkstyle/checkstyle-report.html` |

Key enforced rules:

- No `System.out` / `printStackTrace()`
- 120-character line limit
- No star imports
- Standard naming conventions

```bash
mvn checkstyle:check checkstyle:checkstyle
```

---

### formatter-maven-plugin

Applies Eclipse formatter rules from `formatter/formatter.xml`.

| Setting | Value |
|---|---|
| Line ending | LF |
| Line width | 120 |
| Indent | 4 spaces |

```bash
# Check formatting
mvn formatter:validate

# Apply formatting (format profile)
mvn -Pformat formatter:format
```

---

### sortpom-maven-plugin

Sorts POM elements for consistent diffs and reduced merge conflicts.

| Setting | Value |
|---|---|
| Sort order | `recommended_2008_06` |
| Dependencies | `scope,groupId,artifactId` |
| Indent | 4 spaces |

```bash
mvn sortpom:sort
```

---

### duplicate-finder-maven-plugin

Detects duplicate classes and resources on the classpath. Active in `ci` profile.

| Setting | Value |
|---|---|
| `failBuildInCaseOfConflict` | `true` |
| `failBuildInCaseOfDifferentContentConflict` | `true` |
| `checkTestClasspath` | `false` |

---

### build-helper-maven-plugin

Utility plugin for adding extra source roots, timestamp properties, and parsed versions. Available for service-specific extensions.

```bash
mvn build-helper:parse-version
mvn build-helper:add-source
```

---

### maven-antrun-plugin

Used internally to transform Checkstyle XML output to HTML via Saxon XSLT (`checkstyle-to-html.xsl`).

---

### spring-boot-maven-plugin

Repackages executable JARs, runs Spring Boot applications, and processes AOT metadata.

```bash
mvn spring-boot:run
mvn spring-boot:repackage
```

---

### native-maven-plugin

GraalVM native image compilation. Active in `native` profile.

```bash
mvn -Pnative package
```

---

### maven-assembly-plugin

Packages build configuration files (checkstyle, PMD, SpotBugs, formatter, sortpom) into a `build-config` classified JAR published alongside `common.build.tools`.

Microservices unpack this JAR during `initialize` phase via `common.service.parent`.

---

## Configuration Files

| File | Purpose |
|---|---|
| `checkstyle/checkstyle.xml` | Checkstyle rules |
| `checkstyle/suppressions.xml` | Per-file/rule suppressions |
| `checkstyle/checkstyle-to-html.xsl` | HTML report transformation |
| `pmd/pmd.xml` | PMD ruleset |
| `spotbugs/spotbugs.xml` | SpotBugs exclude filter |
| `formatter/formatter.xml` | Eclipse Java formatter profile |
| `sortpom/sortpom.xml` | SortPOM reference configuration |

---

## Maven Profiles

| Profile | ID | Purpose |
|---|---|---|
| Quality gates | `quality` | PMD, SpotBugs, Checkstyle, JaCoCo (default) |
| CI | `ci` | Enforcer + duplicate finder |
| Native | `native` | GraalVM native image compile |
| AOT | `aot` | Spring AOT processing only |
| Format | `format` | Apply formatter + sort POM |
| Framework reactor | `framework-reactor` | Use source-tree configs (auto-activated) |
| Microservice | `microservice` | Enable quality + unpack configs (auto on `src/main/java`) |

---

## Property Reference

All version properties are defined in `common.dependencies`. Key build properties:

| Property | Default | Description |
|---|---|---|
| `revision` | `1.0.0-SNAPSHOT` | Framework version (CI-friendly) |
| `java.version` | `25` | Java release |
| `enterprise.quality.skip` | `false` (services) | Skip quality plugins |
| `quality.pmd.minimum.priority` | `3` | PMD fail threshold |
| `quality.spotbugs.threshold` | `Medium` | SpotBugs fail threshold |
| `quality.checkstyle.fails.on.warning` | `false` | Ignore checkstyle warnings |
| `enterprise.reports.dir` | `target/reports` | HTML report output |

---

## Microservice Usage

```xml
<parent>
    <groupId>com.enterprise.framework</groupId>
    <artifactId>common.service.parent</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</parent>

<artifactId>order-service</artifactId>

<dependencies>
    <dependency>
        <groupId>com.enterprise.framework</groupId>
        <artifactId>common.rest.service</artifactId>
    </dependency>
</dependencies>
```

No dependency versions required — all managed by `common.dependencies` BOM.

---

## Upgrading Versions

1. Edit version properties in `common.dependencies/pom.xml`
2. Run `mvn clean install` on the framework
3. Bump parent version in microservices
4. Run `mvn versions:display-dependency-updates` to audit

**Never** override managed versions in service POMs without platform team approval.
