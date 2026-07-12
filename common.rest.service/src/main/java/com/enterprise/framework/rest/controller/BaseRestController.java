package com.enterprise.framework.rest.controller;

import com.enterprise.framework.core.model.ServiceResult;
import com.enterprise.framework.logging.correlation.CorrelationIdContext;
import com.enterprise.framework.rest.api.ApiResponse;
import com.enterprise.framework.rest.api.PageResponse;
import org.springframework.http.ResponseEntity;

import java.util.List;

/**
 * Base REST controller with standard response helpers.
 */
public abstract class BaseRestController {

    private final CorrelationIdContext correlationIdContext;

    protected BaseRestController(CorrelationIdContext correlationIdContext) {
        this.correlationIdContext = correlationIdContext;
    }

    protected <T> ResponseEntity<ApiResponse<T>> ok(T data) {
        return ResponseEntity.ok(ApiResponse.of(data, correlationId()));
    }

    protected <T> ResponseEntity<ApiResponse<T>> ok(ServiceResult<T> result) {
        return ok(result.getData());
    }

    protected <T> ResponseEntity<PageResponse<T>> page(List<T> content, int page, int size, long total) {
        return ResponseEntity.ok(PageResponse.of(content, page, size, total));
    }

    protected String correlationId() {
        return correlationIdContext.getCurrentIdOrDefault("unknown");
    }
}
