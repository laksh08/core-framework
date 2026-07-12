package com.enterprise.framework.logging.correlation;

import java.util.Map;

/**
 * Default no-op contributor used when no SPI implementations are registered.
 */
public final class NoOpCorrelationIdContributor implements CorrelationIdContributor {

    @Override
    public void contribute(Map<String, String> mdc) {
        // no-op
    }
}
