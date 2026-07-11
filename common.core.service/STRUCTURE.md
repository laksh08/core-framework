# common.core.service — Planned Structure

```
common.core.service/
├── pom.xml
├── STRUCTURE.md
└── src/
    ├── main/
    │   ├── java/com/enterprise/framework/service/
    │   │   ├── base/
    │   │   │   ├── AbstractDomainService.java
    │   │   │   └── ServiceExecutionContext.java
    │   │   ├── config/
    │   │   │   ├── CommonCoreServiceAutoConfiguration.java
    │   │   │   └── ServiceProperties.java
    │   │   ├── event/
    │   │   │   ├── DomainEvent.java
    │   │   │   ├── DomainEventPublisher.java
    │   │   │   └── SpringDomainEventPublisher.java
    │   │   ├── integration/
    │   │   │   ├── ProviderClient.java
    │   │   │   ├── ProviderClientFactory.java
    │   │   │   ├── ProviderRequest.java
    │   │   │   └── ProviderResponse.java
    │   │   ├── mapper/
    │   │   │   ├── ServiceExceptionMapper.java
    │   │   │   └── DefaultServiceExceptionMapper.java
    │   │   └── resilience/
    │   │       ├── CircuitBreakerConfigurer.java
    │   │       └── RetryPolicyConfigurer.java
    │   └── resources/
    │       ├── META-INF/
    │       │   ├── spring/
    │       │   │   └── org.springframework.boot.autoconfigure.AutoConfiguration.imports
    │       │   └── services/
    │       │       ├── com.enterprise.framework.service.integration.ProviderClientFactory
    │       │       └── com.enterprise.framework.service.mapper.ServiceExceptionMapper
    │       └── application-framework-service.yml
    └── test/
        └── java/com/enterprise/framework/service/
```
