package com.enterprise.framework.service.exception;

import com.enterprise.framework.core.exception.FrameworkException;
import com.enterprise.framework.core.exception.SoapFaultException;
import com.enterprise.framework.core.mapper.UnifiedErrorResponseMapper;
import com.enterprise.framework.core.model.UnifiedErrorResponse;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import org.springframework.stereotype.Component;

/**
 * Produces SOAP 1.1 fault envelopes embedding the unified error response.
 */
@Component
public class GlobalSoapExceptionHandler {

    private final XmlMapper xmlMapper;

    public GlobalSoapExceptionHandler(XmlMapper xmlMapper) {
        this.xmlMapper = xmlMapper;
    }

    public String toSoapFaultXml(Throwable throwable) {
        UnifiedErrorResponse error = UnifiedErrorResponseMapper.fromException(throwable);
        String faultCode = resolveFaultCode(throwable);
        String faultString = error.returnStatus().errorMessage();
        String detailXml;
        try {
            detailXml = xmlMapper.writeValueAsString(error);
        } catch (Exception ex) {
            detailXml = "<detail>Serialization error</detail>";
        }
        return """
                <?xml version="1.0" encoding="UTF-8"?>
                <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/">
                  <soapenv:Body>
                    <soapenv:Fault>
                      <faultcode>%s</faultcode>
                      <faultstring>%s</faultstring>
                      <detail>%s</detail>
                    </soapenv:Fault>
                  </soapenv:Body>
                </soapenv:Envelope>
                """.formatted(escapeXml(faultCode), escapeXml(faultString), detailXml);
    }

    private String resolveFaultCode(Throwable throwable) {
        if (throwable instanceof SoapFaultException soapFaultException) {
            return soapFaultException.getFaultCode();
        }
        if (throwable instanceof FrameworkException frameworkException) {
            return frameworkException.getErrorCode().code();
        }
        return "SA-500";
    }

    private String escapeXml(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
}
