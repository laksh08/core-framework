package com.enterprise.framework.service.config;

import com.enterprise.framework.core.constants.FrameworkConstants;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * Provides ServiceProperties capabilities for the enterprise framework.
 */
@ConfigurationProperties(prefix = "framework.service")
public class ServiceProperties {

    private final Validation validation = new Validation();
    private final Integrity integrity = new Integrity();
    private final Versioning versioning = new Versioning();
    private boolean virtualThreadsEnabled = true;

    public Validation getValidation() {
        return validation;
    }

    public Integrity getIntegrity() {
        return integrity;
    }

    public Versioning getVersioning() {
        return versioning;
    }

    public boolean isVirtualThreadsEnabled() {
        return virtualThreadsEnabled;
    }

    public void setVirtualThreadsEnabled(boolean virtualThreadsEnabled) {
        this.virtualThreadsEnabled = virtualThreadsEnabled;
    }

    public static class Validation {
        private boolean enabled = true;
        private boolean validateHeaders = true;
        private boolean validateCorrelationId = true;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public boolean isValidateHeaders() {
            return validateHeaders;
        }

        public void setValidateHeaders(boolean validateHeaders) {
            this.validateHeaders = validateHeaders;
        }

        public boolean isValidateCorrelationId() {
            return validateCorrelationId;
        }

        public void setValidateCorrelationId(boolean validateCorrelationId) {
            this.validateCorrelationId = validateCorrelationId;
        }
    }

    public static class Integrity {
        private boolean enabled = false;
        private String algorithm = "SHA256";
        private String secret;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getAlgorithm() {
            return algorithm;
        }

        public void setAlgorithm(String algorithm) {
            this.algorithm = algorithm;
        }

        public String getSecret() {
            return secret;
        }

        public void setSecret(String secret) {
            this.secret = secret;
        }
    }

    public static class Versioning {
        private String headerName = FrameworkConstants.HEADER_API_VERSION;
        private String defaultVersion = FrameworkConstants.DEFAULT_API_VERSION;
        private final List<String> supportedVersions = new ArrayList<>(List.of("v1"));

        public String getHeaderName() {
            return headerName;
        }

        public void setHeaderName(String headerName) {
            this.headerName = headerName;
        }

        public String getDefaultVersion() {
            return defaultVersion;
        }

        public void setDefaultVersion(String defaultVersion) {
            this.defaultVersion = defaultVersion;
        }

        public List<String> getSupportedVersions() {
            return supportedVersions;
        }
    }
}
