package com.enterprise.framework.core.model;

import com.enterprise.framework.core.constants.FrameworkConstants;
import com.enterprise.framework.core.exception.ErrorCategory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Unified return status envelope used by REST and SOAP transports.
 */
public record ReturnStatus(
        String returnCode,
        String errorCode,
        String errorMessage,
        String errorCategory,
        List<String> errorDetails
) {

    public ReturnStatus {
        errorDetails = errorDetails == null ? List.of() : List.copyOf(errorDetails);
    }

    public static ReturnStatus success() {
        return new ReturnStatus(FrameworkConstants.RETURN_CODE_PASS, null, null, null, List.of());
    }

    public static ReturnStatus failure(
            String errorCode,
            String errorMessage,
            ErrorCategory category,
            List<String> details
    ) {
        return new ReturnStatus(
                FrameworkConstants.RETURN_CODE_FAIL,
                errorCode,
                errorMessage,
                category.name(),
                details == null ? List.of() : List.copyOf(details)
        );
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String returnCode = FrameworkConstants.RETURN_CODE_FAIL;
        private String errorCode;
        private String errorMessage;
        private String errorCategory;
        private final List<String> errorDetails = new ArrayList<>();

        public Builder returnCode(String returnCode) {
            this.returnCode = returnCode;
            return this;
        }

        public Builder errorCode(String errorCode) {
            this.errorCode = errorCode;
            return this;
        }

        public Builder errorMessage(String errorMessage) {
            this.errorMessage = errorMessage;
            return this;
        }

        public Builder errorCategory(ErrorCategory category) {
            this.errorCategory = category.name();
            return this;
        }

        public Builder addDetail(String detail) {
            this.errorDetails.add(detail);
            return this;
        }

        public Builder errorDetails(List<String> details) {
            this.errorDetails.clear();
            if (details != null) {
                this.errorDetails.addAll(details);
            }
            return this;
        }

        public ReturnStatus build() {
            return new ReturnStatus(
                    returnCode,
                    errorCode,
                    errorMessage,
                    errorCategory,
                    Collections.unmodifiableList(new ArrayList<>(errorDetails))
            );
        }
    }
}
