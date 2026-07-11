package com.enterprise.framework.soap.fault;

/**
 * SOAP fault handler integrating {@link SoapFaultMapper} with Spring-WS.
 */
public class SoapFaultHandler {

    private final SoapFaultMapper soapFaultMapper;
    private final SoapFaultBuilder soapFaultBuilder;

    public SoapFaultHandler(SoapFaultMapper soapFaultMapper, SoapFaultBuilder soapFaultBuilder) {
        this.soapFaultMapper = soapFaultMapper;
        this.soapFaultBuilder = soapFaultBuilder;
    }

    public String toSoapFaultXml(Throwable throwable) {
        return soapFaultBuilder.toSoapFaultXml(throwable, soapFaultMapper);
    }

    public StandardSoapFault map(Throwable throwable) {
        return soapFaultMapper.map(throwable);
    }
}
