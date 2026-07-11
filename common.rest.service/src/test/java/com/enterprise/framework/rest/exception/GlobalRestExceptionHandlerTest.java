package com.enterprise.framework.rest.exception;

import com.enterprise.framework.core.exception.ValidationException;
import com.enterprise.framework.core.model.UnifiedErrorResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalRestExceptionHandlerTest {

    @Test
    void mapsValidationExceptionToBadRequest() {
        GlobalRestExceptionHandler handler = new GlobalRestExceptionHandler(List.of());
        ResponseEntity<UnifiedErrorResponse> response =
                handler.handleValidation(new ValidationException("invalid"));
        assertThat(response.getStatusCode().value()).isEqualTo(400);
        assertThat(response.getBody().returnStatus().returnCode()).isEqualTo("F");
    }
}
