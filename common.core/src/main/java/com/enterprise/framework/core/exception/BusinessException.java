package com.enterprise.framework.core.exception;

/**
 * Business rule violation.
 */
public class BusinessException extends FrameworkException {

    public BusinessException(ErrorCode errorCode) {
        super(errorCode);
    }

    public BusinessException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }

    public BusinessException(String message) {
        super(FrameworkErrorCode.BUSINESS_ERROR, message);
    }
}
