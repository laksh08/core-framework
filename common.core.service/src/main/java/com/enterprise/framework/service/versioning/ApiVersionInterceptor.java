package com.enterprise.framework.service.versioning;

import com.enterprise.framework.core.constants.FrameworkConstants;
import com.enterprise.framework.core.context.RequestContext;
import com.enterprise.framework.service.config.ServiceProperties;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Resolves API version from {@code X-API-Version} header (default v1).
 */
@Component
public class ApiVersionInterceptor implements HandlerInterceptor {

    private final ServiceProperties serviceProperties;

    public ApiVersionInterceptor(ServiceProperties serviceProperties) {
        this.serviceProperties = serviceProperties;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String resolvedVersion = request.getHeader(serviceProperties.getVersioning().getHeaderName());
        if (resolvedVersion == null || resolvedVersion.isBlank()) {
            resolvedVersion = serviceProperties.getVersioning().getDefaultVersion();
        }
        final String apiVersion = resolvedVersion;
        response.setHeader(FrameworkConstants.HEADER_API_VERSION, apiVersion);
        if (RequestContext.current().isEmpty()) {
            RequestContext.runWith(
                    RequestContext.of(null, apiVersion, java.util.Map.of()),
                    () -> request.setAttribute("framework.apiVersion", apiVersion)
            );
        }
        return true;
    }
}
