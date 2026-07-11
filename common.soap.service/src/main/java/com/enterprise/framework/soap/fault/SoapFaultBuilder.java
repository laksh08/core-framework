package com.enterprise.framework.soap.fault;

import com.enterprise.framework.core.model.UnifiedErrorResponse;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;

/**
 * Builds SOAP 1.1 fault envelopes embedding the unified error response.
 */
public class SoapFaultBuilder {

    private final XmlMapper xmlMapper;

    public SoapFaultBuilder(XmlMapper xmlMapper) {
        this.xmlMapper = xmlMapper;
    }

    public String toSoapFaultXml(StandardSoapFault fault) {
        String detailXml;
        try {
            detailXml = xmlMapper.writeValueAsString(fault.detail());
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
                """.formatted(escapeXml(fault.faultCode()), escapeXml(fault.faultString()), detailXml);
    }

    public String toSoapFaultXml(Throwable throwable, SoapFaultMapper mapper) {
        return toSoapFaultXml(mapper.map(throwable));
    }

    public String toSoapFaultXml(UnifiedErrorResponse response, String faultCode, String faultString) {
        return toSoapFaultXml(new StandardSoapFault(faultCode, faultString, response));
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
