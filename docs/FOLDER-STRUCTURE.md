# Complete Repository Folder Structure

```
enterprise-base-framework/
│
├── pom.xml                                          # Root aggregator POM
├── README.md
│
├── docs/
│   ├── architecture/
│   │   ├── OVERVIEW.md
│   │   ├── DEPENDENCY-GRAPH.md
│   │   ├── SEQUENCE-DIAGRAMS.md
│   │   └── modules/
│   │       ├── common-dependencies.md
│   │       ├── common-build-tools.md
│   │       ├── common-all.md
│   │       ├── common-core.md
│   │       ├── common-core-service.md
│   │       ├── common-logging.md
│   │       ├── common-rest-service.md
│   │       ├── common-soap-service.md
│   │       └── common-service-parent.md
│   ├── adr/
│   │   ├── 0001-record-architecture-decisions.md
│   │   ├── 0002-modular-bom-architecture.md
│   │   ├── 0003-separation-of-rest-and-soap.md
│   │   ├── 0004-virtual-threads-by-default.md
│   │   ├── 0005-graalvm-native-image-support.md
│   │   ├── 0006-spi-extension-model.md
│   │   └── 0007-version-alignment-with-spring-boot-bom.md
│   ├── compatibility-matrix.md
│   ├── coding-standards.md
│   ├── future-upgrade-strategy.md
│   ├── migration-strategy.md
│   ├── naming-standards.md
│   ├── release-process.md
│   └── versioning-strategy.md
│
├── common.dependencies/
│   ├── pom.xml
│   └── STRUCTURE.md
│
├── common.build.tools/
│   ├── pom.xml
│   ├── src/main/resources/checkstyle/
│   │   └── enterprise-checkstyle.xml
│   └── STRUCTURE.md
│
├── common.core/
│   ├── pom.xml
│   ├── STRUCTURE.md
│   └── src/
│       ├── main/java/com/enterprise/framework/core/
│       │   ├── annotation/
│       │   ├── config/
│       │   ├── exception/
│       │   ├── model/
│       │   ├── spi/
│       │   └── util/
│       ├── main/resources/META-INF/
│       │   ├── spring/
│       │   └── services/
│       └── test/java/
│
├── common.logging/
│   ├── pom.xml
│   ├── STRUCTURE.md
│   └── src/
│       ├── main/java/com/enterprise/framework/logging/
│       │   ├── config/
│       │   ├── correlation/
│       │   ├── json/
│       │   ├── masking/
│       │   └── mdc/
│       ├── main/resources/
│       └── test/java/
│
├── common.core.service/
│   ├── pom.xml
│   ├── STRUCTURE.md
│   └── src/
│       ├── main/java/com/enterprise/framework/service/
│       │   ├── base/
│       │   ├── config/
│       │   ├── event/
│       │   ├── integration/
│       │   ├── mapper/
│       │   └── resilience/
│       ├── main/resources/META-INF/
│       └── test/java/
│
├── common.rest.service/
│   ├── pom.xml
│   ├── STRUCTURE.md
│   └── src/
│       ├── main/java/com/enterprise/framework/rest/
│       │   ├── api/
│       │   ├── config/
│       │   ├── controller/
│       │   ├── exception/
│       │   ├── filter/
│       │   ├── openapi/
│       │   ├── security/
│       │   ├── serialization/
│       │   └── threading/
│       ├── main/resources/META-INF/
│       └── test/java/
│
├── common.soap.service/
│   ├── pom.xml
│   ├── STRUCTURE.md
│   └── src/
│       ├── main/java/com/enterprise/framework/soap/
│       │   ├── client/
│       │   ├── config/
│       │   ├── endpoint/
│       │   ├── fault/
│       │   ├── interceptor/
│       │   ├── jaxb/
│       │   └── wsdl/
│       ├── main/resources/META-INF/
│       └── test/java/
│
├── common.all/
│   ├── pom.xml
│   ├── STRUCTURE.md
│   └── src/
│       ├── main/java/com/enterprise/framework/all/config/
│       ├── main/resources/META-INF/spring/
│       └── test/java/
│
└── common.service.parent/
    ├── pom.xml
    └── STRUCTURE.md
```

## Root Aggregator POM Modules (Planned)

```xml
<modules>
    <module>common.dependencies</module>
    <module>common.build.tools</module>
    <module>common.core</module>
    <module>common.logging</module>
    <module>common.core.service</module>
    <module>common.rest.service</module>
    <module>common.soap.service</module>
    <module>common.all</module>
    <module>common.service.parent</module>
</modules>
```

## Build Order

Maven Reactor resolves order automatically via dependency graph:

1. `common.dependencies`
2. `common.build.tools`
3. `common.core`
4. `common.logging`
5. `common.core.service`
6. `common.rest.service` + `common.soap.service` (parallel)
7. `common.all`
8. `common.service.parent`
