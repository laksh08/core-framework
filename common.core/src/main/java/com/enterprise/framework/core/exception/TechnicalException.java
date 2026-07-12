package com.enterprise.framework.core.exception;

/**
 * Infrastructure or unexpected technical failure.
 */
public class TechnicalException extends FrameworkException {

    public TechnicalException(ErrorCode errorCode) {
        super(errorCode);
    }

    public TechnicalException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }

    public TechnicalException(String message, Throwable cause) {
        super(FrameworkErrorCode.TECHNICAL_ERROR, message, cause);
    }
}
