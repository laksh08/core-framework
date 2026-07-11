package com.enterprise.framework.core.exception;

/**
 * Contract for domain and framework error codes.
 */
public interface ErrorCode {

    String code();

    String message();

    ErrorCategory category();

    default int httpStatus() {
        return 500;
    }
}
