package com.enterprise.framework.service.exception;

import com.enterprise.framework.core.exception.SoapFaultException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalSoapExceptionHandlerTest {

  private final GlobalSoapExceptionHandler handler =
      new GlobalSoapExceptionHandler(new com.fasterxml.jackson.dataformat.xml.XmlMapper());

    @Test
    void producesSoapFaultEnvelope() {
        String xml = handler.toSoapFaultXml(new SoapFaultException("SF-001", "Provider unavailable"));

        assertThat(xml).contains("soapenv:Fault");
        assertThat(xml).contains("SF-001");
        assertThat(xml).contains("returnStatus");
    }
}
