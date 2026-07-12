package com.enterprise.framework.rest.config;

import com.enterprise.framework.core.constants.FrameworkConstants;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@ConfigurationProperties(prefix = "framework.rest")
public class RestProperties {

    public static final String CONFIG_PREFIX = "framework.rest";

    private boolean virtualThreadsEnabled = true;
    private final Security security = new Security();
    private final OpenApi openapi = new OpenApi();

    public boolean isVirtualThreadsEnabled() {
        return virtualThreadsEnabled;
    }

    public void setVirtualThreadsEnabled(boolean virtualThreadsEnabled) {
        this.virtualThreadsEnabled = virtualThreadsEnabled;
    }

    public Security getSecurity() {
        return security;
    }

    public OpenApi getOpenapi() {
        return openapi;
    }

    public static class Security {
        private boolean enabled = true;
        private String issuerUri;
        private String jwkSetUri;
        private String principalClaim = "sub";
        private String tenantClaim = "tenant_id";
        private String rolesClaim = "roles";
        private String authoritiesClaim = "authorities";
        private String scopesClaim = "scope";
        private final List<String> permitAllPaths = new ArrayList<>(List.of(
                "/actuator/health",
                "/actuator/health/**",
                "/v3/api-docs",
                "/v3/api-docs/**",
                "/swagger-ui.html",
                "/swagger-ui/**"
        ));

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getIssuerUri() {
            return issuerUri;
        }

        public void setIssuerUri(String issuerUri) {
            this.issuerUri = issuerUri;
        }

        public String getJwkSetUri() {
            return jwkSetUri;
        }

        public void setJwkSetUri(String jwkSetUri) {
            this.jwkSetUri = jwkSetUri;
        }

        public String getPrincipalClaim() {
            return principalClaim;
        }

        public void setPrincipalClaim(String principalClaim) {
            this.principalClaim = principalClaim;
        }

        public String getTenantClaim() {
            return tenantClaim;
        }

        public void setTenantClaim(String tenantClaim) {
            this.tenantClaim = tenantClaim;
        }

        public String getRolesClaim() {
            return rolesClaim;
        }

        public void setRolesClaim(String rolesClaim) {
            this.rolesClaim = rolesClaim;
        }

        public String getAuthoritiesClaim() {
            return authoritiesClaim;
        }

        public void setAuthoritiesClaim(String authoritiesClaim) {
            this.authoritiesClaim = authoritiesClaim;
        }

        public String getScopesClaim() {
            return scopesClaim;
        }

        public void setScopesClaim(String scopesClaim) {
            this.scopesClaim = scopesClaim;
        }

        public List<String> getPermitAllPaths() {
            return permitAllPaths;
        }
    }

    public static class OpenApi {
        private boolean enabled = true;
        private String title = "Enterprise API";
        private String version = FrameworkConstants.DEFAULT_API_VERSION;
        private String description = "Enterprise framework REST API";

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getVersion() {
            return version;
        }

        public void setVersion(String version) {
            this.version = version;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }
    }
}
