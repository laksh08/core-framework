package com.enterprise.framework.soap.endpoint;

import com.enterprise.framework.core.model.ServiceResult;

/**
 * Support utilities for SOAP endpoints.
 */
public final class SoapEndpointSupport {

    private SoapEndpointSupport() {
    }

    public static <T> T unwrap(ServiceResult<T> result) {
        return result.getData();
    }
}
