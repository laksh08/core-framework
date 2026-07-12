package com.enterprise.framework.rest.filter;

import com.enterprise.framework.logging.correlation.CorrelationIdContext;
import com.enterprise.framework.logging.masking.LogMasker;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Provides RequestLoggingFilter capabilities for the enterprise framework.
 */
@Component
@ConditionalOnProperty(prefix = "framework.rest", name = "request-logging-enabled", havingValue = "true")
public class RequestLoggingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);

    private final CorrelationIdContext correlationIdContext;
    private final LogMasker logMasker;

    public RequestLoggingFilter(CorrelationIdContext correlationIdContext, LogMasker logMasker) {
        this.correlationIdContext = correlationIdContext;
        this.logMasker = logMasker;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        long start = System.currentTimeMillis();
        try {
            filterChain.doFilter(request, response);
        } finally {
            String message = "method=%s path=%s status=%d durationMs=%d correlationId=%s".formatted(
                    request.getMethod(),
                    request.getRequestURI(),
                    response.getStatus(),
                    System.currentTimeMillis() - start,
                    correlationIdContext.getCurrentIdOrDefault("n/a")
            );
            log.info(logMasker.mask(message));
        }
    }
}
