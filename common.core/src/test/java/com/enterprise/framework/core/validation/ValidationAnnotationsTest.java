package com.enterprise.framework.core.validation;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ValidationAnnotationsTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

  record SampleRequest(
            @NoScript @NoHtml @NoSqlInjection String name,
            @AllowedValues({"ACTIVE", "INACTIVE"}) String status
    ) {
    }

    @Test
    void rejectsScriptContent() {
        var violations = validator.validate(new SampleRequest("<script>alert(1)</script>", "ACTIVE"));
        assertThat(violations).isNotEmpty();
    }

    @Test
    void acceptsValidRequest() {
        var violations = validator.validate(new SampleRequest("John", "ACTIVE"));
        assertThat(violations).isEmpty();
    }

    @Test
    void rejectsDisallowedStatus() {
        var violations = validator.validate(new SampleRequest("John", "UNKNOWN"));
        assertThat(violations).extracting(v -> v.getPropertyPath().toString()).contains("status");
    }
}
