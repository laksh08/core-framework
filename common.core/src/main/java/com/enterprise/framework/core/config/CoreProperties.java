package com.enterprise.framework.core.config;

import com.enterprise.framework.core.constants.FrameworkConstants;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Core framework configuration properties.
 */
@ConfigurationProperties(prefix = FrameworkConstants.CONFIG_PREFIX)
public class CoreProperties {

    private String defaultApiVersion = FrameworkConstants.DEFAULT_API_VERSION;
    private boolean virtualThreadsEnabled = true;

    public String getDefaultApiVersion() {
        return defaultApiVersion;
    }

    public void setDefaultApiVersion(String defaultApiVersion) {
        this.defaultApiVersion = defaultApiVersion;
    }

    public boolean isVirtualThreadsEnabled() {
        return virtualThreadsEnabled;
    }

    public void setVirtualThreadsEnabled(boolean virtualThreadsEnabled) {
        this.virtualThreadsEnabled = virtualThreadsEnabled;
    }
}
