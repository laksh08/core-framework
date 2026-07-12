package com.enterprise.framework.core.model;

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
