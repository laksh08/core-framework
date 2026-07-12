# Security Checklist — Enterprise Base Framework v1.0.0

Security review checklist for microservices built on the Enterprise Base Framework.

---

## Authentication and Authorization

### REST Services

- [ ] `framework.rest.security.enabled: true` in staging and production
- [ ] OAuth2 resource server configured with valid `issuer-uri` and `jwk-set-uri`
- [ ] JWT validation active — unauthenticated requests receive HTTP 401
- [ ] Authorization rules enforce least privilege on all endpoints
- [ ] `permit-all-paths` contains only health, OpenAPI, and explicitly public endpoints
- [ ] No endpoints accidentally exposed via overly broad `permitAll()` rules
- [ ] Security disabled only in `application-local.yml` (never in staging/production)
- [ ] Token claims mapped correctly (`principal-claim`, `roles-claim`, `tenant-claim`)
- [ ] CORS configured restrictively — no wildcard origins in production

```yaml
framework:
  rest:
    security:
      enabled: true
      issuer-uri: ${AUTH_ISSUER_URI}
      jwk-set-uri: ${AUTH_JWK_SET_URI}
      permit-all-paths:
        - /actuator/health
        - /actuator/health/**
```

### SOAP Services

- [ ] SOAP endpoints require authentication (WS-Security or transport-level TLS + network policy)
- [ ] WSDL access restricted in production (or behind authentication)
- [ ] SOAP payload logging masking enabled (`soap.framework.logging.mask-payload: true`)

### Actuator Endpoints

- [ ] Only required actuator endpoints exposed (`health`, `info` minimum)
- [ ] Sensitive endpoints excluded (`env`, `beans`, `configprops`, `heapdump`)
- [ ] Loggers endpoint restricted (`logging.framework.actuator.restrict-loggers-endpoint: true`)
- [ ] Admin role required for restricted endpoints (`loggers-admin-role: BASE_ADMIN`)

```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info
```

---

## Secrets Management

- [ ] No passwords, API keys, or tokens in source control
- [ ] No secrets in `application.yml` committed to git
- [ ] Secrets stored in vault/secrets manager (HashiCorp Vault, AWS Secrets Manager, etc.)
- [ ] Environment variables used for sensitive config in deployment manifests
- [ ] Database credentials rotated per org policy
- [ ] Provider API keys injected at runtime, not build time
- [ ] `.gitignore` includes `application-local.yml`, `*.env`, credential files

```yaml
# Correct — reference environment variable
framework:
  rest:
    security:
      issuer-uri: ${AUTH_ISSUER_URI}
      jwk-set-uri: ${AUTH_JWK_SET_URI}

provider:
  credit:
    api-key: ${CREDIT_PROVIDER_API_KEY}
```

---

## Dependency Security

- [ ] OWASP dependency check passes: `mvn -Psecurity verify`
- [ ] No dependencies with CVSS ≥ 9 (or waivers documented and approved)
- [ ] SBOM generated: `mvn -Psbom package`
- [ ] No hardcoded dependency version overrides (prevents BOM protection bypass)
- [ ] Dependency tree reviewed: `mvn dependency:tree`
- [ ] No snapshot dependencies in production builds
- [ ] Third-party libraries from approved sources only (Maven Central, enterprise Nexus)

### CI security profile

```bash
# Run in CI pipeline
mvn -Psecurity org.owasp:dependency-check-maven:check
mvn -Psbom org.cyclonedx:cyclonedx-maven-plugin:makeAggregateBom
```

---

## Data Protection

### Logging

- [ ] `logging.framework.masking.enabled: true` in staging and production
- [ ] Sensitive field names configured:

```yaml
logging:
  framework:
    masking:
      enabled: true
      sensitive-field-names:
        - password
        - ssn
        - accountNumber
        - cardNumber
        - cvv
        - apiKey
        - authorization
        - bearer
```

- [ ] No PII logged at INFO level or above
- [ ] No full request/response bodies logged without masking
- [ ] SOAP payload masking enabled
- [ ] Log aggregation access restricted to authorized personnel

### Data in Transit

- [ ] TLS enabled for all external connections (HTTPS for REST, HTTPS for SOAP)
- [ ] TLS 1.2 minimum (TLS 1.3 preferred)
- [ ] Certificate validation enabled — no `trust-all` or disabled hostname verification
- [ ] mTLS configured for provider integrations where supported
- [ ] Internal service-to-service communication encrypted (service mesh or TLS)

### Data at Rest

- [ ] Database encryption enabled (service team responsibility)
- [ ] Sensitive fields encrypted in database where required by policy
- [ ] Backup encryption configured

---

## Input Validation

- [ ] All REST request bodies validated (`@Valid`, `@NotNull`, `@Size`, etc.)
- [ ] Path variables and query parameters validated
- [ ] SOAP request payloads validated against XSD schema
- [ ] File upload endpoints validate file type and size (if applicable)
- [ ] SQL injection prevented via parameterized queries (JPA/JDBC)
- [ ] No user input concatenated into SQL, SOAP, or log messages
- [ ] Domain validation in service layer (`ValidationException` for business rules)

```java
@PostMapping
public ResponseEntity<ApiResponse<Order>> create(@Valid @RequestBody CreateOrderRequest request) {
    return ok(orderService.create(request));
}
```

---

## Error Handling Security

- [ ] Error responses do not expose stack traces to clients
- [ ] Error responses do not expose internal system details (paths, class names, SQL)
- [ ] Generic message for HTTP 500 errors; detailed message only in server logs
- [ ] `GlobalRestExceptionHandler` active (no custom handler leaking details)
- [ ] SOAP faults do not include server stack traces in fault detail
- [ ] Provider error messages sanitized before returning to clients

---

## Provider Integration Security

- [ ] Provider credentials stored in secrets manager
- [ ] Provider connections use TLS
- [ ] Provider API keys transmitted in headers (not URL query parameters)
- [ ] Timeouts configured to prevent resource exhaustion
- [ ] Circuit breakers prevent cascade failures
- [ ] Provider responses validated before use (do not trust external data)
- [ ] Rate limiting on inbound endpoints that trigger provider calls

---

## Container and Deployment Security

- [ ] Docker image runs as non-root user
- [ ] Base image from approved registry
- [ ] Image scanned for vulnerabilities before deployment
- [ ] No unnecessary packages in container image
- [ ] Resource limits set (CPU, memory) to prevent DoS
- [ ] Network policies restrict pod-to-pod communication
- [ ] Read-only filesystem where possible
- [ ] No SSH or debug ports exposed in production

---

## Framework-Specific Security

### Auto-Configuration

- [ ] No auto-configurations excluded without security review
- [ ] Custom `SecurityFilterChain` reviewed if `framework.rest.security.enabled: false`
- [ ] Bean overrides do not disable security features

### SPI Extensions

- [ ] SPI implementations do not log sensitive data
- [ ] SPI implementations do not bypass authentication
- [ ] Third-party SPI JARs reviewed before inclusion

### Virtual Threads

- [ ] No sensitive data in `ThreadLocal` without cleanup
- [ ] MDC context properly propagated and cleared

---

## Compliance Scanning

| Scan | Command | Frequency |
|---|---|---|
| OWASP dependency check | `mvn -Psecurity verify` | Every CI build |
| SBOM generation | `mvn -Psbom package` | Every release |
| Container image scan | CI pipeline (Trivy/Snyk) | Every image build |
| Static analysis (SAST) | SonarQube in CI | Every PR |
| Secret scanning | Git pre-commit / CI | Every commit |

---

## Incident Response

- [ ] Service team knows how to rotate credentials quickly
- [ ] Rollback procedure documented (revert parent version or redeploy previous image)
- [ ] Security incident contact defined (security team, platform team)
- [ ] Log retention sufficient for forensic analysis
- [ ] Correlation ID enables request tracing across services

---

## Security Review Sign-Off

| Reviewer | Role | Date | Approved |
|---|---|---|---|
| Service Tech Lead | Architecture and code review | | [ ] |
| Security Team | Security scan and policy compliance | | [ ] |
| Platform Team | Framework configuration review | | [ ] |

---

## Related Documents

- [RELEASE-CHECKLIST.md](RELEASE-CHECKLIST.md) — full deployment checklist
- [BEST-PRACTICES.md](BEST-PRACTICES.md) — security best practices
- [CUSTOMIZATION-GUIDE.md](CUSTOMIZATION-GUIDE.md) — security configuration
- [TROUBLESHOOTING.md](TROUBLESHOOTING.md) — security-related issues
- [docs/compatibility-matrix.md](../compatibility-matrix.md) — supported secure dependency versions
