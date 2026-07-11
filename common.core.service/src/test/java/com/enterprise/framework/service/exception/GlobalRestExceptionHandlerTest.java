package com.enterprise.framework.service.exception;

import com.enterprise.framework.core.exception.ValidationException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalRestExceptionHandlerTest {

    private final GlobalRestExceptionHandler handler = new GlobalRestExceptionHandler();

    @Test
    void returnsUnifiedErrorResponseForValidation() {
        var response = handler.handleValidation(new ValidationException("bad input"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().returnStatus().returnCode()).isEqualTo("F");
        assertThat(response.getBody().returnStatus().errorCode()).isEqualTo("SA-400");
    }
}
