package com.enterprise.framework.rest.security;

import com.enterprise.framework.rest.config.RestProperties;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class FrameworkJwtAuthenticationConverterTest {

    @Test
    void mapsScopesRolesAndTenant() {
        RestProperties properties = new RestProperties();
        FrameworkJwtAuthenticationConverter converter = new FrameworkJwtAuthenticationConverter(properties);
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "none")
                .subject("user-1")
                .claim("scope", "read write")
                .claim("roles", List.of("ADMIN", "USER"))
                .claim("tenant_id", "tenant-a")
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(3600))
                .build();

        var authentication = converter.convert(jwt);

        assertThat(authentication.getName()).isEqualTo("user-1");
        assertThat(authentication.getAuthorities())
                .extracting(Object::toString)
                .contains("SCOPE_read", "SCOPE_write", "ROLE_ADMIN", "ROLE_USER");
        assertThat(authentication.getDetails()).isInstanceOf(Map.class);
    }
}
