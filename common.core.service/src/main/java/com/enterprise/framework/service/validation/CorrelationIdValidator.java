package com.enterprise.framework.service.validation;

import com.enterprise.framework.core.constants.FrameworkConstants;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Dedicated correlation id validator delegating to {@link HeaderValidator}.
 */
@Component
public class CorrelationIdValidator {

    private final HeaderValidator headerValidator;

    public CorrelationIdValidator(HeaderValidator headerValidator) {
        this.headerValidator = headerValidator;
    }

    public void validate(Map<String, String> headers) {
        String correlationId = headers == null ? null : headers.get(FrameworkConstants.HEADER_CORRELATION_ID);
        headerValidator.validateCorrelationId(correlationId);
    }
}
