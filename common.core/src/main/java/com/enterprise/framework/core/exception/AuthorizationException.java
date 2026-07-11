package com.enterprise.framework.core.exception;

/**
 * Authorization failure.
 */
public class AuthorizationException extends FrameworkException {

    public AuthorizationException(String message) {
        super(FrameworkErrorCode.AUTHORIZATION_ERROR, message);
    }
}
