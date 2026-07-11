package com.enterprise.framework.rest.api;

import java.time.Instant;
import java.util.List;

/**
 * Immutable value object ApiResponse.
 */
public record ApiResponse<T>(T data, Meta meta) {

    public static <T> ApiResponse<T> of(T data, String correlationId) {
        return new ApiResponse<>(data, new Meta(correlationId, Instant.now()));
    }

    public record Meta(String correlationId, Instant timestamp) {
    }
}
