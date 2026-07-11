package com.enterprise.framework.soap.endpoint;

import com.enterprise.framework.core.model.ServiceResult;
import com.enterprise.framework.soap.fault.SoapFaultHandler;

import java.util.function.Supplier;

/**
 * Base SOAP endpoint with fault handling helpers.
 */
public abstract class BaseSoapEndpoint {

    private final SoapFaultHandler soapFaultHandler;

    protected BaseSoapEndpoint(SoapFaultHandler soapFaultHandler) {
        this.soapFaultHandler = soapFaultHandler;
    }

    protected <T> T executeAndMarshal(Supplier<T> callback) {
        try {
            return callback.get();
        } catch (RuntimeException ex) {
            throw ex;
        }
    }

    protected <T> ServiceResult<T> executeService(Supplier<ServiceResult<T>> callback) {
        return callback.get();
    }

    protected String toFaultXml(Throwable throwable) {
        return soapFaultHandler.toSoapFaultXml(throwable);
    }
}
