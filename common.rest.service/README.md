# common.rest.service

REST transport layer with OAuth2 resource server, OpenAPI 3.1, exception handling, Jackson customization, and virtual threads.

## Features

- **OAuth2 Resource Server** with JWT decoder (`issuer-uri` or `jwk-set-uri`)
- **FrameworkJwtAuthenticationConverter** — maps scopes, roles, authorities, principal, tenant
- **Security** — permits `/actuator/health`, `/v3/api-docs`, `/swagger-ui/**`; authenticates everything else
- **Method security** — `@EnableMethodSecurity`
- **OpenAPI 3.1** — springdoc with Bearer JWT security scheme
- **GlobalRestExceptionHandler** — unified error response envelope
- **ContentTypeAwareExceptionResolver** — JSON/XML by Content-Type
- **ApiVersionInterceptor** — `X-API-Version` (default `v1`)
- **Virtual threads** — enabled by default

## Usage

```xml
<dependency>
    <groupId>com.enterprise.framework</groupId>
    <artifactId>common.rest.service</artifactId>
</dependency>
```

REST-only services should use this instead of `common.all` to avoid pulling SOAP dependencies.

## Configuration

```yaml
framework:
  rest:
    virtual-threads-enabled: true
    security:
      enabled: true
      issuer-uri: https://auth.example.com/realms/enterprise
      principal-claim: sub
      tenant-claim: tenant_id
      roles-claim: roles
      scopes-claim: scope
    openapi:
      enabled: true
      title: My API
```

## Sample Application

See `src/test/java/.../example/ExampleRestApplication.java` for a minimal REST controller with unified error handling.

## Testing

```bash
./mvnw -pl common.rest.service test
```

| Test | Purpose |
|---|---|
| `RestArchitectureTest` | No SOAP dependency (ArchUnit) |
| `GlobalRestExceptionHandlerTest` | Unified error envelope |
| `FrameworkJwtAuthenticationConverterTest` | JWT claim mapping |
| `ApiResponseTest` / `PageResponseTest` | API models |

## Related docs

- [HOW-TO-REST-SERVICE.md](../docs/guides/HOW-TO-REST-SERVICE.md)

## SPI

- `RestExceptionHandlerContributor` — extend global exception handler
- `JacksonCustomizer` — customize ObjectMapper
- `RestSecurityConfigurer` — customize security filter chain
