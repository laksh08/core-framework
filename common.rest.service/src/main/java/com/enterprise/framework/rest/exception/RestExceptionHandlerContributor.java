package com.enterprise.framework.rest.exception;

import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * SPI for extending the global REST exception handler with additional mappings.
 */
public interface RestExceptionHandlerContributor {

    void contribute(RestControllerAdvice advice);
}
