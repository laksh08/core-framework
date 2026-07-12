package com.enterprise.framework.service.web;

import com.enterprise.framework.core.constants.FrameworkConstants;
import com.enterprise.framework.service.validation.HeaderValidator;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Normalizes multi-value headers to comma-separated strings and binds {@link com.enterprise.framework.core.context.RequestContext}.
 */
@Component
public class HeaderInterceptor implements HandlerInterceptor {

    private final HeaderValidator headerValidator;

    public HeaderInterceptor(HeaderValidator headerValidator) {
        this.headerValidator = headerValidator;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        Map<String, String> normalized = normalizeHeaders(request);
        var context = headerValidator.buildContext(normalized);
        response.setHeader(FrameworkConstants.HEADER_CORRELATION_ID, context.correlationId());
        response.setHeader(FrameworkConstants.HEADER_API_VERSION, context.apiVersion());
        com.enterprise.framework.core.context.RequestContext.runWith(context, () -> {
            request.setAttribute("framework.requestContext", context);
        });
        return true;
    }

    public static Map<String, String> normalizeHeaders(HttpServletRequest request) {
        Map<String, List<String>> multi = new LinkedHashMap<>();
        Enumeration<String> names = request.getHeaderNames();
        while (names.hasMoreElements()) {
            String name = names.nextElement();
            List<String> values = Collections.list(request.getHeaders(name));
            multi.put(name, values);
        }
        return multi.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        e -> String.join(",", e.getValue()),
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
    }
}
