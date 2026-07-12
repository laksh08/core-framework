package com.enterprise.framework.core.model;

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
