package com.enterprise.framework.core.exception;

/**
 * Standard framework error codes.
 */
public enum FrameworkErrorCode implements ErrorCode {

    VALIDATION_ERROR("SA-400", "Validation failed", ErrorCategory.VALIDATION, 400),
    AUTHENTICATION_ERROR("SA-401", "Authentication failed", ErrorCategory.AUTHENTICATION, 401),
    AUTHORIZATION_ERROR("SA-403", "Access denied", ErrorCategory.AUTHORIZATION, 403),
    BUSINESS_ERROR("SA-422", "Business rule violation", ErrorCategory.BUSINESS, 422),
    TECHNICAL_ERROR("SA-500", "Technical error", ErrorCategory.TECHNICAL, 500),
    PROVIDER_ERROR("SA-502", "Provider integration error", ErrorCategory.PROVIDER, 502),
    SOAP_FAULT("SA-500", "SOAP fault", ErrorCategory.SOAP_FAULT, 500),
    SYSTEM_ERROR("SA-500", "Unexpected system error", ErrorCategory.SYSTEM, 500);

    private final String code;
    private final String message;
    private final ErrorCategory category;
    private final int httpStatus;

    FrameworkErrorCode(String code, String message, ErrorCategory category, int httpStatus) {
        this.code = code;
        this.message = message;
        this.category = category;
        this.httpStatus = httpStatus;
    }

    @Override
    public String code() {
        return code;
    }

    @Override
    public String message() {
        return message;
    }

    @Override
    public ErrorCategory category() {
        return category;
    }

    @Override
    public int httpStatus() {
        return httpStatus;
    }
}
