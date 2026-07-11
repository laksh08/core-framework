package com.enterprise.framework.core.exception;

/**
 * High-level error categories for unified error responses.
 */
public enum ErrorCategory {
    BUSINESS,
    TECHNICAL,
    VALIDATION,
    AUTHENTICATION,
    AUTHORIZATION,
    PROVIDER,
    SOAP_FAULT,
    SYSTEM
}
