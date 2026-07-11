package com.enterprise.framework.logging.correlation;

import com.enterprise.framework.logging.config.LoggingProperties;
import com.enterprise.framework.logging.mdc.MdcManager;
import io.micrometer.tracing.Tracer;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Servlet filter that establishes correlation and tracing MDC for each request.
 */
public class CorrelationIdFilter implements Filter {

    private final LoggingProperties properties;
    private final MdcManager mdcManager;
    private final List<CorrelationIdContributor> contributors;
    private final Tracer tracer;

    public CorrelationIdFilter(
            LoggingProperties properties,
            MdcManager mdcManager,
            List<CorrelationIdContributor> contributors,
            Tracer tracer
    ) {
        this.properties = properties;
        this.mdcManager = mdcManager;
        this.contributors = contributors;
        this.tracer = tracer;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        if (!(request instanceof HttpServletRequest httpRequest)
                || !(response instanceof HttpServletResponse httpResponse)) {
            chain.doFilter(request, response);
            return;
        }

        Map<String, String> context = new HashMap<>();
        if (properties.getMdc().isCorrelationIdEnabled()) {
            String correlationId = resolveCorrelationId(httpRequest);
            context.put(MdcManager.CORRELATION_ID, correlationId);
            httpResponse.setHeader(properties.getCorrelationHeader(), correlationId);
        }
        context.put(MdcManager.SERVICE_NAME, properties.getServiceName());
        enrichTracing(context);
        contributors.forEach(contributor -> contributor.contribute(context));

        Map<String, String> previous = mdcManager.copyOfContextMap();
        try {
            mdcManager.setContextMap(context);
            chain.doFilter(request, response);
        } finally {
            mdcManager.setContextMap(previous);
        }
    }

    private String resolveCorrelationId(HttpServletRequest request) {
        String header = properties.getCorrelationHeader();
        String correlationId = request.getHeader(header);
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = request.getHeader(header.toLowerCase());
        }
        return (correlationId == null || correlationId.isBlank())
                ? UUID.randomUUID().toString()
                : correlationId;
    }

    private void enrichTracing(Map<String, String> context) {
        if (tracer == null) {
            return;
        }
        var currentSpan = tracer.currentSpan();
        if (currentSpan == null) {
            return;
        }
        if (properties.getMdc().isTraceIdEnabled()) {
            context.put(MdcManager.TRACE_ID, currentSpan.context().traceId());
        }
        if (properties.getMdc().isSpanIdEnabled()) {
            context.put(MdcManager.SPAN_ID, currentSpan.context().spanId());
        }
    }
}
