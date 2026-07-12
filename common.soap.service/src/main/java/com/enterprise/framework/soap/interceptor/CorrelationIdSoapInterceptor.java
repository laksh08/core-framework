package com.enterprise.framework.soap.interceptor;

import com.enterprise.framework.logging.config.LoggingProperties;
import com.enterprise.framework.logging.mdc.MdcManager;
import org.springframework.ws.context.MessageContext;
import org.springframework.ws.server.EndpointInterceptor;
import org.springframework.ws.soap.SoapHeader;
import org.springframework.ws.soap.SoapHeaderElement;
import org.springframework.ws.soap.SoapMessage;

import javax.xml.namespace.QName;
import java.util.Iterator;
import java.util.UUID;

/**
 * Propagates correlation identifiers through SOAP headers and MDC.
 */
public class CorrelationIdSoapInterceptor implements EndpointInterceptor {

    private final LoggingProperties loggingProperties;
    private final MdcManager mdcManager;

    public CorrelationIdSoapInterceptor(LoggingProperties loggingProperties, MdcManager mdcManager) {
        this.loggingProperties = loggingProperties;
        this.mdcManager = mdcManager;
    }

    @Override
    public boolean handleRequest(MessageContext messageContext, Object endpoint) {
        String correlationId = extractCorrelationId(messageContext);
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = UUID.randomUUID().toString();
        }
        mdcManager.put(MdcManager.CORRELATION_ID, correlationId);
        return true;
    }

    @Override
    public boolean handleResponse(MessageContext messageContext, Object endpoint) {
        String correlationId = mdcManager.get(MdcManager.CORRELATION_ID).orElse(null);
        if (correlationId != null && messageContext.getResponse() instanceof SoapMessage soapMessage) {
            SoapHeader header = soapMessage.getSoapHeader();
            header.addHeaderElement(new QName(loggingProperties.getCorrelationHeader()))
                    .setText(correlationId);
        }
        return true;
    }

    @Override
    public boolean handleFault(MessageContext messageContext, Object endpoint) {
        return handleResponse(messageContext, endpoint);
    }

    @Override
    public void afterCompletion(MessageContext messageContext, Object endpoint, Exception ex) {
        mdcManager.remove(MdcManager.CORRELATION_ID);
    }

    private String extractCorrelationId(MessageContext messageContext) {
        if (!(messageContext.getRequest() instanceof SoapMessage soapMessage)) {
            return null;
        }
        SoapHeader header = soapMessage.getSoapHeader();
        Iterator<SoapHeaderElement> elements = header.examineAllHeaderElements();
        while (elements.hasNext()) {
            SoapHeaderElement element = elements.next();
            if (loggingProperties.getCorrelationHeader().equalsIgnoreCase(element.getName().getLocalPart())) {
                return element.getText();
            }
        }
        return null;
    }
}
