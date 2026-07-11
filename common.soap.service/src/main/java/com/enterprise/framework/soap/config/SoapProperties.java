package com.enterprise.framework.soap.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * Provides SoapProperties capabilities for the enterprise framework.
 */
@ConfigurationProperties(prefix = "soap.framework")
public class SoapProperties {

    public static final String CONFIG_PREFIX = "soap.framework";

    private boolean enabled = true;
    private String servletMapping = "/ws/*";
    private final Wsdl wsdl = new Wsdl();
    private final Logging logging = new Logging();
    private final Response response = new Response();
    private final List<String> jaxbPackages = new ArrayList<>(List.of("com.enterprise.framework.soap.generated.demo"));

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getServletMapping() {
        return servletMapping;
    }

    public void setServletMapping(String servletMapping) {
        this.servletMapping = servletMapping;
    }

    public Wsdl getWsdl() {
        return wsdl;
    }

    public Logging getLogging() {
        return logging;
    }

    public Response getResponse() {
        return response;
    }

    public List<String> getJaxbPackages() {
        return jaxbPackages;
    }

    public static class Wsdl {
        private boolean enabled = true;
        private String location = "/ws/demo.wsdl";

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getLocation() {
            return location;
        }

        public void setLocation(String location) {
            this.location = location;
        }
    }

    public static class Logging {
        private boolean enabled = true;
        private boolean maskPayload = true;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public boolean isMaskPayload() {
            return maskPayload;
        }

        public void setMaskPayload(boolean maskPayload) {
            this.maskPayload = maskPayload;
        }
    }

    public static class Response {
        private boolean stripNamespaces = true;
        private String payloadPrefix = "";

        public boolean isStripNamespaces() {
            return stripNamespaces;
        }

        public void setStripNamespaces(boolean stripNamespaces) {
            this.stripNamespaces = stripNamespaces;
        }

        public String getPayloadPrefix() {
            return payloadPrefix;
        }

        public void setPayloadPrefix(String payloadPrefix) {
            this.payloadPrefix = payloadPrefix;
        }
    }
}
