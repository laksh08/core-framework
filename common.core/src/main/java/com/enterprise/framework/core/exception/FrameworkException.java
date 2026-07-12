package com.enterprise.framework.core.exception;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Base unchecked exception for all framework and domain errors.
 */
public class FrameworkException extends RuntimeException {

    private final ErrorCode errorCode;
    private final List<String> errorDetails;

    public FrameworkException(ErrorCode errorCode) {
        super(errorCode.message());
        this.errorCode = errorCode;
        this.errorDetails = new ArrayList<>();
    }

    public FrameworkException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
        this.errorDetails = new ArrayList<>();
    }

    public FrameworkException(ErrorCode errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.errorDetails = new ArrayList<>();
    }

    public FrameworkException(ErrorCode errorCode, List<String> errorDetails) {
        super(errorCode.message());
        this.errorCode = errorCode;
        this.errorDetails = new ArrayList<>(errorDetails);
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }

    public List<String> getErrorDetails() {
        return Collections.unmodifiableList(errorDetails);
    }

    public FrameworkException addDetail(String detail) {
        this.errorDetails.add(detail);
        return this;
    }
}
