# common.logging — Planned Structure

```
common.logging/
├── pom.xml
├── STRUCTURE.md
└── src/
    ├── main/
    │   ├── java/com/enterprise/framework/logging/
    │   │   ├── config/
    │   │   │   ├── CommonLoggingAutoConfiguration.java
    │   │   │   └── LoggingProperties.java
    │   │   ├── correlation/
    │   │   │   ├── CorrelationIdContext.java
    │   │   │   ├── CorrelationIdFilter.java
    │   │   │   ├── CorrelationIdContributor.java
    │   │   │   └── NoOpCorrelationIdContributor.java
    │   │   ├── json/
    │   │   │   └── StructuredLogFields.java
    │   │   ├── masking/
    │   │   │   ├── LogMasker.java
    │   │   │   └── SensitiveFieldMasker.java
    │   │   └── mdc/
    │   │       └── MdcManager.java
    │   └── resources/
    │       ├── META-INF/
    │       │   ├── spring/
    │       │   │   └── org.springframework.boot.autoconfigure.AutoConfiguration.imports
    │       │   ├── services/
    │       │   │   └── com.enterprise.framework.logging.correlation.CorrelationIdContributor
    │       │   └── native-image/
    │       │       └── reachability-metadata.json
    │       └── logback/
    │           └── defaults.xml
    └── test/
        └── java/com/enterprise/framework/logging/
```
