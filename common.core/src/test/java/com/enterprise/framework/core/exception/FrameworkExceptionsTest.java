package com.enterprise.framework.core.exception;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for framework exception types.
 */
class FrameworkExceptionsTest {

    @Test
    void businessExceptionUsesDefaultCode() {
        var ex = new BusinessException("rule violated");
        assertThat(ex.getMessage()).isEqualTo("rule violated");
        assertThat(ex.getErrorCode()).isEqualTo(FrameworkErrorCode.BUSINESS_ERROR);
        assertThat(ex.getErrorCode().category()).isEqualTo(ErrorCategory.BUSINESS);
    }

    @Test
    void technicalExceptionCarriesCode() {
        var ex = new TechnicalException(FrameworkErrorCode.TECHNICAL_ERROR, "failure");
        assertThat(ex.getErrorCode()).isEqualTo(FrameworkErrorCode.TECHNICAL_ERROR);
        assertThat(ex.getErrorCode().category()).isEqualTo(ErrorCategory.TECHNICAL);
    }

    @Test
    void validationExceptionHasDetails() {
        var ex = new ValidationException("invalid", java.util.List.of("field: required"));
        assertThat(ex.getErrorDetails()).containsExactly("field: required");
        assertThat(ex.getErrorCode().category()).isEqualTo(ErrorCategory.VALIDATION);
    }

    @Test
    void authenticationAndAuthorizationExceptions() {
        assertThat(new AuthenticationException("denied").getErrorCode().category()).isEqualTo(ErrorCategory.AUTHENTICATION);
        assertThat(new AuthorizationException("forbidden").getErrorCode().category()).isEqualTo(ErrorCategory.AUTHORIZATION);
    }

    @Test
    void providerAndSoapFaultExceptions() {
        assertThat(new ProviderException("upstream").getErrorCode().category()).isEqualTo(ErrorCategory.PROVIDER);
        assertThat(new SoapFaultException("fault").getErrorCode().category()).isEqualTo(ErrorCategory.SOAP_FAULT);
    }

    @Test
    void frameworkExceptionSupportsCause() {
        var cause = new IllegalStateException("root");
        var ex = new FrameworkException(FrameworkErrorCode.SYSTEM_ERROR, "wrapped", cause);
        assertThat(ex.getCause()).isSameAs(cause);
    }

    @Test
    void errorCategoryAndCodesAreStable() {
        assertThat(ErrorCategory.values()).isNotEmpty();
        assertThat(FrameworkErrorCode.VALIDATION_ERROR.code()).startsWith("SA-");
        assertThat(FrameworkErrorCode.VALIDATION_ERROR.message()).isEqualTo("Validation failed");
    }
}
