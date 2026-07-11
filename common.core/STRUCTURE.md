# common.core — Planned Structure

```
common.core/
├── pom.xml
├── STRUCTURE.md
└── src/
    ├── main/
    │   ├── java/com/enterprise/framework/core/
    │   │   ├── annotation/
    │   │   │   ├── DomainService.java
    │   │   │   └── ProviderIntegration.java
    │   │   ├── config/
    │   │   │   ├── CommonCoreAutoConfiguration.java
    │   │   │   └── CoreProperties.java
    │   │   ├── exception/
    │   │   │   ├── ErrorCode.java
    │   │   │   ├── FrameworkException.java
    │   │   │   ├── DomainException.java
    │   │   │   ├── ValidationException.java
    │   │   │   └── ProviderException.java
    │   │   ├── model/
    │   │   │   ├── Identifier.java
    │   │   │   ├── PageRequest.java
    │   │   │   ├── PageResult.java
    │   │   │   └── ServiceResult.java
    │   │   ├── spi/
    │   │   │   ├── ClockProvider.java
    │   │   │   ├── SystemClockProvider.java
    │   │   │   └── FrameworkLifecycleListener.java
    │   │   └── util/
    │   │       ├── Assert.java
    │   │       └── Strings.java
    │   └── resources/
    │       ├── META-INF/
    │       │   ├── spring/
    │       │   │   ├── org.springframework.boot.autoconfigure.AutoConfiguration.imports
    │       │   │   └── aot/
    │       │   │       └── reflect-config.json
    │       │   └── services/
    │       │       ├── com.enterprise.framework.core.spi.ClockProvider
    │       │       └── com.enterprise.framework.core.spi.FrameworkLifecycleListener
    │       └── application-framework-core.yml
    └── test/
        └── java/com/enterprise/framework/core/
            ├── model/
            ├── exception/
            └── config/
```
