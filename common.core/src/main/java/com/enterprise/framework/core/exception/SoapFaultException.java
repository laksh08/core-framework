package com.enterprise.framework.core.exception;

/**
 * SOAP fault mapped from domain or technical errors.
 */
public class SoapFaultException extends FrameworkException {

    private final String faultCode;
    private final String faultActor;

    public SoapFaultException(String message) {
        super(FrameworkErrorCode.SOAP_FAULT, message);
        this.faultCode = FrameworkErrorCode.SOAP_FAULT.code();
        this.faultActor = null;
    }

    public SoapFaultException(String faultCode, String message) {
        super(FrameworkErrorCode.SOAP_FAULT, message);
        this.faultCode = faultCode;
        this.faultActor = null;
    }

    public SoapFaultException(String faultCode, String message, String faultActor) {
        super(FrameworkErrorCode.SOAP_FAULT, message);
        this.faultCode = faultCode;
        this.faultActor = faultActor;
    }

    public String getFaultCode() {
        return faultCode;
    }

    public String getFaultActor() {
        return faultActor;
    }
}
