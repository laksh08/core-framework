package com.enterprise.framework.service.validation;

import com.enterprise.framework.core.constants.FrameworkConstants;
import com.enterprise.framework.core.context.RequestContext;
import com.enterprise.framework.core.exception.ValidationException;
import com.enterprise.framework.service.config.ServiceProperties;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Validates required and well-formed HTTP/SOAP headers.
 */
@Component
public class HeaderValidator {

    private static final Pattern CORRELATION_ID_PATTERN =
            Pattern.compile("^[A-Za-z0-9._-]{8,128}$");

    private final ServiceProperties serviceProperties;

    public HeaderValidator(ServiceProperties serviceProperties) {
        this.serviceProperties = serviceProperties;
    }

    public void validate(Map<String, String> headers) {
        if (!serviceProperties.getValidation().isValidateHeaders() || headers == null) {
            return;
        }
        if (serviceProperties.getValidation().isValidateCorrelationId()) {
            String correlationId = headers.getOrDefault(
                    FrameworkConstants.HEADER_CORRELATION_ID,
                    headers.get(FrameworkConstants.HEADER_CORRELATION_ID.toLowerCase())
            );
            validateCorrelationId(correlationId);
        }
    }

    public void validateCorrelationId(String correlationId) {
        if (!StringUtils.hasText(correlationId)) {
            throw new ValidationException("Missing correlation id header: " + FrameworkConstants.HEADER_CORRELATION_ID);
        }
        if (!CORRELATION_ID_PATTERN.matcher(correlationId).matches() && !isUuid(correlationId)) {
            throw new ValidationException("Invalid correlation id format: " + correlationId);
        }
    }

    public String resolveOrGenerateCorrelationId(Map<String, String> headers) {
        if (headers == null) {
            return UUID.randomUUID().toString();
        }
        String correlationId = headers.get(FrameworkConstants.HEADER_CORRELATION_ID);
        if (!StringUtils.hasText(correlationId)) {
            correlationId = headers.get(FrameworkConstants.HEADER_CORRELATION_ID.toLowerCase());
        }
        return StringUtils.hasText(correlationId) ? correlationId : UUID.randomUUID().toString();
    }

    public RequestContext buildContext(Map<String, String> headers) {
        String correlationId = resolveOrGenerateCorrelationId(headers);
        String apiVersion = headers.getOrDefault(
                FrameworkConstants.HEADER_API_VERSION,
                serviceProperties.getVersioning().getDefaultVersion()
        );
        return RequestContext.of(correlationId, apiVersion, headers);
    }

    private boolean isUuid(String value) {
        try {
            UUID.fromString(value);
            return true;
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }
}
