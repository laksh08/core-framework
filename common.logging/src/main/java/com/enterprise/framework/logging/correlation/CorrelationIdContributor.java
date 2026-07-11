package com.enterprise.framework.logging.correlation;

import java.util.Map;

/**
 * SPI for extending MDC with additional correlation context.
 */
public interface CorrelationIdContributor {

    void contribute(Map<String, String> mdc);
}
