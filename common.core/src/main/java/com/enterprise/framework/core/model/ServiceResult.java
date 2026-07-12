package com.enterprise.framework.core.model;

import com.enterprise.framework.core.exception.ErrorCode;

/**
 * Discriminated service result for domain layer operations.
 */
public final class ServiceResult<T> {

    private final boolean success;
    private final T data;
    private final ErrorCode errorCode;
    private final String message;

    private ServiceResult(boolean success, T data, ErrorCode errorCode, String message) {
        this.success = success;
        this.data = data;
        this.errorCode = errorCode;
        this.message = message;
    }

    public static <T> ServiceResult<T> success(T data) {
        return new ServiceResult<>(true, data, null, null);
    }

    public static <T> ServiceResult<T> failure(ErrorCode errorCode) {
        return new ServiceResult<>(false, null, errorCode, errorCode.message());
    }

    public static <T> ServiceResult<T> failure(ErrorCode errorCode, String message) {
        return new ServiceResult<>(false, null, errorCode, message);
    }

    public boolean isSuccess() {
        return success;
    }

    public T getData() {
        return data;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }

    public String getMessage() {
        return message;
    }
}
