package com.enterprise.framework.logging.correlation;

import com.enterprise.framework.logging.mdc.MdcManager;

import java.util.Optional;

/**
 * Read-only access to the current correlation identifier from MDC.
 */
public class CorrelationIdContext {

    private final MdcManager mdcManager;

    public CorrelationIdContext(MdcManager mdcManager) {
        this.mdcManager = mdcManager;
    }

    public Optional<String> getCurrentId() {
        return mdcManager.get(MdcManager.CORRELATION_ID);
    }

    public String getCurrentIdOrDefault(String defaultValue) {
        return getCurrentId().orElse(defaultValue);
    }
}
