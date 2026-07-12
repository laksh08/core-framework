package com.enterprise.framework.core.mapper;

import com.enterprise.framework.core.exception.BusinessException;
import com.enterprise.framework.core.exception.ValidationException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UnifiedErrorResponseMapperTest {

    @Test
    void mapsValidationExceptionToUnifiedResponse() {
        var response = UnifiedErrorResponseMapper.fromException(
                new ValidationException("Invalid field", java.util.List.of("name: required"))
        );

        assertThat(response.returnStatus().returnCode()).isEqualTo("F");
        assertThat(response.returnStatus().errorCode()).isEqualTo("SA-400");
        assertThat(response.returnStatus().errorCategory()).isEqualTo("VALIDATION");
        assertThat(response.returnStatus().errorDetails()).contains("name: required");
    }

    @Test
    void mapsBusinessException() {
        var response = UnifiedErrorResponseMapper.fromException(new BusinessException("Order not found"));

        assertThat(response.returnStatus().errorCode()).isEqualTo("SA-422");
        assertThat(response.returnStatus().errorMessage()).isEqualTo("Order not found");
    }
}
