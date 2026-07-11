package com.enterprise.framework.soap.fault;

/**
 * SPI for mapping exceptions to SOAP faults.
 */
public interface SoapFaultMapper {

    StandardSoapFault map(Throwable throwable);
}
