package com.enterprise.framework.core.exception;

/**
 * Authentication failure.
 */
public class AuthenticationException extends FrameworkException {

    public AuthenticationException(String message) {
        super(FrameworkErrorCode.AUTHENTICATION_ERROR, message);
    }
}
