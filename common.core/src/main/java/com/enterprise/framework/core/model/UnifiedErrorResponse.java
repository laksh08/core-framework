package com.enterprise.framework.core.model;

/**
 * Unified error response envelope for REST and SOAP fault payloads.
 */
public record UnifiedErrorResponse(ReturnStatus returnStatus) {

    public static UnifiedErrorResponse of(ReturnStatus returnStatus) {
        return new UnifiedErrorResponse(returnStatus);
    }

    public static UnifiedErrorResponse success() {
        return new UnifiedErrorResponse(ReturnStatus.success());
    }
}
