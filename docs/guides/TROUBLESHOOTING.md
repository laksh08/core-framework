# Troubleshooting — Enterprise Base Framework v1.0.0

Common issues and resolutions when building and running services on the Enterprise Base Framework.

---

## Build Issues

### Maven enforcer: dependency convergence failure

**Symptom:**

```
[ERROR] Rule 0: org.apache.maven.plugins.enforcer.DependencyConvergence failed with message:
Failed while enforcing releasability. See above detailed error messages.
```

**Cause:** Multiple versions of the same dependency on the classpath.

**Resolution:**

1. Identify conflicting versions:

```bash
mvn dependency:tree -Dverbose | grep conflict
```

2. Remove explicit version declarations from your service POM — let the BOM manage versions
3. If a transitive dependency introduces a conflict, add an exclusion:

```xml
<dependency>
    <groupId>some.group</groupId>
    <artifactId>some-artifact</artifactId>
    <exclusions>
        <exclusion>
            <groupId>conflicting.group</groupId>
            <artifactId>conflicting-artifact</artifactId>
        </exclusion>
    </exclusions>
</dependency>
```

4. If unresolved, escalate to platform team — may require BOM update

---

### Checkstyle violations

**Symptom:**

```
[ERROR] Failed to execute goal org.apache.maven.plugins:maven-checkstyle-plugin
```

**Cause:** Code does not conform to Google Java Style enforced by `common.build.tools`.

**Resolution:**

1. Run checkstyle locally to see violations:

```bash
mvn checkstyle:check
```

2. Fix reported issues (line length, imports, braces, Javadoc)
3. Checkstyle config is unpacked from `common.build.tools:build-config` classifier to `target/enterprise-build-config/`
4. To skip temporarily (not recommended for merge):

```bash
mvn clean verify -Dcheckstyle.skip=true
```

---

### Cannot resolve `com.enterprise.framework` artifacts

**Symptom:**

```
Could not find artifact com.enterprise.framework:common.service.parent:pom:1.0.0
```

**Cause:** Maven cannot reach the enterprise Nexus repository.

**Resolution:**

1. Verify `settings.xml` contains the enterprise repository configuration:

```xml
<settings>
  <mirrors>
    <mirror>
      <id>enterprise-nexus</id>
      <url>https://nexus.enterprise.local/repository/maven-public/</url>
      <mirrorOf>*</mirrorOf>
    </mirror>
  </mirrors>
</settings>
```

2. For local framework development, install to local repository:

```bash
cd enterprise-base-framework
mvn clean install
```

3. Verify artifact exists:

```bash
mvn dependency:get -Dartifact=com.enterprise.framework:common.service.parent:1.0.0:pom
```

---

### Flatten POM plugin errors

**Symptom:**

```
[ERROR] Failed to execute goal org.codehaus.mojo:flatten-maven-plugin
```

**Cause:** `${revision}` property not resolved.

**Resolution:**

1. Ensure parent POM defines `<revision>1.0.0</revision>`
2. Run `mvn clean` before rebuild
3. Check that `.flattened-pom.xml` is generated in `target/`

---

## Startup Issues

### Application fails to start: bean definition conflict

**Symptom:**

```
The bean 'soapFaultMapper' could not be registered. A bean with that name has already been defined
```

**Cause:** Both framework auto-config and service `@Configuration` define the same bean without `@ConditionalOnMissingBean`.

**Resolution:**

1. Add `@ConditionalOnMissingBean` to your custom bean
2. Or remove your bean if the framework default suffices
3. Check for duplicate `@Configuration` classes scanning the same beans

---

### Auto-configuration not applied

**Symptom:** Framework features missing (no OpenAPI, no correlation ID, no error handler).

**Cause:** Required module not on classpath, or auto-config excluded.

**Resolution:**

1. Verify correct dependency is declared:

```bash
mvn dependency:tree | grep common.rest.service
```

2. Check for explicit auto-config exclusion:

```java
// Don't do this unless intentional
@SpringBootApplication(exclude = {CommonRestAutoConfiguration.class})
```

3. Verify `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` exists in the framework JAR:

```bash
jar tf ~/.m2/repository/com/enterprise/framework/common.rest.service/1.0.0/common.rest.service-1.0.0.jar | grep AutoConfiguration
```

4. Enable debug logging to see auto-config evaluation:

```yaml
logging:
  level:
    org.springframework.boot.autoconfigure: DEBUG
```

---

### Port already in use

**Symptom:**

```
Web server failed to start. Port 8080 was already in use.
```

**Resolution:**

```yaml
server:
  port: 8081
```

Or:

```bash
mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8081
```

---

## REST Issues

### 401 Unauthorized on all endpoints

**Symptom:** All API calls return HTTP 401 even without authentication.

**Cause:** `framework.rest.security.enabled` defaults to `true`.

**Resolution:**

For local development:

```yaml
framework:
  rest:
    security:
      enabled: false
```

For production, configure OAuth2:

```yaml
framework:
  rest:
    security:
      enabled: true
      issuer-uri: https://auth.enterprise.local/realms/enterprise
      jwk-set-uri: https://auth.enterprise.local/realms/enterprise/protocol/openid-connect/certs
```

---

### OpenAPI / Swagger UI not accessible

**Symptom:** `/swagger-ui.html` returns 404.

**Cause:** OpenAPI disabled, or security blocking access.

**Resolution:**

1. Verify OpenAPI is enabled:

```yaml
framework:
  rest:
    openapi:
      enabled: true
```

2. Add Swagger paths to permit-all (done by default):

```yaml
framework:
  rest:
    security:
      permit-all-paths:
        - /v3/api-docs/**
        - /swagger-ui/**
```

3. Check correct URL: `/swagger-ui/index.html` (springdoc 3.x)

---

### Error responses not using ApiErrorResponse format

**Symptom:** Errors return plain text or non-standard JSON.

**Cause:** Custom `@ControllerAdvice` overriding framework handler.

**Resolution:**

1. Remove custom `@ControllerAdvice` classes
2. Use `RestExceptionHandlerContributor` SPI to extend error handling
3. Verify `GlobalRestExceptionHandler` is registered:

```yaml
logging:
  level:
    com.enterprise.framework.rest.exception: DEBUG
```

---

### Virtual thread pinning warnings

**Symptom:**

```
Thread[#123,ForkJoinPool-1-worker-1,5,main] is pinned
```

**Cause:** Synchronized block or native method in virtual thread path (common with JDBC drivers).

**Resolution:**

1. Identify pinning source:

```bash
java -Djdk.tracePinnedThreads=full -jar my-service.jar
```

2. Short-term: disable virtual threads:

```yaml
framework:
  rest:
    virtual-threads-enabled: false
```

3. Long-term: upgrade JDBC driver to virtual-thread-compatible version (check compatibility matrix)

---

## SOAP Issues

### WSDL not accessible

**Symptom:** `/ws/demo.wsdl` returns 404.

**Cause:** WSDL publishing disabled or wrong path.

**Resolution:**

```yaml
soap:
  framework:
    enabled: true
    wsdl:
      enabled: true
      location: /ws/accounts.wsdl    # match your expected path
```

Verify servlet mapping:

```yaml
soap:
  framework:
    servlet-mapping: /ws/*
```

WSDL is served at `{servlet-mapping-base}/{wsdl.location}`.

---

### JAXB unmarshalling failure

**Symptom:**

```
javax.xml.bind.JAXBException: class com.enterprise.accounts.generated.GetAccountRequest
not known to this context
```

**Cause:** Generated JAXB package not registered in configuration.

**Resolution:**

```yaml
soap:
  framework:
    jaxb-packages:
      - com.enterprise.accounts.generated
```

Ensure JAXB classes were generated:

```bash
mvn generate-sources
ls target/generated-sources/jaxb/
```

---

### SOAP fault not mapped correctly

**Symptom:** All exceptions return generic server fault regardless of type.

**Cause:** Custom exception types not handled by default `SoapFaultMapper`.

**Resolution:**

Implement custom `SoapFaultMapper`:

```java
@Bean
public SoapFaultMapper customSoapFaultMapper() {
    return new MySoapFaultMapper();
}
```

Or register via SPI — see [EXTENSION-GUIDE.md](EXTENSION-GUIDE.md).

---

## Logging Issues

### Logs not in JSON format

**Symptom:** Console shows plain text logs instead of JSON.

**Cause:** JSON logging disabled or overridden by custom logback config.

**Resolution:**

```yaml
logging:
  framework:
    json-logging-enabled: true
```

Remove custom `logback-spring.xml` if it overrides the framework appender. If custom logback is required:

```yaml
logging:
  framework:
    external-config-location: classpath:logback-custom.xml
```

Ensure custom logback includes the framework JSON encoder.

---

### Correlation ID missing from logs

**Symptom:** Log lines do not contain `correlationId` field.

**Cause:** Correlation filter not active, or request missing header.

**Resolution:**

1. Verify logging module is on classpath
2. Send requests with correlation header:

```bash
curl -H "X-Correlation-Id: test-123" http://localhost:8080/api/v1/orders
```

3. Check MDC configuration:

```yaml
logging:
  framework:
    mdc:
      correlation-id-enabled: true
```

4. For non-HTTP entry points (scheduled tasks, messaging), set correlation ID manually:

```java
correlationIdContext.setCorrelationId(UUID.randomUUID().toString());
```

---

### Sensitive data appearing in logs

**Symptom:** Passwords, account numbers, or tokens visible in log output.

**Cause:** Masking disabled or field not in sensitive list.

**Resolution:**

```yaml
logging:
  framework:
    masking:
      enabled: true
      sensitive-field-names:
        - password
        - accountNumber
        - myCustomSensitiveField
```

---

## Provider Integration Issues

### Provider timeout

**Symptom:**

```
ProviderException: Provider call failed for customer CUST-001
Caused by: java.net.http.HttpTimeoutException: request timed out
```

**Resolution:**

1. Increase timeouts:

```yaml
provider:
  credit:
    connect-timeout: 10s
    read-timeout: 60s
```

2. Configure retry:

```yaml
framework:
  service:
    resilience:
      retry:
        max-attempts: 3
        wait-duration: 1s
```

3. Verify provider endpoint is reachable from service network

---

### Circuit breaker open

**Symptom:**

```
CallNotPermittedException: CircuitBreaker 'creditProvider' is OPEN
```

**Cause:** Provider failure rate exceeded threshold.

**Resolution:**

1. Check provider health
2. Adjust circuit breaker settings:

```yaml
framework:
  service:
    resilience:
      circuit-breaker:
        failure-rate-threshold: 50
        wait-duration-in-open-state: 60s
        sliding-window-size: 20
```

3. Monitor via actuator (if enabled):

```bash
curl http://localhost:8080/actuator/circuitbreakers
```

---

## Native Image Issues

### Native build fails with reflection error

**Symptom:**

```
Error: Class initialization of com.enterprise.accounts.generated.GetAccountRequest failed
```

**Cause:** Missing reflection/AOT hints for JAXB or custom classes.

**Resolution:**

1. Add reflection config:

```json
// src/main/resources/META-INF/native-image/reflect-config.json
[
  {
    "name": "com.enterprise.accounts.generated.GetAccountRequestType",
    "allDeclaredConstructors": true,
    "allDeclaredMethods": true,
    "allDeclaredFields": true
  }
]
```

2. Run with native-image agent to generate hints:

```bash
java -agentlib:native-image-agent=config-output-dir=src/main/resources/META-INF/native-image -jar my-service.jar
```

3. For SOAP services, ensure `common.soap.service` AOT hints are included

---

### Native build: springdoc/OpenAPI failure

**Symptom:** Native image fails during AOT processing of OpenAPI controllers.

**Resolution:**

1. Pre-compute OpenAPI at build time
2. Or disable OpenAPI for native builds:

```yaml
# application-native.yml
framework:
  rest:
    openapi:
      enabled: false
```

---

## Diagnostic Commands

| Command | Purpose |
|---|---|
| `mvn dependency:tree` | Inspect dependency graph |
| `mvn enforcer:enforce` | Check convergence rules |
| `mvn checkstyle:check` | Verify code style |
| `mvn clean verify` | Full build + tests |
| `mvn -Pnative native:compile` | Native image build |
| `mvn -Psecurity dependency-check:check` | OWASP vulnerability scan |
| `mvn -Psbom cyclonedx:makeAggregateBom` | Generate SBOM |

### Enable debug logging

```yaml
logging:
  level:
    com.enterprise.framework: DEBUG
    org.springframework.boot.autoconfigure: DEBUG
    org.springframework.security: DEBUG
```

### Health check

```bash
curl http://localhost:8080/actuator/health
```

---

## Escalation

If issues persist after following this guide:

1. Collect logs with `com.enterprise.framework: DEBUG` enabled
2. Capture `mvn dependency:tree` output
3. Note framework version, Java version, and Spring Boot version
4. Report to platform team: Slack `#platform-support` or JIRA `FRAMEWORK`

Include:
- Service name and repository
- Framework parent version
- Full stack trace
- Steps to reproduce
- `application.yml` (redacted secrets)

---

## Related Guides

- [FAQ.md](FAQ.md) — frequently asked questions
- [CUSTOMIZATION-GUIDE.md](CUSTOMIZATION-GUIDE.md) — configuration reference
- [MIGRATION-GUIDE.md](MIGRATION-GUIDE.md) — adoption issues
