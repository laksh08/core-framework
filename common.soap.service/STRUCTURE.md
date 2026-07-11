# common.soap.service — Planned Structure

```
common.soap.service/
├── pom.xml
├── STRUCTURE.md
└── src/
    ├── main/
    │   ├── java/com/enterprise/framework/soap/
    │   │   ├── client/
    │   │   │   ├── SoapClientFactory.java
    │   │   │   └── SoapClientProperties.java
    │   │   ├── config/
    │   │   │   ├── CommonSoapAutoConfiguration.java
    │   │   │   └── SoapProperties.java
    │   │   ├── endpoint/
    │   │   │   ├── BaseSoapEndpoint.java
    │   │   │   └── SoapEndpointSupport.java
    │   │   ├── fault/
    │   │   │   ├── SoapFaultBuilder.java
    │   │   │   ├── SoapFaultMapper.java
    │   │   │   ├── DefaultSoapFaultMapper.java
    │   │   │   └── StandardSoapFault.java
    │   │   ├── interceptor/
    │   │   │   ├── CorrelationIdSoapInterceptor.java
    │   │   │   └── PayloadLoggingInterceptor.java
    │   │   ├── jaxb/
    │   │   │   ├── JaxbConfiguration.java
    │   │   │   └── JaxbContextFactory.java
    │   │   └── wsdl/
    │   │       └── WsdlPublicationConfig.java
    │   └── resources/
    │       ├── META-INF/
    │       │   ├── spring/
    │       │   │   ├── org.springframework.boot.autoconfigure.AutoConfiguration.imports
    │       │   │   └── aot/
    │       │   │       └── reflect-config.json
    │       │   ├── services/
    │       │   │   ├── com.enterprise.framework.soap.fault.SoapFaultMapper
    │       │   │   └── com.enterprise.framework.soap.jaxb.JaxbContextFactory
    │       │   └── native-image/
    │       │       └── jaxb-reachability-metadata.json
    │       └── application-framework-soap.yml
    └── test/
        └── java/com/enterprise/framework/soap/
```
