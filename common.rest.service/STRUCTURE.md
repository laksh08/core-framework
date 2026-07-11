# common.rest.service — Planned Structure

```
common.rest.service/
├── pom.xml
├── STRUCTURE.md
└── src/
    ├── main/
    │   ├── java/com/enterprise/framework/rest/
    │   │   ├── api/
    │   │   │   ├── ApiErrorResponse.java
    │   │   │   ├── ApiResponse.java
    │   │   │   └── PageResponse.java
    │   │   ├── config/
    │   │   │   ├── CommonRestAutoConfiguration.java
    │   │   │   └── RestProperties.java
    │   │   ├── controller/
    │   │   │   ├── BaseRestController.java
    │   │   │   └── RestControllerSupport.java
    │   │   ├── exception/
    │   │   │   ├── GlobalRestExceptionHandler.java
    │   │   │   └── RestExceptionHandlerContributor.java
    │   │   ├── filter/
    │   │   │   └── RequestLoggingFilter.java
    │   │   ├── openapi/
    │   │   │   ├── OpenApiAutoConfiguration.java
    │   │   │   └── OpenApiProperties.java
    │   │   ├── security/
    │   │   │   └── RestSecurityConfigurer.java
    │   │   ├── serialization/
    │   │   │   ├── FrameworkModule.java
    │   │   │   └── JacksonCustomizer.java
    │   │   └── threading/
    │   │       └── VirtualThreadConfig.java
    │   └── resources/
    │       ├── META-INF/
    │       │   ├── spring/
    │       │   │   ├── org.springframework.boot.autoconfigure.AutoConfiguration.imports
    │       │   │   └── aot/
    │       │   │       └── reflect-config.json
    │       │   └── services/
    │       │       ├── com.enterprise.framework.rest.exception.RestExceptionHandlerContributor
    │       │       └── com.enterprise.framework.rest.serialization.JacksonCustomizer
    │       └── application-framework-rest.yml
    └── test/
        └── java/com/enterprise/framework/rest/
```
