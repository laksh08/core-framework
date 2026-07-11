package com.enterprise.framework.rest.api;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link ApiResponse}.
 */
class ApiResponseTest {

    @Test
    void wrapsDataWithMetadata() {
        ApiResponse<String> response = ApiResponse.of("payload", "corr-123");
        assertThat(response.data()).isEqualTo("payload");
        assertThat(response.meta().correlationId()).isEqualTo("corr-123");
        assertThat(response.meta().timestamp()).isNotNull();
    }
}
