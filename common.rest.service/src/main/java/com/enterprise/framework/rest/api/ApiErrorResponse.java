package com.enterprise.framework.rest.api;

import com.enterprise.framework.core.model.ReturnStatus;
import com.enterprise.framework.core.model.UnifiedErrorResponse;

import java.util.List;

/**
 * Immutable value object ApiErrorResponse.
 */
public record ApiErrorResponse(ReturnStatus returnStatus) {

    public static ApiErrorResponse from(UnifiedErrorResponse response) {
        return new ApiErrorResponse(response.returnStatus());
    }

    public static ApiErrorResponse of(String errorCode, String message, String category, List<String> details) {
        return new ApiErrorResponse(new ReturnStatus(
                "F",
                errorCode,
                message,
                category,
                details
        ));
    }
}
