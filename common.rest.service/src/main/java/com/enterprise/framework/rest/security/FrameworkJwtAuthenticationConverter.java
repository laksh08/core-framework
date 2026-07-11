package com.enterprise.framework.rest.security;

import com.enterprise.framework.rest.config.RestProperties;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Maps JWT claims to principal, tenant, scopes, authorities, and roles.
 */
public class FrameworkJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private final RestProperties.Security security;

    public FrameworkJwtAuthenticationConverter(RestProperties properties) {
        this.security = properties.getSecurity();
    }

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        String principal = resolvePrincipal(jwt);
        Collection<GrantedAuthority> authorities = resolveAuthorities(jwt);
        JwtAuthenticationToken token = new JwtAuthenticationToken(jwt, authorities, principal);
        token.setDetails(Map.of(
                "tenant", resolveTenant(jwt),
                "scopes", resolveScopes(jwt),
                "roles", resolveRoles(jwt)
        ));
        return token;
    }

    private String resolvePrincipal(Jwt jwt) {
        String claim = security.getPrincipalClaim();
        String value = jwt.getClaimAsString(claim);
        if (!StringUtils.hasText(value)) {
            value = jwt.getClaimAsString("preferred_username");
        }
        return StringUtils.hasText(value) ? value : jwt.getSubject();
    }

    private String resolveTenant(Jwt jwt) {
        return jwt.getClaimAsString(security.getTenantClaim());
    }

    private List<String> resolveScopes(Jwt jwt) {
        Object scopes = jwt.getClaim(security.getScopesClaim());
        if (scopes instanceof String scopeString) {
            return List.of(scopeString.split("\\s+"));
        }
        if (scopes instanceof Collection<?> collection) {
            return collection.stream().map(Object::toString).toList();
        }
        return List.of();
    }

    private List<String> resolveRoles(Jwt jwt) {
        Object roles = jwt.getClaim(security.getRolesClaim());
        if (roles instanceof String roleString) {
            return List.of(roleString.split(","));
        }
        if (roles instanceof Collection<?> collection) {
            return collection.stream().map(Object::toString).toList();
        }
        return List.of();
    }

    private Collection<GrantedAuthority> resolveAuthorities(Jwt jwt) {
        Set<GrantedAuthority> authorities = new LinkedHashSet<>();
        resolveScopes(jwt).stream()
                .filter(StringUtils::hasText)
                .map(scope -> new SimpleGrantedAuthority("SCOPE_" + scope))
                .forEach(authorities::add);
        resolveRoles(jwt).stream()
                .filter(StringUtils::hasText)
                .map(role -> role.startsWith("ROLE_") ? role : "ROLE_" + role)
                .map(SimpleGrantedAuthority::new)
                .forEach(authorities::add);
        Object explicitAuthorities = jwt.getClaim(security.getAuthoritiesClaim());
        if (explicitAuthorities instanceof Collection<?> collection) {
            collection.stream()
                    .map(Object::toString)
                    .filter(StringUtils::hasText)
                    .map(SimpleGrantedAuthority::new)
                    .forEach(authorities::add);
        } else if (explicitAuthorities instanceof String authorityString) {
            for (String authority : authorityString.split(",")) {
                if (StringUtils.hasText(authority)) {
                    authorities.add(new SimpleGrantedAuthority(authority.trim()));
                }
            }
        }
        return authorities.isEmpty() ? Collections.emptyList() : new ArrayList<>(authorities);
    }
}
