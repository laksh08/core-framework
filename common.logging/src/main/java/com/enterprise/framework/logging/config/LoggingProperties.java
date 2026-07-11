package com.enterprise.framework.logging.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Provides LoggingProperties capabilities for the enterprise framework.
 */
@ConfigurationProperties(prefix = "logging.framework")
public class LoggingProperties {

    public static final String CONFIG_PREFIX = "logging.framework";

    private boolean enabled = true;
    private boolean jsonLoggingEnabled = true;
    private String correlationHeader = "X-Correlation-Id";
    private String serviceName = "unknown-service";
    private String externalConfigLocation;
    private final Masking masking = new Masking();
    private final Mdc mdc = new Mdc();
    private final Actuator actuator = new Actuator();

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isJsonLoggingEnabled() {
        return jsonLoggingEnabled;
    }

    public void setJsonLoggingEnabled(boolean jsonLoggingEnabled) {
        this.jsonLoggingEnabled = jsonLoggingEnabled;
    }

    public String getCorrelationHeader() {
        return correlationHeader;
    }

    public void setCorrelationHeader(String correlationHeader) {
        this.correlationHeader = correlationHeader;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public String getExternalConfigLocation() {
        return externalConfigLocation;
    }

    public void setExternalConfigLocation(String externalConfigLocation) {
        this.externalConfigLocation = externalConfigLocation;
    }

    public Masking getMasking() {
        return masking;
    }

    public Mdc getMdc() {
        return mdc;
    }

    public Actuator getActuator() {
        return actuator;
    }

    public static class Masking {
        private boolean enabled = true;
        private int visibleSuffixLength = 4;
        private String maskCharacter = "*";
        private final List<String> sensitiveFieldNames = new ArrayList<>(List.of(
                "accountNumber", "account_number", "ssn", "pan", "cardNumber", "card_number",
                "cvv", "cvc", "password", "otp", "authorization", "jwt", "bearer", "apiKey", "api_key"
        ));
        private final List<String> regexPatterns = new ArrayList<>(List.of(
                "(?i)(account[_-]?number)\\s*[:=]\\s*\\d+",
                "(?i)(ssn)\\s*[:=]\\s*\\d{3}-?\\d{2}-?\\d{4}",
                "(?i)(pan)\\s*[:=]\\s*[A-Z]{5}\\d{4}[A-Z]",
                "(?i)(card[_-]?number)\\s*[:=]\\s*\\d+",
                "(?i)(cvv|cvc)\\s*[:=]\\s*\\d{3,4}",
                "(?i)(password)\\s*[:=]\\s*\\S+",
                "(?i)(otp)\\s*[:=]\\s*\\d+",
                "(?i)(bearer)\\s+[A-Za-z0-9._-]+",
                "(?i)(jwt)\\s*[:=]\\s*[A-Za-z0-9._-]+",
                "(?i)(api[_-]?key)\\s*[:=]\\s*\\S+"
        ));
        private final Map<String, String> customPatterns = new LinkedHashMap<>();

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public int getVisibleSuffixLength() {
            return visibleSuffixLength;
        }

        public void setVisibleSuffixLength(int visibleSuffixLength) {
            this.visibleSuffixLength = visibleSuffixLength;
        }

        public String getMaskCharacter() {
            return maskCharacter;
        }

        public void setMaskCharacter(String maskCharacter) {
            this.maskCharacter = maskCharacter;
        }

        public List<String> getSensitiveFieldNames() {
            return sensitiveFieldNames;
        }

        public List<String> getRegexPatterns() {
            return regexPatterns;
        }

        public Map<String, String> getCustomPatterns() {
            return customPatterns;
        }
    }

    public static class Mdc {
        private boolean traceIdEnabled = true;
        private boolean spanIdEnabled = true;
        private boolean correlationIdEnabled = true;

        public boolean isTraceIdEnabled() {
            return traceIdEnabled;
        }

        public void setTraceIdEnabled(boolean traceIdEnabled) {
            this.traceIdEnabled = traceIdEnabled;
        }

        public boolean isSpanIdEnabled() {
            return spanIdEnabled;
        }

        public void setSpanIdEnabled(boolean spanIdEnabled) {
            this.spanIdEnabled = spanIdEnabled;
        }

        public boolean isCorrelationIdEnabled() {
            return correlationIdEnabled;
        }

        public void setCorrelationIdEnabled(boolean correlationIdEnabled) {
            this.correlationIdEnabled = correlationIdEnabled;
        }
    }

    public static class Actuator {
        private boolean restrictLoggersEndpoint = true;
        private String loggersAdminRole = "BASE_ADMIN";

        public boolean isRestrictLoggersEndpoint() {
            return restrictLoggersEndpoint;
        }

        public void setRestrictLoggersEndpoint(boolean restrictLoggersEndpoint) {
            this.restrictLoggersEndpoint = restrictLoggersEndpoint;
        }

        public String getLoggersAdminRole() {
            return loggersAdminRole;
        }

        public void setLoggersAdminRole(String loggersAdminRole) {
            this.loggersAdminRole = loggersAdminRole;
        }
    }
}
