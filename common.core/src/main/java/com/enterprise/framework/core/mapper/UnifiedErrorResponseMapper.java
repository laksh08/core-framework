package com.enterprise.framework.core.mapper;

import com.enterprise.framework.core.exception.ErrorCategory;
import com.enterprise.framework.core.exception.FrameworkException;
import com.enterprise.framework.core.model.ReturnStatus;
import com.enterprise.framework.core.model.UnifiedErrorResponse;

/**
 * Maps framework exceptions to unified error responses.
 */
public final class UnifiedErrorResponseMapper {

    private UnifiedErrorResponseMapper() {
    }

    public static UnifiedErrorResponse fromException(Throwable throwable) {
        if (throwable instanceof FrameworkException frameworkException) {
            return UnifiedErrorResponse.of(
                    ReturnStatus.builder()
                            .errorCode(frameworkException.getErrorCode().code())
                            .errorMessage(frameworkException.getMessage())
                            .errorCategory(frameworkException.getErrorCode().category())
                            .errorDetails(frameworkException.getErrorDetails())
                            .build()
            );
        }
        return UnifiedErrorResponse.of(
                ReturnStatus.builder()
                        .errorCode("SA-500")
                        .errorMessage(throwable.getMessage() == null ? "Unexpected error" : throwable.getMessage())
                        .errorCategory(ErrorCategory.SYSTEM)
                        .build()
        );
    }
}
