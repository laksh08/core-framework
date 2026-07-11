package com.enterprise.framework.rest.api;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link ApiErrorResponse}.
 */
class ApiErrorResponseTest {

    @Test
    void buildsFailureEnvelope() {
        ApiErrorResponse response = ApiErrorResponse.of("SA-400", "bad", "VALIDATION", List.of("field"));
        assertThat(response.returnStatus().errorCode()).isEqualTo("SA-400");
        assertThat(response.returnStatus().errorDetails()).containsExactly("field");
    }
}
