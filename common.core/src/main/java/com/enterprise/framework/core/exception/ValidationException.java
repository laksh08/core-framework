package com.enterprise.framework.core.exception;

import java.util.List;

/**
 * Input validation failure.
 */
public class ValidationException extends FrameworkException {

    public ValidationException(String message) {
        super(FrameworkErrorCode.VALIDATION_ERROR, message);
    }

    public ValidationException(String message, List<String> details) {
        super(FrameworkErrorCode.VALIDATION_ERROR, details);
    }
}
