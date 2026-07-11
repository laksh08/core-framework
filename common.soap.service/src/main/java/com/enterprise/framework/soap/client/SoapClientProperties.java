package com.enterprise.framework.soap.client;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Provides SoapClientProperties capabilities for the enterprise framework.
 */
@ConfigurationProperties(prefix = "soap.framework.client")
public class SoapClientProperties {

    private int connectTimeoutMs = 5000;
    private int readTimeoutMs = 30000;
    private String defaultUri;

    public int getConnectTimeoutMs() {
        return connectTimeoutMs;
    }

    public void setConnectTimeoutMs(int connectTimeoutMs) {
        this.connectTimeoutMs = connectTimeoutMs;
    }

    public int getReadTimeoutMs() {
        return readTimeoutMs;
    }

    public void setReadTimeoutMs(int readTimeoutMs) {
        this.readTimeoutMs = readTimeoutMs;
    }

    public String getDefaultUri() {
        return defaultUri;
    }

    public void setDefaultUri(String defaultUri) {
        this.defaultUri = defaultUri;
    }
}
