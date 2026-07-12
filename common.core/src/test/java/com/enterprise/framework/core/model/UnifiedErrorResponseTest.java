package com.enterprise.framework.core.model;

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
        var response = UnifiedErrorResponse.of(status);
        assertThat(response.returnStatus()).isEqualTo(status);
    }
}
