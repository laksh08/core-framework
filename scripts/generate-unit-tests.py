#!/usr/bin/env python3
"""Generates unit tests for framework model, exception, and enum types."""

from __future__ import annotations

import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]

EXCEPTION_TESTS = '''package com.enterprise.framework.core.exception;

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
        assertThat(ex.getCategory()).isEqualTo(ErrorCategory.BUSINESS);
    }

    @Test
    void technicalExceptionCarriesCode() {
        var ex = new TechnicalException(FrameworkErrorCode.INTERNAL_ERROR, "failure");
        assertThat(ex.getErrorCode()).isEqualTo(FrameworkErrorCode.INTERNAL_ERROR);
        assertThat(ex.getCategory()).isEqualTo(ErrorCategory.TECHNICAL);
    }

    @Test
    void validationExceptionHasDetails() {
        var ex = new ValidationException("invalid", java.util.List.of("field: required"));
        assertThat(ex.getDetails()).containsExactly("field: required");
        assertThat(ex.getCategory()).isEqualTo(ErrorCategory.VALIDATION);
    }

    @Test
    void authenticationAndAuthorizationExceptions() {
        assertThat(new AuthenticationException("denied").getCategory()).isEqualTo(ErrorCategory.AUTHENTICATION);
        assertThat(new AuthorizationException("forbidden").getCategory()).isEqualTo(ErrorCategory.AUTHORIZATION);
    }

    @Test
    void providerAndSoapFaultExceptions() {
        assertThat(new ProviderException("upstream").getCategory()).isEqualTo(ErrorCategory.PROVIDER);
        assertThat(new SoapFaultException("fault").getCategory()).isEqualTo(ErrorCategory.SOAP_FAULT);
    }

    @Test
    void frameworkExceptionSupportsCause() {
        var cause = new IllegalStateException("root");
        var ex = new FrameworkException(FrameworkErrorCode.INTERNAL_ERROR, "wrapped", cause);
        assertThat(ex.getCause()).isSameAs(cause);
    }

    @Test
    void errorCategoryAndCodesAreStable() {
        assertThat(ErrorCategory.values()).isNotEmpty();
        assertThat(FrameworkErrorCode.VALIDATION_ERROR.code()).startsWith("SA-");
        assertThat(ErrorCode.of("SA-400", "bad", ErrorCategory.VALIDATION).message()).isEqualTo("bad");
    }
}
'''

MODEL_TESTS = {
    "ServiceResultTest.java": '''package com.enterprise.framework.core.model;

import com.enterprise.framework.core.exception.FrameworkErrorCode;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link ServiceResult}.
 */
class ServiceResultTest {

    @Test
    void successResultContainsData() {
        var result = ServiceResult.success("ok");
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getData()).isEqualTo("ok");
    }

    @Test
    void failureResultContainsError() {
        var result = ServiceResult.failure(FrameworkErrorCode.BUSINESS_ERROR, "failed");
        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getMessage()).isEqualTo("failed");
        assertThat(result.getErrorCode()).isEqualTo(FrameworkErrorCode.BUSINESS_ERROR);
    }
}
''',
    "ReturnStatusTest.java": '''package com.enterprise.framework.core.model;

import com.enterprise.framework.core.constants.FrameworkConstants;
import com.enterprise.framework.core.exception.ErrorCategory;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link ReturnStatus}.
 */
class ReturnStatusTest {

    @Test
    void successStatusUsesPassCode() {
        assertThat(ReturnStatus.success().returnCode()).isEqualTo(FrameworkConstants.RETURN_CODE_PASS);
    }

    @Test
    void failureStatusCapturesDetails() {
        var status = ReturnStatus.failure("SA-400", "bad", ErrorCategory.VALIDATION, List.of("a"));
        assertThat(status.returnCode()).isEqualTo(FrameworkConstants.RETURN_CODE_FAIL);
        assertThat(status.errorDetails()).containsExactly("a");
    }

    @Test
    void builderProducesImmutableDetails() {
        var status = ReturnStatus.builder()
                .errorCode("SA-500")
                .errorMessage("err")
                .errorCategory(ErrorCategory.TECHNICAL)
                .addDetail("one")
                .build();
        assertThat(status.errorCode()).isEqualTo("SA-500");
        assertThat(status.errorDetails()).containsExactly("one");
    }
}
''',
    "UnifiedErrorResponseTest.java": '''package com.enterprise.framework.core.model;

import com.enterprise.framework.core.exception.ErrorCategory;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link UnifiedErrorResponse}.
 */
class UnifiedErrorResponseTest {

    @Test
    void wrapsReturnStatus() {
        var status = ReturnStatus.failure("SA-400", "bad", ErrorCategory.VALIDATION, List.of("x"));
        var response = new UnifiedErrorResponse(status);
        assertThat(response.returnStatus()).isEqualTo(status);
    }
}
''',
    "FrameworkConstantsTest.java": '''package com.enterprise.framework.core.constants;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link FrameworkConstants}.
 */
class FrameworkConstantsTest {

    @Test
    void headerNamesAreDefined() {
        assertThat(FrameworkConstants.HEADER_CORRELATION_ID).isNotBlank();
        assertThat(FrameworkConstants.RETURN_CODE_PASS).isEqualTo("P");
        assertThat(FrameworkConstants.RETURN_CODE_FAIL).isEqualTo("F");
    }
}
''',
    "CorePropertiesTest.java": '''package com.enterprise.framework.core.config;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link CoreProperties}.
 */
class CorePropertiesTest {

    @Test
    void defaultsAreApplied() {
        var properties = new CoreProperties();
        assertThat(properties.getDefaultApiVersion()).isNotBlank();
    }
}
''',
    "CommonCoreAutoConfigurationTest.java": '''package com.enterprise.framework.core.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link CommonCoreAutoConfiguration}.
 */
class CommonCoreAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(CommonCoreAutoConfiguration.class));

    @Test
    void loadsCoreProperties() {
        contextRunner.run(context -> assertThat(context).hasSingleBean(CoreProperties.class));
    }
}
''',
}


def write_if_missing(path: Path, content: str) -> bool:
    if path.exists():
        return False
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(content, encoding="utf-8")
    return True


def main() -> None:
    test_dir = ROOT / "common.core/src/test/java/com/enterprise/framework/core"
    created = 0
    if write_if_missing(test_dir / "exception/FrameworkExceptionsTest.java", EXCEPTION_TESTS):
        created += 1
    for name, content in MODEL_TESTS.items():
        subdir = "model" if "model" in content else "config" if "config" in content else "constants"
        if name == "FrameworkConstantsTest.java":
            subdir = "constants"
        elif name == "CorePropertiesTest.java" or name == "CommonCoreAutoConfigurationTest.java":
            subdir = "config"
        else:
            subdir = "model"
        if write_if_missing(test_dir / subdir / name, content):
            created += 1
    print(f"Created {created} test files")


if __name__ == "__main__":
    main()
