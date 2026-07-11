package com.enterprise.framework.core.exception;

/**
 * External provider / integration failure.
 */
public class ProviderException extends FrameworkException {

    public ProviderException(String message) {
        super(FrameworkErrorCode.PROVIDER_ERROR, message);
    }

    public ProviderException(String message, Throwable cause) {
        super(FrameworkErrorCode.PROVIDER_ERROR, message, cause);
    }
}
