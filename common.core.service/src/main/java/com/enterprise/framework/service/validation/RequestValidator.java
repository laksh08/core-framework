package com.enterprise.framework.service.validation;

import com.enterprise.framework.core.exception.ValidationException;
import com.enterprise.framework.service.config.ServiceProperties;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Validates request objects using Jakarta Bean Validation.
 */
@Component
public class RequestValidator {

    private final Validator validator;
    private final ServiceProperties serviceProperties;

    public RequestValidator(Validator validator, ServiceProperties serviceProperties) {
        this.validator = validator;
        this.serviceProperties = serviceProperties;
    }

    public <T> void validate(T request) {
        if (!serviceProperties.getValidation().isEnabled() || request == null) {
            return;
        }
        var violations = validator.validate(request);
        if (!violations.isEmpty()) {
            List<String> details = violations.stream()
                    .map(this::formatViolation)
                    .collect(Collectors.toList());
            throw new ValidationException("Request validation failed", details);
        }
    }

    private String formatViolation(ConstraintViolation<?> violation) {
        return violation.getPropertyPath() + ": " + violation.getMessage();
    }
}
