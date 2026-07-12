package com.enterprise.framework.rest.controller;

import com.enterprise.framework.core.model.ServiceResult;
import com.enterprise.framework.rest.api.ApiResponse;
import org.springframework.http.ResponseEntity;

/**
 * Support utilities for REST controllers.
 */
public final class RestControllerSupport {

    private RestControllerSupport() {
    }

    public static <T> ResponseEntity<ApiResponse<T>> fromResult(ServiceResult<T> result, String correlationId) {
        return ResponseEntity.ok(ApiResponse.of(result.getData(), correlationId));
    }
}
