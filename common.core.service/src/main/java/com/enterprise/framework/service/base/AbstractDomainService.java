package com.enterprise.framework.service.base;

import com.enterprise.framework.core.model.ServiceResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Base class for domain services with consistent logging and result handling.
 */
public abstract class AbstractDomainService {

    protected final Logger log = LoggerFactory.getLogger(getClass());

    protected <T> ServiceResult<T> execute(ServiceCallback<T> callback) {
        try {
            return ServiceResult.success(callback.execute());
        } catch (RuntimeException ex) {
            log.error("Service execution failed: {}", ex.getMessage(), ex);
            throw ex;
        }
    }

    @FunctionalInterface
    protected interface ServiceCallback<T> {
        T execute();
    }
}
