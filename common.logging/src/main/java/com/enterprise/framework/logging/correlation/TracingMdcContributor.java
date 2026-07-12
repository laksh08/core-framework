package com.enterprise.framework.logging.correlation;

import com.enterprise.framework.logging.config.LoggingProperties;
import com.enterprise.framework.logging.mdc.MdcManager;
import io.micrometer.tracing.Tracer;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;

/**
 * Adds trace and span identifiers to MDC when Micrometer tracing is available.
 */
@ConditionalOnClass(Tracer.class)
public class TracingMdcContributor implements CorrelationIdContributor {

    private final Tracer tracer;
    private final LoggingProperties properties;

    public TracingMdcContributor(Tracer tracer, LoggingProperties properties) {
        this.tracer = tracer;
        this.properties = properties;
    }

    @Override
    public void contribute(java.util.Map<String, String> mdc) {
        var span = tracer.currentSpan();
        if (span == null) {
            return;
        }
        if (properties.getMdc().isTraceIdEnabled()) {
            mdc.put(MdcManager.TRACE_ID, span.context().traceId());
        }
        if (properties.getMdc().isSpanIdEnabled()) {
            mdc.put(MdcManager.SPAN_ID, span.context().spanId());
        }
    }
}
